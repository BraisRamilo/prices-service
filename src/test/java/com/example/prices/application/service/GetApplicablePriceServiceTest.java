package com.example.prices.application.service;

import com.example.prices.domain.exception.PriceNotFoundException;
import com.example.prices.domain.model.Price;
import com.example.prices.domain.repository.PriceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetApplicablePriceServiceTest {

    private static final Long BRAND_ID = 1L;
    private static final Long PRODUCT_ID = 35455L;
    private static final LocalDateTime DATE = LocalDateTime.of(2020, 6, 14, 10, 0);

    @Mock
    private PriceRepository priceRepository;

    @InjectMocks
    private GetApplicablePriceService service;

    @Test
    void returnsThePriceProvidedByTheRepository() {
        Price expected = new Price(BRAND_ID, PRODUCT_ID, 1,
                LocalDateTime.of(2020, 6, 14, 0, 0), LocalDateTime.of(2020, 12, 31, 23, 59, 59),
                0, new BigDecimal("35.50"), "EUR");
        when(priceRepository.findApplicablePrice(BRAND_ID, PRODUCT_ID, DATE)).thenReturn(Optional.of(expected));

        Price result = service.getApplicablePrice(BRAND_ID, PRODUCT_ID, DATE);

        assertThat(result).isEqualTo(expected);
        verify(priceRepository).findApplicablePrice(BRAND_ID, PRODUCT_ID, DATE);
    }

    @Test
    void throwsPriceNotFoundExceptionWhenNoPriceApplies() {
        when(priceRepository.findApplicablePrice(BRAND_ID, PRODUCT_ID, DATE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getApplicablePrice(BRAND_ID, PRODUCT_ID, DATE))
                .isInstanceOf(PriceNotFoundException.class)
                .hasMessageContaining("35455");
    }
}
