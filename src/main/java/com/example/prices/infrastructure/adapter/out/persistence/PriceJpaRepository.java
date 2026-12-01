package com.example.prices.infrastructure.adapter.out.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data repository for {@link PriceEntity}.
 */
public interface PriceJpaRepository extends JpaRepository<PriceEntity, Long> {

    /**
     * Returns the prices valid at {@code date}, ordered from highest to lowest priority.
     * Use a {@link Pageable} of size 1 to get only the winning one.
     */
    @Query("""
            SELECT p FROM PriceEntity p
            WHERE p.brandId = :brandId
              AND p.productId = :productId
              AND :date BETWEEN p.startDate AND p.endDate
            ORDER BY p.priority DESC
            """)
    List<PriceEntity> findApplicablePrices(@Param("brandId") Long brandId,
                                           @Param("productId") Long productId,
                                           @Param("date") LocalDateTime date,
                                           Pageable pageable);
}
