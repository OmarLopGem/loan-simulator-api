package com.omarlopgem.loansimulator.dto;

import java.math.BigDecimal;
import java.util.List;

public record SimulationResponse(
        BigDecimal monthlyPayment,
        BigDecimal totalInterest,
        BigDecimal totalPaid,
        List<Installment> schedule
) {
}
