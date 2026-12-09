package com.minibank.repository;

import com.minibank.domain.Account;
import com.minibank.domain.Client;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
public class AccountRepositoryTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Test
    void findByAccountNumberReturnAccount() {
        Client client = clientRepository.save(new Client("Repo Test", "repo@test.com"));
        Account account = new Account("ACC-REPO-TEST", new BigDecimal("500.00"), client);
        accountRepository.save(account);

        Optional<Account> foundAccount = accountRepository.findByAccountNumber("ACC-REPO-TEST");

        assertThat(foundAccount).isPresent();
        assertThat(foundAccount.get().getBalance()).isEqualByComparingTo(new BigDecimal("500.00"));
    }

    @Test
    void findByClientIdWithClient_ShouldFetchClientInOneQuery() {
        Client client = clientRepository.save(new Client("Test", "test@test.com"));
        accountRepository.save(new Account("ACC-1", BigDecimal.ZERO, client));
        accountRepository.save(new Account("ACC-2", BigDecimal.ZERO, client));

        var accounts = accountRepository.findByClientIdWithClient(client.getId());

        assertThat(accounts).hasSize(2);
        assertThat(accounts.getFirst().getClient().getName()).isEqualTo("Test");
    }
}
