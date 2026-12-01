package com.example.prices.domain.exception;

import java.time.LocalDateTime;

/**
 * Thrown when no price is applicable for the requested brand, product and date.
 */
public class PriceNotFoundException extends RuntimeException {

    public PriceNotFoundException(Long brandId, Long productId, LocalDateTime applicationDate) {
        super("No applicable price found for brand %d, product %d at %s"
                .formatted(brandId, productId, applicationDate));
    }
}
