package com.minibank.mapper;

import com.minibank.domain.Account;
import com.minibank.domain.Client;
import com.minibank.dto.response.AccountResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AccountMapperTest {
    private final AccountMapper mapper = new AccountMapper();

    @Test
    void toResponseMapCorrectly() {
        Client client = new Client("Ivan", "ivan@test.com");
        Account account = new Account("ACC-123", new BigDecimal("1000.00"), client);

        AccountResponse response = mapper.toResponse(account);

        assertEquals("ACC-123", response.accountNumber());
        assertEquals(new BigDecimal("1000.00"), response.balance());
    }

    @Test
    void toResponseReturnNullWhenAccountIsNull() {
        assertNull(mapper.toResponse(null));
    }
}
