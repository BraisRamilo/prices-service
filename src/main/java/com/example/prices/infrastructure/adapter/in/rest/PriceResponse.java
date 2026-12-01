package com.example.prices.infrastructure.adapter.in.rest;

import com.example.prices.domain.model.Price;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * REST representation of the applicable price.
 */
@Schema(description = "Price applicable to a product of a brand at a given date")
public record PriceResponse(
        @Schema(example = "35455") Long productId,
        @Schema(example = "1") Long brandId,
        @Schema(example = "1") Integer priceList,
        @Schema(example = "2020-06-14T00:00:00") LocalDateTime startDate,
        @Schema(example = "2020-12-31T23:59:59") LocalDateTime endDate,
        @Schema(example = "35.50") BigDecimal price,
        @Schema(example = "EUR") String currency) {

    public static PriceResponse from(Price price) {
        return new PriceResponse(
                price.productId(),
                price.brandId(),
                price.priceList(),
                price.startDate(),
                price.endDate(),
                price.amount(),
                price.currency());
    }
}
