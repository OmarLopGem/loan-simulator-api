package com.omarlopgem.loansimulator.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoanApplicationRequest(
        @NotBlank @Size(max = 100)
        String customerName,

        @NotNull @Valid
        SimulationRequest loan
) {
}
