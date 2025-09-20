package org.lucente.finguide.domain.entities;

import jakarta.persistence.*;
import org.lucente.finguide.domain.enums.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name="products")
public record Product (

        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id,
        @Column(name="ext_id", nullable=false, unique=true) String extId,
        @Column(nullable=false) String name,

        @Enumerated(EnumType.STRING) @Column(nullable=false) Category category,
        @Enumerated(EnumType.STRING) @Column(nullable=false) Risk risk,
        @Enumerated(EnumType.STRING) @Column(nullable=false) Horizon horizon,
        @Enumerated(EnumType.STRING) @Column(nullable=false) Liquidity liquidity,

        @Column(name="fee_bps", nullable=false) Integer feeBps,
        @Column(name="expected_return_pct", precision=6, scale=2) BigDecimal expectedReturnPct,
        @Column(name="esg_score", precision=5, scale=2) BigDecimal esgScore,

        String tags,
        @Column(columnDefinition="jsonb") String extensions,

        @Enumerated(EnumType.STRING) @Column(nullable=false) Status status,
        @Column(name="created_at", insertable=false, updatable=false) OffsetDateTime createdAt,
        @Column(name="updated_at", insertable=false, updatable=false) OffsetDateTime updatedAt

){
    public Product {
        if (status == null) {
            status = Status.ACTIVE;
        }
    }
}
