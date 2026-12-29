package com.omarlopgem.loansimulator.service;

import com.omarlopgem.loansimulator.dto.Installment;
import com.omarlopgem.loansimulator.dto.SimulationResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds a fixed-payment (French) amortization schedule.
 * BigDecimal is used instead of double to avoid rounding errors with money.
 */
@Component
public class AmortizationCalculator {

    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_EVEN);
    private static final BigDecimal TWELVE_HUNDRED = new BigDecimal("1200");

    public BigDecimal monthlyPayment(BigDecimal amount, BigDecimal annualRate, int termMonths) {
        if (annualRate.signum() == 0) {
            return money(amount.divide(BigDecimal.valueOf(termMonths), MC));
        }
        BigDecimal monthlyRate = annualRate.divide(TWELVE_HUNDRED, MC);
        // payment = P * r / (1 - (1 + r)^-n)
        BigDecimal factor = BigDecimal.ONE.add(monthlyRate).pow(termMonths, MC);
        BigDecimal payment = amount.multiply(monthlyRate, MC)
                .multiply(factor, MC)
                .divide(factor.subtract(BigDecimal.ONE), MC);
        return money(payment);
    }

    public SimulationResponse simulate(BigDecimal amount, BigDecimal annualRate, int termMonths) {
        BigDecimal payment = monthlyPayment(amount, annualRate, termMonths);
        BigDecimal monthlyRate = annualRate.divide(TWELVE_HUNDRED, MC);

        List<Installment> schedule = new ArrayList<>();
        BigDecimal balance = amount;
        BigDecimal totalInterest = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;

        for (int month = 1; month <= termMonths; month++) {
            BigDecimal interest = money(balance.multiply(monthlyRate, MC));
            BigDecimal principal = payment.subtract(interest);
            BigDecimal currentPayment = payment;

            // The last payment absorbs the cents left over from rounding
            if (month == termMonths) {
                principal = balance;
                currentPayment = principal.add(interest);
            }

            balance = balance.subtract(principal);
            totalInterest = totalInterest.add(interest);
            totalPaid = totalPaid.add(currentPayment);
            schedule.add(new Installment(month, currentPayment, interest, principal, money(balance)));
        }

        return new SimulationResponse(payment, money(totalInterest), money(totalPaid), schedule);
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
