package com.example.prices.infrastructure.adapter.out.persistence;

import com.example.prices.domain.model.Price;
import com.example.prices.domain.repository.PriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Output adapter: implements the domain {@link PriceRepository} port using Spring Data JPA.
 */
@Repository
public class PriceRepositoryAdapter implements PriceRepository {

    private static final Logger log = LoggerFactory.getLogger(PriceRepositoryAdapter.class);

    private final PriceJpaRepository jpaRepository;

    public PriceRepositoryAdapter(PriceJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Price> findApplicablePrice(Long brandId, Long productId, LocalDateTime applicationDate) {
        log.debug("Querying database: brandId={}, productId={}, applicationDate={}",
                brandId, productId, applicationDate);
        return jpaRepository
                .findApplicablePrices(brandId, productId, applicationDate, PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .map(PriceRepositoryAdapter::toDomain);
    }

    private static Price toDomain(PriceEntity entity) {
        return new Price(
                entity.getBrandId(),
                entity.getProductId(),
                entity.getPriceList(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getPriority(),
                entity.getPrice(),
                entity.getCurrency());
    }
}
