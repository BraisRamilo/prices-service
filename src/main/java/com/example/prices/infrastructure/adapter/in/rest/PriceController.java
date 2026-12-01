package com.example.prices.infrastructure.adapter.in.rest;

import com.example.prices.application.port.in.GetApplicablePriceUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * Input adapter exposing the prices query over REST.
 */
@RestController
@RequestMapping("/api/v1/brands/{brandId}/products/{productId}")
@Validated
@Tag(name = "Prices")
public class PriceController {

    private static final Logger log = LoggerFactory.getLogger(PriceController.class);

    private final GetApplicablePriceUseCase getApplicablePriceUseCase;

    public PriceController(GetApplicablePriceUseCase getApplicablePriceUseCase) {
        this.getApplicablePriceUseCase = getApplicablePriceUseCase;
    }

    @Operation(summary = "Get the price applicable to a product of a brand at a given date")
    @ApiResponse(responseCode = "200", description = "Applicable price found")
    @ApiResponse(responseCode = "400", description = "Invalid parameters")
    @ApiResponse(responseCode = "404", description = "No applicable price for the given parameters")
    @GetMapping("/price")
    public PriceResponse getApplicablePrice(
            @Parameter(description = "Brand (chain) identifier. 1 = ZARA", example = "1")
            @PathVariable("brandId") @Positive Long brandId,
            @Parameter(description = "Product identifier", example = "35455")
            @PathVariable("productId") @Positive Long productId,
            @Parameter(description = "Application date (ISO-8601 local date-time)", example = "2020-06-14T10:00:00")
            @RequestParam("applicationDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime applicationDate) {

        log.info("GET price request: brandId={}, productId={}, applicationDate={}",
                brandId, productId, applicationDate);
        return PriceResponse.from(getApplicablePriceUseCase.getApplicablePrice(brandId, productId, applicationDate));
    }
}
