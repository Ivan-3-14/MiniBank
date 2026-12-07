package com.minibank.service;

import com.minibank.config.MinibankProperties;
import com.minibank.domain.Account;
import com.minibank.domain.Transaction;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransferService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final MinibankProperties properties;

    public TransferService(AccountRepository accountRepository,
                           TransactionRepository transactionRepository,
                           MinibankProperties properties
                           ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.properties = properties;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        if (amount.compareTo(properties.getLargeTransferThreshold()) > 0) {
            System.out.println("ВНИМАНИЕ: Совершается крупный перевод на сумму " + amount);
        }

        Account from = accountRepository.findById(fromId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + fromId));

        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds on account " + fromId);
        }

        from.setBalance(from.getBalance().subtract(amount));
        transactionRepository.save(new Transaction(amount.negate(), "TRANSFER_OUT", LocalDateTime.now(), from));

        Account to = accountRepository.findById(toId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + toId));

        to.setBalance(to.getBalance().add(amount));
        transactionRepository.save(new Transaction(amount, "TRANSFER_IN", LocalDateTime.now(), to));
    }
}
