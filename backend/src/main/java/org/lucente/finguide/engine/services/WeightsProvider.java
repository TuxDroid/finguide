package org.lucente.finguide.engine.services;

import org.lucente.finguide.domain.repositories.ConfigWeightsRepository;
import org.lucente.finguide.engine.dto.Weights;
import org.lucente.finguide.engine.mappers.WeightsMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class WeightsProvider {

    private final ConfigWeightsRepository repo;
    private final Weights fallback;

    public WeightsProvider(ConfigWeightsRepository repo,
                           @Value("${finguide.weights.risk:0.40}") BigDecimal wRisk,
                           @Value("${finguide.weights.horizon:0.30}") BigDecimal wHorizon,
                           @Value("${finguide.weights.liquidity:0.15}") BigDecimal wLiquidity,
                           @Value("${finguide.weights.fee:0.05}") BigDecimal wFee,
                           @Value("${finguide.weights.esg:0.10}") BigDecimal wEsg,
                           @Value("${finguide.weights.ret:0.05}") BigDecimal wRet,
                           @Value("${finguide.weights.vol:0.00}") BigDecimal wVol) {
        this.repo = repo;
        this.fallback = new Weights(wRisk, wHorizon, wLiquidity, wFee, wEsg, wRet, wVol);
    }

    public Weights getActive() {
        return repo.findByActiveTrue()
                .map(WeightsMapper::from)
                .filter(w -> w.sum().signum() > 0)
                .orElse(fallback);
    }

}
