package com.minibank.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minibank.dto.request.AccountRequest;
import com.minibank.dto.request.TransferRequest;
import com.minibank.dto.response.AccountResponse;
import com.minibank.dto.response.ClientResponse;
import com.minibank.dto.response.TransactionResponse;
import com.minibank.exception.GlobalExceptionHandler;
import com.minibank.service.AccountService;
import com.minibank.service.ClientService;
import com.minibank.service.TransferService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BankController.class)
@Import(GlobalExceptionHandler.class)
class BankControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClientService clientService;
    @MockBean
    private AccountService accountService;
    @MockBean
    private TransferService transferService;

    @Test
    void createClientReturn201AndClientResponse() throws Exception {
        ClientResponse mockResponse = new ClientResponse(1L, "Ivan", "ivan@test.com");
        when(clientService.registerClient(anyString(), anyString())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Ivan\", \"email\": \"ivan@test.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Ivan"))
                .andExpect(jsonPath("$.email").value("ivan@test.com"));
    }

    @Test
    void createAccountReturn201() throws Exception {
        AccountRequest request = new AccountRequest(1L, "ACC-123");
        AccountResponse response = new AccountResponse(10L, "ACC-123", BigDecimal.ZERO, 1L);
        when(accountService.openAccount(anyLong(), anyString())).thenReturn(response);

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.accountNumber").value("ACC-123"));
    }

    @Test
    void transferReturn200() throws Exception {
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("100.00"));

        doNothing().when(transferService).transfer(anyLong(), anyLong(), any(BigDecimal.class));

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void getTransactionsReturn200AndList() throws Exception {
        Long accountId = 1L;
        List<TransactionResponse> responses = List.of(
                new TransactionResponse(1L, new BigDecimal("100.00"), "TRANSFER_OUT", null),
                new TransactionResponse(2L, new BigDecimal("50.00"), "TRANSFER_IN", null)
        );

        when(accountService.getTransactionsByAccountId(accountId)).thenReturn(responses);

        mockMvc.perform(get("/api/v1/accounts/{id}/transactions", accountId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].amount").value(100.00));
    }

    @Test
    void transferReturn404WhenAccountNotFound() throws Exception {
        TransferRequest request = new TransferRequest(1L, 999L, new BigDecimal("100.00"));

        doThrow(new IllegalArgumentException("Account not found: 999"))
                .when(transferService).transfer(anyLong(), anyLong(), any(BigDecimal.class));

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound()) // Ожидаем 404
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Account not found: 999"));
    }

    @Test
    void transferReturn409WhenInsufficientFunds() throws Exception {

        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("99999.00"));

        doThrow(new IllegalStateException("Insufficient funds on account 1"))
                .when(transferService).transfer(anyLong(), anyLong(), any(BigDecimal.class));

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()) // Ожидаем 409
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("Insufficient funds on account 1"));
    }
}
