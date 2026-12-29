package com.omarlopgem.loansimulator.service;

import com.omarlopgem.loansimulator.dto.LoanApplicationRequest;
import com.omarlopgem.loansimulator.dto.SimulationRequest;
import com.omarlopgem.loansimulator.dto.SimulationResponse;
import com.omarlopgem.loansimulator.exception.InvalidStatusChangeException;
import com.omarlopgem.loansimulator.exception.LoanNotFoundException;
import com.omarlopgem.loansimulator.model.LoanApplication;
import com.omarlopgem.loansimulator.model.LoanStatus;
import com.omarlopgem.loansimulator.repository.LoanApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LoanService {

    private final LoanApplicationRepository repository;
    private final AmortizationCalculator calculator;

    // Constructor injection: Spring passes in the beans this service needs
    public LoanService(LoanApplicationRepository repository, AmortizationCalculator calculator) {
        this.repository = repository;
        this.calculator = calculator;
    }

    public SimulationResponse simulate(SimulationRequest request) {
        return calculator.simulate(request.amount(), request.annualRate(), request.termMonths());
    }

    @Transactional
    public LoanApplication create(LoanApplicationRequest request) {
        SimulationRequest loan = request.loan();
        BigDecimal payment = calculator.monthlyPayment(loan.amount(), loan.annualRate(), loan.termMonths());
        LoanApplication application = new LoanApplication(
                request.customerName().trim(), loan.amount(), loan.annualRate(), loan.termMonths(), payment);
        return repository.save(application);
    }

    @Transactional(readOnly = true)
    public List<LoanApplication> findAll(LoanStatus status) {
        return status == null ? repository.findAll() : repository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public LoanApplication findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new LoanNotFoundException(id));
    }

    @Transactional
    public LoanApplication updateStatus(Long id, LoanStatus newStatus) {
        LoanApplication application = findById(id);

        if (application.getStatus() != LoanStatus.PENDING) {
            throw new InvalidStatusChangeException(
                    "Only PENDING applications can change status; this one is " + application.getStatus());
        }
        if (newStatus == LoanStatus.PENDING) {
            throw new InvalidStatusChangeException("New status must be APPROVED or REJECTED");
        }

        application.setStatus(newStatus);
        return application; // saved automatically when the transaction commits
    }
}
