package org.lucente.finguide.engine.mappers;

import org.lucente.finguide.domain.entities.ConfigWeights;
import org.lucente.finguide.engine.dto.Weights;

public class WeightsMapper {

    private WeightsMapper() {}
    public static Weights from(ConfigWeights cw) {
        return new Weights(
                cw.getRiskFit(), cw.getHorizonFit(), cw.getLiquidityFit(),
                cw.getFee(), cw.getEsg(),
                cw.getReturnW(), cw.getVolatilityW()
        );
    }

}
