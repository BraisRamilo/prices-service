package com.example.prices.infrastructure.adapter.out.persistence;

import com.example.prices.domain.model.Price;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs against the in-memory H2 database initialised with schema.sql and data.sql.
 */
@DataJpaTest
@Import(PriceRepositoryAdapter.class)
class PriceRepositoryAdapterTest {

    @Autowired
    private PriceRepositoryAdapter adapter;

    @Test
    void returnsTheHighestPriorityPriceWhenSeveralOverlap() {
        Optional<Price> result = adapter.findApplicablePrice(1L, 35455L, LocalDateTime.of(2020, 6, 14, 16, 0));

        assertThat(result).isPresent();
        assertThat(result.get().priceList()).isEqualTo(2);
        assertThat(result.get().amount()).isEqualByComparingTo(new BigDecimal("25.45"));
        assertThat(result.get().currency()).isEqualTo("EUR");
    }

    @Test
    void returnsTheOnlyApplicablePriceWhenThereIsNoOverlap() {
        Optional<Price> result = adapter.findApplicablePrice(1L, 35455L, LocalDateTime.of(2020, 6, 14, 10, 0));

        assertThat(result).isPresent();
        assertThat(result.get().priceList()).isEqualTo(1);
    }

    @Test
    void rangeBoundariesAreInclusive() {
        Optional<Price> atStart = adapter.findApplicablePrice(1L, 35455L, LocalDateTime.of(2020, 6, 14, 15, 0));
        Optional<Price> atEnd = adapter.findApplicablePrice(1L, 35455L, LocalDateTime.of(2020, 6, 14, 18, 30));

        assertThat(atStart).get().extracting(Price::priceList).isEqualTo(2);
        assertThat(atEnd).get().extracting(Price::priceList).isEqualTo(2);
    }

    @Test
    void returnsEmptyWhenDateIsOutsideAnyRange() {
        assertThat(adapter.findApplicablePrice(1L, 35455L, LocalDateTime.of(2019, 1, 1, 0, 0))).isEmpty();
    }

    @Test
    void returnsEmptyForUnknownProductOrBrand() {
        LocalDateTime date = LocalDateTime.of(2020, 6, 14, 10, 0);

        assertThat(adapter.findApplicablePrice(1L, 99999L, date)).isEmpty();
        assertThat(adapter.findApplicablePrice(2L, 35455L, date)).isEmpty();
    }
}
