package com.example.prices.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain model: the price of a product for a brand within a date range, under a given price list.
 *
 * @param brandId   brand (chain) identifier, e.g. 1 = ZARA
 * @param productId product identifier
 * @param priceList identifier of the applicable price list (rate)
 * @param startDate start of the validity range (inclusive)
 * @param endDate   end of the validity range (inclusive)
 * @param priority  tie-breaker when several prices overlap: the highest value wins
 * @param amount    final selling price
 * @param currency  ISO 4217 currency code
 */
public record Price(
        Long brandId,
        Long productId,
        Integer priceList,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Integer priority,
        BigDecimal amount,
        String currency) {
}
