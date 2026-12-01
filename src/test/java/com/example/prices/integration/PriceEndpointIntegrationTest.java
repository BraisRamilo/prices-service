package com.example.prices.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests of the REST endpoint against the real application context and the H2 database.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PriceEndpointIntegrationTest {

    private static final String URL = "/api/v1/brands/{brandId}/products/{productId}/price";

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest(name = "{0}")
    @DisplayName("Requirement scenarios for product 35455 and brand 1 (ZARA)")
    @CsvSource(delimiter = '|', value = {
            "Test 1: 10:00 on day 14 | 2020-06-14T10:00:00 | 1 | 2020-06-14T00:00:00 | 2020-12-31T23:59:59 | 35.50",
            "Test 2: 16:00 on day 14 | 2020-06-14T16:00:00 | 2 | 2020-06-14T15:00:00 | 2020-06-14T18:30:00 | 25.45",
            "Test 3: 21:00 on day 14 | 2020-06-14T21:00:00 | 1 | 2020-06-14T00:00:00 | 2020-12-31T23:59:59 | 35.50",
            "Test 4: 10:00 on day 15 | 2020-06-15T10:00:00 | 3 | 2020-06-15T00:00:00 | 2020-06-15T11:00:00 | 30.50",
            "Test 5: 21:00 on day 16 | 2020-06-16T21:00:00 | 4 | 2020-06-15T16:00:00 | 2020-12-31T23:59:59 | 38.95"
    })
    void returnsTheExpectedPrice(String scenario, String applicationDate, int priceList,
                                 String startDate, String endDate, double price) throws Exception {
        mockMvc.perform(get(URL, 1, 35455).param("applicationDate", applicationDate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(35455))
                .andExpect(jsonPath("$.brandId").value(1))
                .andExpect(jsonPath("$.priceList").value(priceList))
                .andExpect(jsonPath("$.startDate").value(startDate))
                .andExpect(jsonPath("$.endDate").value(endDate))
                .andExpect(jsonPath("$.price").value(price))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    void returns404WhenThereIsNoPriceForTheDate() throws Exception {
        mockMvc.perform(get(URL, 1, 35455).param("applicationDate", "2019-01-01T00:00:00"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returns404ForUnknownProduct() throws Exception {
        mockMvc.perform(get(URL, 1, 99999).param("applicationDate", "2020-06-14T10:00:00"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returns400ForInvalidDate() throws Exception {
        mockMvc.perform(get(URL, 1, 35455).param("applicationDate", "14-06-2020"))
                .andExpect(status().isBadRequest());
    }
}
