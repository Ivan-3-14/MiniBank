package com.minibank.controller;

import com.minibank.domain.Account;
import com.minibank.domain.Client;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class BankControllerIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void transferRollbackWhenReceiverNotFound() throws Exception {
        String uniqueSuffix = UUID.randomUUID().toString();
        Client client = clientRepository.save(
                new Client("Rollback Test", "rollback-" + uniqueSuffix + "@test.com")
        );
        Account fromAcc = accountRepository.save(
                new Account("ACC-" + uniqueSuffix, new BigDecimal("1000.00"), client)
        );

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format(
                                "{\"fromAccountId\": %d, \"toAccountId\": 9999, \"amount\": 500.00}",
                                fromAcc.getId()
                        )))
                .andExpect(status().isNotFound());

        Account updatedFrom = accountRepository.findById(fromAcc.getId()).orElseThrow();
        assertThat(updatedFrom.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
    }
}
