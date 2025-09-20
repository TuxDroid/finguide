package org.lucente.finguide.domain.projections;

import org.lucente.finguide.domain.enums.Category;

import java.math.BigDecimal;

public interface ProductSummary {

    Long getId();
    String getExtId();
    String getName();
    Category getCategory();
    Integer getFeeBps();
    BigDecimal getExpectedReturnPct();
    BigDecimal getEsgScore();

}
