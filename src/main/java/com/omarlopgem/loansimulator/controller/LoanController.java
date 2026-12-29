package com.omarlopgem.loansimulator.controller;

import com.omarlopgem.loansimulator.dto.LoanApplicationRequest;
import com.omarlopgem.loansimulator.dto.SimulationRequest;
import com.omarlopgem.loansimulator.dto.SimulationResponse;
import com.omarlopgem.loansimulator.dto.StatusUpdateRequest;
import com.omarlopgem.loansimulator.model.LoanApplication;
import com.omarlopgem.loansimulator.model.LoanStatus;
import com.omarlopgem.loansimulator.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/simulate")
    public SimulationResponse simulate(@Valid @RequestBody SimulationRequest request) {
        return loanService.simulate(request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanApplication create(@Valid @RequestBody LoanApplicationRequest request) {
        return loanService.create(request);
    }

    @GetMapping
    public List<LoanApplication> findAll(@RequestParam(required = false) LoanStatus status) {
        return loanService.findAll(status);
    }

    @GetMapping("/{id}")
    public LoanApplication findById(@PathVariable Long id) {
        return loanService.findById(id);
    }

    @PatchMapping("/{id}/status")
    public LoanApplication updateStatus(@PathVariable Long id,
                                        @Valid @RequestBody StatusUpdateRequest request) {
        return loanService.updateStatus(id, request.status());
    }
}
