package org.lucente.finguide.domain.repositories;

import org.lucente.finguide.domain.entities.VwInvestable;
import org.lucente.finguide.domain.projections.CatalogRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VwInvestableRepository extends JpaRepository<VwInvestable, Long> {
    Page<CatalogRow> findAllBy(Pageable pageable);
}
