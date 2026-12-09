package com.minibank.service;

import com.minibank.domain.Account;
import com.minibank.domain.Client;
import com.minibank.dto.response.AccountResponse;
import com.minibank.dto.response.TransactionResponse;
import com.minibank.mapper.AccountMapper;
import com.minibank.mapper.TransactionMapper;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;
    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;

    public AccountService(AccountRepository accountRepository,
                          ClientRepository clientRepository,
                          AccountMapper accountMapper,
                          TransactionMapper transactionMapper) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
        this.accountMapper = accountMapper;
        this.transactionMapper = transactionMapper;
    }

    public AccountResponse openAccount(Long clientId, String accountNumber) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found: " + clientId));

        Account account = new Account(accountNumber, BigDecimal.ZERO);
        account.setClient(client);

        Account savedAccount = accountRepository.save(account);
        return accountMapper.toResponse(savedAccount);
    }

    public List<TransactionResponse> getTransactionsByAccountId(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));

        return account.getTransactions().stream()
                .map(transactionMapper::toResponse)
                .toList();
    }
}
