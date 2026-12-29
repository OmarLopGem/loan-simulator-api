package com.omarlopgem.loansimulator.dto;

import java.math.BigDecimal;

public record Installment(
        int number,
        BigDecimal payment,
        BigDecimal interest,
        BigDecimal principal,
        BigDecimal remainingBalance
) {
}
