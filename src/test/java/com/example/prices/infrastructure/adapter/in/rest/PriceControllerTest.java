package com.example.prices.infrastructure.adapter.in.rest;

import com.example.prices.application.port.in.GetApplicablePriceUseCase;
import com.example.prices.domain.exception.PriceNotFoundException;
import com.example.prices.domain.model.Price;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PriceController.class)
class PriceControllerTest {

    private static final String URL = "/api/v1/brands/{brandId}/products/{productId}/price";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GetApplicablePriceUseCase useCase;

    @Test
    void returnsTheApplicablePrice() throws Exception {
        LocalDateTime date = LocalDateTime.of(2020, 6, 14, 10, 0);
        when(useCase.getApplicablePrice(1L, 35455L, date)).thenReturn(new Price(
                1L, 35455L, 1,
                LocalDateTime.of(2020, 6, 14, 0, 0), LocalDateTime.of(2020, 12, 31, 23, 59, 59),
                0, new BigDecimal("35.50"), "EUR"));

        mockMvc.perform(get(URL, 1, 35455).param("applicationDate", "2020-06-14T10:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(35455))
                .andExpect(jsonPath("$.brandId").value(1))
                .andExpect(jsonPath("$.priceList").value(1))
                .andExpect(jsonPath("$.startDate").value("2020-06-14T00:00:00"))
                .andExpect(jsonPath("$.endDate").value("2020-12-31T23:59:59"))
                .andExpect(jsonPath("$.price").value(35.50))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    void returns404WhenNoPriceApplies() throws Exception {
        when(useCase.getApplicablePrice(any(), any(), any()))
                .thenThrow(new PriceNotFoundException(1L, 99L, LocalDateTime.of(2020, 6, 14, 10, 0)));

        mockMvc.perform(get(URL, 1, 99).param("applicationDate", "2020-06-14T10:00:00"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Price not found"));
    }

    @Test
    void returns400WhenDateIsMissing() throws Exception {
        mockMvc.perform(get(URL, 1, 35455))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(useCase);
    }

    @Test
    void returns400WhenDateIsMalformed() throws Exception {
        mockMvc.perform(get(URL, 1, 35455).param("applicationDate", "not-a-date"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(useCase);
    }

    @Test
    void returns400WhenIdentifiersAreNotPositive() throws Exception {
        mockMvc.perform(get(URL, 0, 35455).param("applicationDate", "2020-06-14T10:00:00"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(useCase);
    }
}
