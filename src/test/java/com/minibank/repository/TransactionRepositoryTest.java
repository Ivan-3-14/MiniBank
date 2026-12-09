package com.minibank.repository;

import com.minibank.domain.Account;
import com.minibank.domain.Client;
import com.minibank.domain.Transaction;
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
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class TransactionRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Test
    void findByAccountIdReturnListOfTransactions() {
        Client client = clientRepository.save(new Client("Test", "tx@test.com"));
        Account account = accountRepository.save(new Account("ACC-TX", BigDecimal.ZERO, client));
        Transaction tx1 = new Transaction(
                new BigDecimal("100.00"),
                "TRANSFER_IN",
                LocalDateTime.now(),
                account
        );
        Transaction tx2 = new Transaction(
                new BigDecimal("50.00"),
                "TRANSFER_OUT",
                LocalDateTime.now(),
                account
        );
        transactionRepository.saveAll(List.of(tx1, tx2));

        List<Transaction> transactions = transactionRepository.findByAccountId(account.getId());

        assertThat(transactions).hasSize(2);
        assertThat(transactions)
                .extracting(Transaction::getType)
                .containsExactlyInAnyOrder("TRANSFER_IN", "TRANSFER_OUT");
    }
}
