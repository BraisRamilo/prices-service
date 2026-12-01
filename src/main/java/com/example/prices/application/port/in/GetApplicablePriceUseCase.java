package com.example.prices.application.port.in;

import com.example.prices.domain.model.Price;

import java.time.LocalDateTime;

/**
 * Input port: use case to obtain the price applicable to a product at a given date.
 */
public interface GetApplicablePriceUseCase {

    /**
     * @throws com.example.prices.domain.exception.PriceNotFoundException if no price applies
     */
    Price getApplicablePrice(Long brandId, Long productId, LocalDateTime applicationDate);
}
