package org.lucente.finguide.domain.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import org.lucente.finguide.domain.enums.Category;
import org.lucente.finguide.domain.enums.Horizon;
import org.lucente.finguide.domain.enums.Liquidity;
import org.lucente.finguide.domain.enums.Risk;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Immutable
@Table(name = "vw_investable")
public record VwInvestable (

        @Id Long id,
        String extId,
        String name,
        @Enumerated(EnumType.STRING) Category category,
        @Enumerated(EnumType.STRING) Risk risk,
        @Enumerated(EnumType.STRING) Horizon horizon,
        @Enumerated(EnumType.STRING) Liquidity liquidity,
        Integer feeBps,
        BigDecimal expectedReturnPct,
        BigDecimal esgScore,
        LocalDate asOfDate,
        BigDecimal price,
        @Column(name = "vol_daily_30d") BigDecimal volDaily30d,
        @Column(name = "return_1y")BigDecimal return1y

){ }
