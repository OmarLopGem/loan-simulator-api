package com.omarlopgem.loansimulator.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal annualRate;

    @Column(nullable = false)
    private int termMonths;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyPayment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status = LoanStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected LoanApplication() {
        // Required by JPA
    }

    public LoanApplication(String customerName, BigDecimal amount, BigDecimal annualRate,
                           int termMonths, BigDecimal monthlyPayment) {
        this.customerName = customerName;
        this.amount = amount;
        this.annualRate = annualRate;
        this.termMonths = termMonths;
        this.monthlyPayment = monthlyPayment;
    }

    public Long getId() { return id; }
    public String getCustomerName() { return customerName; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getAnnualRate() { return annualRate; }
    public int getTermMonths() { return termMonths; }
    public BigDecimal getMonthlyPayment() { return monthlyPayment; }
    public LoanStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setStatus(LoanStatus status) { this.status = status; }
}
