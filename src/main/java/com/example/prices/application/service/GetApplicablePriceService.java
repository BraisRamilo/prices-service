package com.example.prices.application.service;

import com.example.prices.application.port.in.GetApplicablePriceUseCase;
import com.example.prices.domain.exception.PriceNotFoundException;
import com.example.prices.domain.model.Price;
import com.example.prices.domain.repository.PriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implements {@link GetApplicablePriceUseCase} on top of the {@link PriceRepository} output port.
 */
@Service
public class GetApplicablePriceService implements GetApplicablePriceUseCase {

    private static final Logger log = LoggerFactory.getLogger(GetApplicablePriceService.class);

    private final PriceRepository priceRepository;

    public GetApplicablePriceService(PriceRepository priceRepository) {
        this.priceRepository = priceRepository;
    }

    @Override
    public Price getApplicablePrice(Long brandId, Long productId, LocalDateTime applicationDate) {
        log.info("Looking up applicable price: brandId={}, productId={}, applicationDate={}",
                brandId, productId, applicationDate);

        Price price = priceRepository.findApplicablePrice(brandId, productId, applicationDate)
                .orElseThrow(() -> {
                    log.warn("No applicable price: brandId={}, productId={}, applicationDate={}",
                            brandId, productId, applicationDate);
                    return new PriceNotFoundException(brandId, productId, applicationDate);
                });

        log.debug("Applicable price found: {}", price);
        return price;
    }
}
