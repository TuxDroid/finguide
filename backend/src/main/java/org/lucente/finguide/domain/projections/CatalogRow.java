package org.lucente.finguide.domain.projections;

import org.lucente.finguide.domain.enums.Category;
import org.lucente.finguide.domain.enums.Horizon;
import org.lucente.finguide.domain.enums.Liquidity;
import org.lucente.finguide.domain.enums.Risk;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface CatalogRow {

    Long getId();
    String getExtId();
    String getName();
    Category getCategory();
    Risk getRisk();
    Horizon getHorizon();
    Liquidity getLiquidity();
    Integer getFeeBps();
    BigDecimal getExpectedReturnPct();
    BigDecimal getEsgScore();
    LocalDate getAsOfDate();
    BigDecimal getPrice();
    BigDecimal getVolDaily30d();
    BigDecimal getReturn1y();

}

