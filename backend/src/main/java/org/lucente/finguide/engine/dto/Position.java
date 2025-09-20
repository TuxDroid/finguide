package org.lucente.finguide.engine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.lucente.finguide.domain.enums.Category;

import java.math.BigDecimal;
import java.util.Map;

@Schema(
        name = "Position",
        description = "Singola posizione consigliata all'interno del portafoglio.",
        example = "{\n" +
                "  \"extId\": \"AAVM.NASDAQ\",\n" +
                "  \"name\": \"Alpha Architect Global Factor Equity ETF\",\n" +
                "  \"category\": \"ETF_EQUITY\",\n" +
                "  \"feeBps\": 20,\n" +
                "  \"expectedReturnPct\": 8.0,\n" +
                "  \"esgScore\": 0.50,\n" +
                "  \"weightPct\": 11.21,\n" +
                "  \"score\": 0.752,\n" +
                "  \"explain\": {\n" +
                "    \"fit.risk\": 1.000,\n" +
                "    \"fit.horizon\": 0.500,\n" +
                "    \"feature.retNorm\": 0.667,\n" +
                "    \"contrib.return\": 0.033,\n" +
                "    \"total\": 0.752\n" +
                "  }\n" +
                "}"
)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Position(

        @NotBlank
        @Schema(description = "Identificativo esterno dello strumento", example = "AAVM.NASDAQ")
        String extId,

        @NotBlank
        @Schema(description = "Nome leggibile dello strumento", example = "Alpha Architect Global Factor Equity ETF")
        String name,

        @NotNull
        @Schema(description = "Categoria dello strumento (dal catalogo)", example = "ETF_EQUITY")
        Category category,

        @Schema(description = "Costo annuo in basis points (0.01%)", example = "20")
        Integer feeBps,

        @Schema(description = "Rendimento atteso annuo (%) normalizzato o derivato da storico", example = "8.0")
        BigDecimal expectedReturnPct,

        @DecimalMin("0.0") @DecimalMax("1.0")
        @Schema(description = "Punteggio ESG normalizzato [0..1] (se disponibile)", example = "0.50")
        BigDecimal esgScore,

        @DecimalMin("0.0") @DecimalMax("100.0")
        @Schema(description = "Peso della posizione in percentuale del portafoglio [0..100]", example = "11.21")
        BigDecimal weightPct,

        @DecimalMin("0.0") @DecimalMax("1.0")
        @Schema(description = "Score complessivo normalizzato [0..1]", example = "0.752")
        BigDecimal score,

        @Schema(
                description = "Breakdown dello score con chiavi descrittive e valori normalizzati",
                example = "{ \"fit.risk\":1.0, \"fit.horizon\":0.5, \"feature.retNorm\":0.667, \"contrib.return\":0.033, \"total\":0.752 }"
        )
        Map<
                String,
                BigDecimal
                > explain
) {}
