package com.minibank.service;

import com.minibank.config.MinibankProperties;
import com.minibank.domain.Account;
import com.minibank.domain.Client;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private MinibankProperties properties;
    @InjectMocks
    private TransferService transferService;

    @Test
    void transferSuccess() {
        Long fromId = 1L, toId = 2L;
        BigDecimal amount = new BigDecimal("500.00");
        Client client = new Client("Test", "test@test.com");
        Account fromAccount = new Account("ACC-1", new BigDecimal("1000.00"), client);
        Account toAccount = new Account("ACC-2", new BigDecimal("0.00"), client);

        when(accountRepository.findById(fromId)).thenReturn(Optional.of(fromAccount));
        when(accountRepository.findById(toId)).thenReturn(Optional.of(toAccount));
        when(properties.getLargeTransferThreshold()).thenReturn(new BigDecimal("10000.00"));

        transferService.transfer(fromId, toId, amount);

        assertEquals(new BigDecimal("500.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("500.00"), toAccount.getBalance());
        verify(transactionRepository, times(2)).save(any());
    }

    @Test
    void transferThrowsExceptionWhenInsufficientFunds() {
        Long fromId = 1L, toId = 2L;
        BigDecimal amount = new BigDecimal("1500.00");
        Client client = new Client("Test", "test@test.com");
        Account fromAccount = new Account("ACC-1", new BigDecimal("1000.00"), client);

        when(accountRepository.findById(fromId)).thenReturn(Optional.of(fromAccount));
        lenient().when(properties.getLargeTransferThreshold()).thenReturn(new BigDecimal("10000.00"));

        assertThrows(IllegalStateException.class, () ->
                transferService.transfer(fromId, toId, amount)
        );
        verify(transactionRepository, never()).save(any());
        assertEquals(new BigDecimal("1000.00"), fromAccount.getBalance());
    }

    @Test
    void transferPrintWarningWhenAmountIsLarge() {
        Long fromId = 1L, toId = 2L;
        BigDecimal largeAmount = new BigDecimal("15000.00"); // Больше порога 10000
        Client client = new Client("Test", "test@test.com");
        Account fromAccount = new Account("ACC-1", new BigDecimal("20000.00"), client);
        Account toAccount = new Account("ACC-2", BigDecimal.ZERO, client);
        when(accountRepository.findById(fromId)).thenReturn(Optional.of(fromAccount));
        when(accountRepository.findById(toId)).thenReturn(Optional.of(toAccount));
        when(properties.getLargeTransferThreshold()).thenReturn(new BigDecimal("10000.00"));

        transferService.transfer(fromId, toId, largeAmount);

        verify(properties).getLargeTransferThreshold();
        assertEquals(new BigDecimal("5000.00"), fromAccount.getBalance());
        verify(transactionRepository, times(2)).save(any());
    }

    @Test
    void transferThrowExceptionWhenSenderAccountNotFound() {
        Long invalidFromId = 99L;
        when(accountRepository.findById(invalidFromId)).thenReturn(Optional.empty());
        when(properties.getLargeTransferThreshold()).thenReturn(new BigDecimal("10000.00"));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                transferService.transfer(invalidFromId, 2L, new BigDecimal("100.00"))
        );

        assertTrue(exception.getMessage().contains("Account not found"));
        verify(transactionRepository, never()).save(any());
    }
}
