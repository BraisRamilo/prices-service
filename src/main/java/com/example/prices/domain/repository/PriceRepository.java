package com.example.prices.domain.repository;

import com.example.prices.domain.model.Price;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Output port: how the domain/application layers obtain prices, independent of the storage technology.
 */
public interface PriceRepository {

    /**
     * Finds the price that applies to a product of a brand at a given moment.
     * If several prices overlap, the one with the highest priority is returned.
     *
     * @return the applicable price, or empty if none applies
     */
    Optional<Price> findApplicablePrice(Long brandId, Long productId, LocalDateTime applicationDate);
}
