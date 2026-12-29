package com.omarlopgem.loansimulator.service;

import com.omarlopgem.loansimulator.dto.Installment;
import com.omarlopgem.loansimulator.dto.SimulationResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AmortizationCalculatorTest {

    private final AmortizationCalculator calculator = new AmortizationCalculator();

    @Test
    void calculatesMonthlyPaymentWithInterest() {
        // 10,000 at 12% a year for 12 months -> 888.49 a month
        BigDecimal payment = calculator.monthlyPayment(
                new BigDecimal("10000"), new BigDecimal("12"), 12);

        assertEquals(new BigDecimal("888.49"), payment);
    }

    @Test
    void splitsAmountEvenlyWhenRateIsZero() {
        BigDecimal payment = calculator.monthlyPayment(
                new BigDecimal("12000"), BigDecimal.ZERO, 12);

        assertEquals(new BigDecimal("1000.00"), payment);
    }

    @Test
    void scheduleEndsWithZeroBalance() {
        SimulationResponse result = calculator.simulate(
                new BigDecimal("10000"), new BigDecimal("12"), 12);

        Installment last = result.schedule().get(11);
        assertEquals(12, result.schedule().size());
        assertEquals(new BigDecimal("0.00"), last.remainingBalance());
    }

    @Test
    void totalPaidEqualsAmountPlusInterest() {
        SimulationResponse result = calculator.simulate(
                new BigDecimal("10000"), new BigDecimal("12"), 12);

        assertEquals(new BigDecimal("10000").add(result.totalInterest()), result.totalPaid());
    }
}
