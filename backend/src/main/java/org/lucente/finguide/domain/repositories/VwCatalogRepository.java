package org.lucente.finguide.domain.repositories;

import org.lucente.finguide.domain.enums.Category;
import org.lucente.finguide.domain.enums.Horizon;
import org.lucente.finguide.domain.enums.Liquidity;
import org.lucente.finguide.domain.enums.Risk;
import org.lucente.finguide.domain.projections.CatalogRow;
import org.lucente.finguide.domain.views.VwCatalog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface VwCatalogRepository extends JpaRepository<VwCatalog, Long> {

    Page<CatalogRow> findByCategoryInAndRiskInAndHorizonInAndLiquidityIn(
            Collection<Category> c, Collection<Risk> r, Collection<Horizon> h, Collection<Liquidity> l, Pageable pageable);

    Page<CatalogRow> findAllBy(Pageable pageable);
}
