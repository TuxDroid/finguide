package org.lucente.finguide.engine.services;

import org.lucente.finguide.domain.projections.CatalogRow;
import org.lucente.finguide.domain.repositories.VwInvestableRepository;
import org.lucente.finguide.engine.dto.PortfolioRecommendation;
import org.lucente.finguide.engine.dto.Position;
import org.lucente.finguide.engine.dto.ProfileRequest;
import org.lucente.finguide.engine.dto.Weights;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class RecommendationService {

    private final VwInvestableRepository repo;
    private final WeightsProvider weightsProvider;

    @Value("${finguide.norm.return.max_pct:12.0}")
    private double retMaxPct;

    @Value("${finguide.norm.vol.max_pct:60.0}")
    private double volMaxPct;

    public RecommendationService(VwInvestableRepository repo, WeightsProvider weightsProvider) {
        this.repo = repo;
        this.weightsProvider = weightsProvider;
    }

    public PortfolioRecommendation recommend(ProfileRequest req) {
        final Weights weights = weightsProvider.getActive();

        int take = Math.max(req.maxPositions(), 30);
        var page = repo.findAllBy(PageRequest.of(0, take));
        var candidates = page.getContent();

        var scored = candidates.stream()
                .map(p -> scoreRow(p, req, weights))
                .sorted(Comparator.<Scored>comparingDouble(Scored::score).reversed()
                        .thenComparing((Scored s) -> opt(s.r().getExpectedReturnPct()).orElse(BigDecimal.ZERO)).reversed()
                        .thenComparing((Scored s) -> opt(s.r().getVolDaily30d()).orElse(BigDecimal.ZERO))
                        .thenComparing(s -> safeName(s.r().getName()), String.CASE_INSENSITIVE_ORDER))
                .toList();

        var selected = applyCapsAndPick(scored, req);
        var allocated = allocate(selected, req);

        var confidence = meanFit(selected, weights);
        return new PortfolioRecommendation(confidence, allocated);
    }

    /* ---------- internals ---------- */

    private record Scored(CatalogRow r, double score, Map<String, BigDecimal> explain) {}

    private Scored scoreRow(CatalogRow p, ProfileRequest req, Weights w) {
        // fit ordinali
        double riskFit = ordinalFit(p.getRisk(), req.risk());
        double horFit  = ordinalFit(p.getHorizon(), req.horizon());
        double liqFit  = ordinalFit(p.getLiquidity(), req.liquidity());

        // fee: 0..1 (meno è meglio) clampata a 150 bps
        double feeScore = 1.0;
        if (p.getFeeBps() != null && p.getFeeBps() >= 0) {
            double ratio = Math.min(p.getFeeBps() / 150.0, 1.0);
            feeScore = 1.0 - ratio;
        }

        // ESG: neutro 0.5, HIGH = esgRaw, NONE = 0.5, NEUTRAL = smorzato
        double esgRaw = opt(p.getEsgScore()).map(BigDecimal::doubleValue).orElse(0.5);
        String pref = Optional.ofNullable(req.esgPreference()).orElse("NEUTRAL");
        double esgAdj = switch (pref.toUpperCase(Locale.ROOT)) {
            case "HIGH" -> esgRaw;
            case "NONE" -> 0.5;
            default -> 0.5 + (esgRaw - 0.5) * 0.5;
        };

        // expected return normalizzato (0..1)
        double retNorm = 0.0;
        if (p.getExpectedReturnPct() != null) {
            double v = p.getExpectedReturnPct().doubleValue();
            retNorm = Math.max(0.0, Math.min(v / retMaxPct, 1.0));
        }

        // volatilità premiata se bassa (0..1)
        double volScore = 0.0;
        if (p.getVolDaily30d() != null) {
            double v = p.getVolDaily30d().doubleValue();
            volScore = 1.0 - Math.max(0.0, Math.min(v / volMaxPct, 1.0));
        }

        // contributi pesati (inclusi return/vol)
        double cRisk = d(w.risk())       * riskFit;
        double cHor  = d(w.horizon())    * horFit;
        double cLiq  = d(w.liquidity())  * liqFit;
        double cFee  = d(w.fee())        * feeScore;
        double cEsg  = d(w.esg())        * esgAdj;
        double cRet  = d(safe(w, "ret")) * retNorm;     // vedi safe(...)
        double cVol  = d(safe(w, "vol")) * volScore;

        double total = cRisk + cHor + cLiq + cFee + cEsg + cRet + cVol;

        // explain ordinato e stabile
        Map<String, BigDecimal> explain = new LinkedHashMap<>();
        explain.put("fit.risk",        bd(riskFit, 3));
        explain.put("fit.horizon",     bd(horFit, 3));
        explain.put("fit.liquidity",   bd(liqFit, 3));
        explain.put("feature.feeScore", bd(feeScore, 3));
        explain.put("feature.esgAdj",  bd(esgAdj, 3));
        explain.put("feature.retNorm", bd(retNorm, 3));
        explain.put("feature.volScore",bd(volScore, 3));
        explain.put("contrib.risk",    bd(cRisk, 3));
        explain.put("contrib.horizon", bd(cHor, 3));
        explain.put("contrib.liquidity", bd(cLiq, 3));
        explain.put("contrib.fee",     bd(cFee, 3));
        explain.put("contrib.esg",     bd(cEsg, 3));
        explain.put("contrib.return",  bd(cRet, 3));
        explain.put("contrib.vol",     bd(cVol, 3));
        explain.put("total",           bd(total, 3));

        return new Scored(p, total, explain);
    }

    // -- helper: usa riflessione soft per compatibilità (se Weights non ha ret()/vol(), restituisce 0)
    private BigDecimal safe(Weights w, String which) {
        try {
            var m = w.getClass().getMethod(which); // record accessor: ret() o vol()
            Object v = m.invoke(w);
            return (v instanceof BigDecimal bd) ? bd : BigDecimal.ZERO;
        } catch (Exception ignore) {
            return BigDecimal.ZERO;
        }
    }

    private static String safeName(String n) { return n == null ? "" : n; }

    private static BigDecimal bd(double v, int scale) {
        return BigDecimal.valueOf(v).setScale(scale, RoundingMode.HALF_UP);
    }
    private static double d(BigDecimal v) { return v == null ? 0.0 : v.doubleValue(); }

    private double ordinalFit(Enum<?> prod, Enum<?> req) {
        if (prod == null || req == null) return 0;
        if (prod == req) return 1.0;
        int d = Math.abs(prod.ordinal() - req.ordinal());
        return (d == 1) ? 0.5 : 0.0;
    }

    private List<Scored> applyCapsAndPick(List<Scored> scored, ProfileRequest req) {
        List<Scored> picked = new ArrayList<>();
        for (Scored s : scored) {
            picked.add(s);
            if (picked.size() >= req.maxPositions()) break;
        }
        return picked;
    }

    private List<Position> allocate(List<Scored> selected, ProfileRequest req) {
        if (selected.isEmpty()) return List.of();

        double sumScore = selected.stream().mapToDouble(Scored::score).sum();
        Map<String, Double> caps = new HashMap<>();
        req.categoryCaps().forEach((k, v) -> caps.put(k.toUpperCase(Locale.ROOT), v.doubleValue()));

        Map<String, Double> byCat = new HashMap<>();
        double[] w = new double[selected.size()];
        for (int i = 0; i < selected.size(); i++) {
            double wi = selected.get(i).score() / (sumScore == 0 ? 1.0 : sumScore);
            String cat = selected.get(i).r().getCategory().name();
            byCat.merge(cat, wi, Double::sum);
            w[i] = wi;
        }

        boolean adjusted;
        do {
            adjusted = false;
            for (String cat : new HashSet<>(byCat.keySet())) {
                double cap = caps.getOrDefault(cat, 1.0);
                double catWeight = byCat.getOrDefault(cat, 0.0);
                if (catWeight > cap + 1e-9) {
                    double excess = catWeight - cap;
                    for (int j = 0; j < selected.size(); j++) {
                        if (selected.get(j).r().getCategory().name().equals(cat)) {
                            w[j] *= (catWeight - excess) / catWeight;
                        }
                    }
                    byCat.put(cat, cap);

                    double others = Arrays.stream(w).sum() - cap;
                    if (others > 1e-9) {
                        double factor = (others + excess) / others;
                        for (int j = 0; j < selected.size(); j++) {
                            if (!selected.get(j).r().getCategory().name().equals(cat)) {
                                w[j] *= factor;
                            }
                        }
                    }
                    byCat.clear();
                    for (int j = 0; j < selected.size(); j++) {
                        String c = selected.get(j).r().getCategory().name();
                        byCat.merge(c, w[j], Double::sum);
                    }
                    adjusted = true;
                }
            }
        } while (adjusted);

        List<Position> out = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < selected.size(); i++) {
            var r = selected.get(i).r();
            var explain = selected.get(i).explain();
            BigDecimal pct = BigDecimal.valueOf(w[i] * 100.0).setScale(2, RoundingMode.HALF_UP);
            total = total.add(pct);
            out.add(new Position(
                    r.getExtId(), r.getName(), r.getCategory(),
                    r.getFeeBps(), r.getExpectedReturnPct(), r.getEsgScore(),
                    pct, bd(selected.get(i).score(), 3),
                    explain
            ));
        }
        BigDecimal diff = new BigDecimal("100.00").subtract(total);
        if (!out.isEmpty() && diff.compareTo(BigDecimal.ZERO) != 0) {
            var last = out.get(out.size() - 1);
            out.set(out.size() - 1, new Position(
                    last.extId(), last.name(), last.category(), last.feeBps(),
                    last.expectedReturnPct(), last.esgScore(),
                    last.weightPct().add(diff), last.score(),
                    last.explain()
            ));
        }
        return out;
    }

    private BigDecimal meanFit(List<Scored> selected, Weights w) {
        if (selected.isEmpty()) return BigDecimal.ZERO;
        double m = selected.stream().mapToDouble(Scored::score).average().orElse(0);
        double max = w.sum().doubleValue(); // ora include anche ret/vol se presenti
        return BigDecimal.valueOf(m / (max == 0 ? 1.0 : max)).setScale(3, RoundingMode.HALF_UP);
    }

    private static <T> Optional<T> opt(T v) { return Optional.ofNullable(v); }

}
