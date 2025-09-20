package org.lucente.finguide.engine.dto;

import java.math.BigDecimal;

public record Weights (
        BigDecimal risk, BigDecimal horizon, BigDecimal liquidity,
        BigDecimal fee, BigDecimal esg,
        BigDecimal ret, BigDecimal vol
) {
    public BigDecimal sum() {
        return risk.add(horizon).add(liquidity).add(fee).add(esg).add(ret).add(vol);
    }
}