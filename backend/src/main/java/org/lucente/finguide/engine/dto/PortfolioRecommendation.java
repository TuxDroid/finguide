package org.lucente.finguide.engine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

@Schema(
        name = "PortfolioRecommendation",
        description = "Raccomandazione di portafoglio completa con confidenza globale ed elenco posizioni.",
        example = "{\n" +
                "  \"confidence\": 0.639,\n" +
                "  \"positions\": [\n" +
                "    {\n" +
                "      \"extId\": \"AAXJ.NASDAQ\",\n" +
                "      \"name\": \"iShares MSCI All Country Asia ex Japan ETF\",\n" +
                "      \"category\": \"ETF_EQUITY\",\n" +
                "      \"feeBps\": 20,\n" +
                "      \"expectedReturnPct\": 7.5,\n" +
                "      \"esgScore\": 0.50,\n" +
                "      \"weightPct\": 11.18,\n" +
                "      \"score\": 0.750,\n" +
                "      \"explain\": { \"fit.risk\":1.0, \"feature.retNorm\":0.625, \"total\":0.750 }\n" +
                "    },\n" +
                "    {\n" +
                "      \"extId\": \"AAVM.NASDAQ\",\n" +
                "      \"name\": \"Alpha Architect Global Factor Equity ETF\",\n" +
                "      \"category\": \"ETF_EQUITY\",\n" +
                "      \"feeBps\": 20,\n" +
                "      \"expectedReturnPct\": 8.0,\n" +
                "      \"esgScore\": 0.50,\n" +
                "      \"weightPct\": 11.21,\n" +
                "      \"score\": 0.752,\n" +
                "      \"explain\": { \"fit.risk\":1.0, \"feature.retNorm\":0.667, \"total\":0.752 }\n" +
                "    }\n" +
                "  ]\n" +
                "}"
)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PortfolioRecommendation(

        @NotNull
        @DecimalMin("0.0") @DecimalMax("1.0")
        @Schema(description = "Confidenza complessiva della raccomandazione [0..1]", example = "0.639")
        BigDecimal confidence,

        @NotNull
        @Size(min = 1)
        @ArraySchema(
                arraySchema = @Schema(description = "Lista di posizioni consigliate"),
                minItems = 1,
                schema = @Schema(implementation = Position.class)
        )
        List<Position> positions
) {}
