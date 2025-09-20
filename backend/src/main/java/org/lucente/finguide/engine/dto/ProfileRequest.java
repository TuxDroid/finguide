package org.lucente.finguide.engine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Map;

import org.lucente.finguide.domain.enums.Horizon;
import org.lucente.finguide.domain.enums.Liquidity;
import org.lucente.finguide.domain.enums.Risk;

@Schema(
        name = "ProfileRequest",
        description = "Profilo utente per generare una raccomandazione di portafoglio. " +
                "I cap di categoria sono frazioni 0..1 (es. 0.60 = 60%). " +
                "Uso didattico, non è consulenza finanziaria.",
        example = "{\n" +
                "  \"risk\": \"MEDIUM\",\n" +
                "  \"horizon\": \"MEDIUM\",\n" +
                "  \"liquidity\": \"MEDIUM\",\n" +
                "  \"age\": 30,\n" +
                "  \"targetReturnPct\": 5.0,\n" +
                "  \"esgPreference\": \"NEUTRAL\",\n" +
                "  \"categoryCaps\": { \"ETF_BOND\": 0.80, \"CRYPTO\": 0.05 },\n" +
                "  \"minPositions\": 1,\n" +
                "  \"maxPositions\": 6\n" +
                "}"
)
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProfileRequest(

        @NotNull
        @Schema(description = "Rischio target del profilo (LOW, MEDIUM, HIGH)")
        Risk risk,

        @NotNull
        @Schema(description = "Orizzonte temporale (SHORT, MEDIUM, LONG)")
        Horizon horizon,

        @NotNull
        @Schema(description = "Esigenza di liquidità (LOW, MEDIUM, HIGH)")
        Liquidity liquidity,

        @Min(0) @Max(120)
        @Schema(description = "Età dell’utente (anni)", example = "30")
        int age,

        @DecimalMin("0.0") @DecimalMax("50.0")
        @Schema(description = "Rendimento obiettivo annuo in % (indicativo)", example = "5.0")
        BigDecimal targetReturnPct,

        @NotNull
        @Schema(description = "Preferenza ESG (NONE, NEUTRAL, HIGH)", example = "NEUTRAL", defaultValue = "NEUTRAL")
        String esgPreference,

        @NotNull
        @Size(min = 0)
        @Schema(
                description = "Limiti massimi per categoria (0..1). Chiavi: categorie del catalogo (es. ETF_BOND, CRYPTO...). " +
                        "Se una categoria non è presente, si assume 1.0 (nessun limite).",
                example = "{\"ETF_BOND\":0.80,\"CRYPTO\":0.05}"
        )
        Map<
                String,
                @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal
                > categoryCaps,

        @Min(1) @Max(50)
        @Schema(description = "Minimo numero di posizioni", defaultValue = "1", example = "1")
        int minPositions,

        @Min(1) @Max(50)
        @Schema(description = "Massimo numero di posizioni", defaultValue = "6", example = "6")
        int maxPositions

) {

    public ProfileRequest {
        if (minPositions > maxPositions) {
            throw new IllegalArgumentException("minPositions non può essere maggiore di maxPositions");
        }
        if (categoryCaps != null) {
            categoryCaps.forEach((k, v) -> {
                if (v == null) {
                    throw new IllegalArgumentException("Cap per categoria '%s' nullo".formatted(k));
                }
                if (v.compareTo(BigDecimal.ZERO) < 0 || v.compareTo(BigDecimal.ONE) > 0) {
                    throw new IllegalArgumentException("Cap per categoria '%s' fuori range [0,1]".formatted(k));
                }
            });
        }
    }
}