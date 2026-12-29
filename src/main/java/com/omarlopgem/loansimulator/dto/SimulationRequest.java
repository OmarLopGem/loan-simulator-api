package com.omarlopgem.loansimulator.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SimulationRequest(
        @NotNull @DecimalMin(value = "1000.00", message = "amount must be at least 1000")
        BigDecimal amount,

        @NotNull @DecimalMin(value = "0.00") @DecimalMax(value = "100.00")
        BigDecimal annualRate,

        @Min(value = 1, message = "termMonths must be at least 1")
        @Max(value = 360, message = "termMonths must be at most 360")
        int termMonths
) {
}
