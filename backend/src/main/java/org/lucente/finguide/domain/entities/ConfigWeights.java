package org.lucente.finguide.domain.entities;


import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "config_weights")
public class ConfigWeights {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID) // Hibernate 6: genera UUID lato app
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "risk_fit", nullable = false, precision = 5, scale = 4)
    private BigDecimal riskFit;

    @Column(name = "horizon_fit", nullable = false, precision = 5, scale = 4)
    private BigDecimal horizonFit;

    @Column(name = "liquidity_fit", nullable = false, precision = 5, scale = 4)
    private BigDecimal liquidityFit;

    @Column(name = "fee", nullable = false, precision = 5, scale = 4)
    private BigDecimal fee;

    @Column(name = "esg", nullable = false, precision = 5, scale = 4)
    private BigDecimal esg;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "return_w", nullable = false, precision = 5, scale = 4)
    private BigDecimal returnW;

    @Column(name = "volatility_w", nullable = false, precision = 5, scale = 4)
    private BigDecimal volatilityW;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected ConfigWeights() { }

    public ConfigWeights(BigDecimal riskFit, BigDecimal horizonFit, BigDecimal liquidityFit,
                         BigDecimal fee, BigDecimal esg, boolean active) {
        this.riskFit = riskFit;
        this.horizonFit = horizonFit;
        this.liquidityFit = liquidityFit;
        this.fee = fee;
        this.esg = esg;
        this.active = active;
    }

    public UUID getId() { return id; }
    public BigDecimal getRiskFit() { return riskFit; }
    public BigDecimal getHorizonFit() { return horizonFit; }
    public BigDecimal getLiquidityFit() { return liquidityFit; }
    public BigDecimal getFee() { return fee; }
    public BigDecimal getEsg() { return esg; }
    public boolean isActive() { return active; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public BigDecimal getReturnW() { return returnW; }
    public BigDecimal getVolatilityW() { return volatilityW; }

}
