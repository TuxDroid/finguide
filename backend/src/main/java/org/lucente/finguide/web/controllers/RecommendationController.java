package org.lucente.finguide.web.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.lucente.finguide.engine.dto.PortfolioRecommendation;
import org.lucente.finguide.engine.dto.ProfileRequest;
import org.lucente.finguide.engine.services.RecommendationService;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
@Tag(name = "Recommendations", description = "API per generare portafogli consigliati")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @Operation(
            summary = "Genera una raccomandazione di portafoglio",
            description = "Calcola posizioni e pesi in base al profilo utente e ai cap per categoria.",
            operationId = "v1GenerateRecommendation" // 👈 ID STABILE per codegen
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Raccomandazione generata",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PortfolioRecommendation.class),
                            examples = @ExampleObject(
                                    name = "EsempioOK",
                                    value = """
                  {
                    "confidence": 0.639,
                    "positions": [
                      {
                        "extId": "AAXJ.NASDAQ",
                        "name": "iShares MSCI All Country Asia ex Japan ETF",
                        "category": "ETF_EQUITY",
                        "feeBps": 20,
                        "expectedReturnPct": 7.5,
                        "esgScore": 0.50,
                        "weightPct": 11.18,
                        "score": 0.750,
                        "explain": { "fit.risk": 1.0, "feature.retNorm": 0.625, "total": 0.750 }
                      }
                    ]
                  }
                  """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Richiesta non valida",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "ValidationError",
                                    value = """
                  {
                    "type": "https://finguide/errors/validation",
                    "title": "Bad Request",
                    "status": 400,
                    "detail": "Validation failed",
                    "correlationId": "6b2a6a9a-4d4b-4f5f-9d4e-2c1f7f86b3c7",
                    "path": "/api/recommendations",
                    "errors": [
                      {"field":"maxPositions","message":"must be greater than or equal to 1"}
                    ]
                  }
                  """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Errore interno",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "ServerError",
                                    value = """
                  {
                    "type": "https://finguide/errors/server",
                    "title": "Internal Server Error",
                    "status": 500,
                    "detail": "Unexpected error",
                    "correlationId": "b0d8f7f2-4a2e-49d2-9fb2-1e4a9d81b1d1",
                    "path": "/api/recommendations"
                  }
                  """
                            )
                    )
            )
    })
    @PostMapping("")
    public PortfolioRecommendation recommend(@Valid @RequestBody ProfileRequest req) {
        return recommendationService.recommend(req);
    }

}
