package com.minibank.mapper;

import com.minibank.domain.Account;
import com.minibank.domain.Client;
import com.minibank.domain.Transaction;
import com.minibank.dto.response.TransactionResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TransactionMapperTest {
    private final TransactionMapper mapper = new TransactionMapper();

    @Test
    void toResponseMapCorrectly() {
        Client client = new Client("Ivan", "ivan@test.com");
        Account account = new Account("ACC-123", BigDecimal.ZERO, client);
        LocalDateTime now = LocalDateTime.now();
        Transaction transaction = new Transaction(new BigDecimal("500.00"), "TRANSFER_OUT", now, account);

        TransactionResponse response = mapper.toResponse(transaction);

        assertEquals(new BigDecimal("500.00"), response.amount());
        assertEquals("TRANSFER_OUT", response.type());
        assertEquals(now, response.transactionDate());
    }

    @Test
    void toResponseReturnNullWhenTransactionIsNull() {
        assertNull(mapper.toResponse(null));
    }
}
