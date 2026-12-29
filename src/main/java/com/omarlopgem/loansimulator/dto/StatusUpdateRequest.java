package com.omarlopgem.loansimulator.dto;

import com.omarlopgem.loansimulator.model.LoanStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull LoanStatus status) {
}
