package com.minibank.mapper;

import com.minibank.domain.Account;
import com.minibank.dto.response.AccountResponse;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {
    public AccountResponse toResponse(Account account) {
        if (account == null) return null;
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getClient() != null ? account.getClient().getId() : null
        );
    }
}
