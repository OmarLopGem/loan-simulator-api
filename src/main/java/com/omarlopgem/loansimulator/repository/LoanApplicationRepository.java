package com.omarlopgem.loansimulator.repository;

import com.omarlopgem.loansimulator.model.LoanApplication;
import com.omarlopgem.loansimulator.model.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    // Spring Data builds the query from the method name
    List<LoanApplication> findByStatus(LoanStatus status);
}
