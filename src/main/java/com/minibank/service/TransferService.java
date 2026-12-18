package com.minibank.service;

import com.minibank.config.MinibankProperties;
import com.minibank.domain.Account;
import com.minibank.domain.Transaction;
import com.minibank.domain.TransactionEvent;
import com.minibank.kafka.TransactionEventProducer;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TransferService {

    private static final Logger log = LoggerFactory.getLogger(TransferService.class);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final MinibankProperties properties;
    private final TransactionEventProducer eventProducer;

    public TransferService(AccountRepository accountRepository,
                           TransactionRepository transactionRepository,
                           MinibankProperties properties, TransactionEventProducer eventProducer
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.properties = properties;
        this.eventProducer = eventProducer;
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

        TransactionEvent event = new TransactionEvent(
                UUID.randomUUID().toString(),
                UUID.randomUUID().toString(),
                fromId.toString(),
                toId.toString(),
                amount.doubleValue()
        );
        try {
            eventProducer.publish(event);
        } catch (Exception e) {
            log.error("Не удалось опубликовать событие для перевода {} -> {}: {}",
                    fromId, toId, e.getMessage());
        }
    }
}
