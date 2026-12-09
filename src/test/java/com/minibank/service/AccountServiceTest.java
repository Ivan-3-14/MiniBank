package com.minibank.service;

import com.minibank.domain.Account;
import com.minibank.domain.Client;
import com.minibank.domain.Transaction;
import com.minibank.dto.response.AccountResponse;
import com.minibank.dto.response.TransactionResponse;
import com.minibank.mapper.AccountMapper;
import com.minibank.mapper.TransactionMapper;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private AccountMapper accountMapper;
    @Mock
    private TransactionMapper transactionMapper;

    @InjectMocks
    private AccountService accountService;

    @Test
    void createAccountSuccessfully() {
        Long clientId = 1L;
        String accountNumber = "ACC-123";
        Client client = new Client("Ivan", "ivan@test.com");
        Account savedAccount = new Account(accountNumber, BigDecimal.ZERO, client);
        AccountResponse expectedResponse = new AccountResponse(1L, accountNumber, BigDecimal.ZERO, clientId);

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);
        when(accountMapper.toResponse(savedAccount)).thenReturn(expectedResponse);

        AccountResponse actualResponse = accountService.openAccount(clientId, accountNumber);

        assertNotNull(actualResponse);
        assertEquals(accountNumber, actualResponse.accountNumber());
        verify(clientRepository).findById(clientId);
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void throwExceptionWhenClientNotFound() {
        Long nonExistentClientId = 99L;
        String accountNumber = "ACC-999";
        when(clientRepository.findById(nonExistentClientId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            accountService.openAccount(nonExistentClientId, accountNumber)
        );

        assertTrue(exception.getMessage().contains("Client not found"));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void getTransactionsByAccountIdReturnListOfTransactions() {
        Long accountId = 1L;
        Client client = new Client("Ivan", "ivan@test.com");
        Account account = new Account("ACC-123", BigDecimal.ZERO, client);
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
        account.getTransactions().add(tx1);
        account.getTransactions().add(tx2);

        TransactionResponse response1 = new TransactionResponse(
                1L,
                new BigDecimal("100.00"),
                "TRANSFER_IN",
                LocalDateTime.now()
        );
        TransactionResponse response2 = new TransactionResponse(
                2L,
        new BigDecimal("50.00"),
                "TRANSFER_OUT",
                LocalDateTime.now()
        );

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(transactionMapper.toResponse(tx1)).thenReturn(response1);
        when(transactionMapper.toResponse(tx2)).thenReturn(response2);

        List<TransactionResponse> result = accountService.getTransactionsByAccountId(accountId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(new BigDecimal("100.00"), result.getFirst().amount());
        verify(transactionMapper, times(2)).toResponse(any(Transaction.class));
    }

    @Test
    void getTransactionsByAccountIdThrowExceptionWhenAccountNotFound() {
        Long nonExistentAccountId = 999L;
        when(accountRepository.findById(nonExistentAccountId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            accountService.getTransactionsByAccountId(nonExistentAccountId)
        );

        assertTrue(exception.getMessage().contains("Account not found"));
        verify(transactionMapper, never()).toResponse(any(Transaction.class));
    }
}
