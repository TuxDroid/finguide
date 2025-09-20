package org.lucente.finguide.domain.repositories;

import org.lucente.finguide.domain.entities.Product;
import org.lucente.finguide.domain.enums.*;
import org.lucente.finguide.domain.projections.ProductSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<ProductSummary> findByStatusAndCategoryInAndRiskInAndHorizonInAndLiquidityIn(
            Status status, Collection<Category> c, Collection<Risk> r, Collection<Horizon> h,
            Collection<Liquidity> l, Pageable pageable);

    // ricerca nome "light": LIKE oppure native per trigram se vuoi
    @Query("select p from Product p where p.status='ACTIVE' and lower(p.name) like lower(concat('%', :q, '%'))")
    Page<ProductSummary> searchActiveByName(@Param("q") String q, Pageable pageable);

}
