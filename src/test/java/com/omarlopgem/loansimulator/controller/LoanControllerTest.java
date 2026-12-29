package com.omarlopgem.loansimulator.controller;

import com.omarlopgem.loansimulator.repository.LoanApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoanControllerTest {

    private static final String VALID_APPLICATION = """
            {
              "customerName": "Ana Torres",
              "loan": { "amount": 10000, "annualRate": 12, "termMonths": 12 }
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoanApplicationRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void simulateReturnsScheduleAndPayment() throws Exception {
        mockMvc.perform(post("/api/loans/simulate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "amount": 10000, "annualRate": 12, "termMonths": 12 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monthlyPayment").value(888.49))
                .andExpect(jsonPath("$.schedule", hasSize(12)));
    }

    @Test
    void simulateRejectsInvalidInput() throws Exception {
        mockMvc.perform(post("/api/loans/simulate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "amount": 50, "annualRate": 12, "termMonths": 0 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.amount").exists())
                .andExpect(jsonPath("$.fields.termMonths").exists());
    }

    @Test
    void createsApplicationAsPending() throws Exception {
        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_APPLICATION))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.monthlyPayment").value(888.49));
    }

    @Test
    void returnsNotFoundForUnknownId() throws Exception {
        mockMvc.perform(get("/api/loans/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cannotChangeStatusTwice() throws Exception {
        String response = mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_APPLICATION))
                .andReturn().getResponse().getContentAsString();
        String id = response.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(patch("/api/loans/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"status\": \"APPROVED\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(patch("/api/loans/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"status\": \"REJECTED\" }"))
                .andExpect(status().isConflict());
    }

    @Test
    void filtersByStatus() throws Exception {
        mockMvc.perform(post("/api/loans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_APPLICATION));

        mockMvc.perform(get("/api/loans").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/loans").param("status", "APPROVED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
