package com.minibank.controller;

import com.minibank.dto.request.AccountRequest;
import com.minibank.dto.request.ClientRequest;
import com.minibank.dto.request.TransferRequest;
import com.minibank.dto.response.AccountResponse;
import com.minibank.dto.response.ClientResponse;
import com.minibank.dto.response.TransactionResponse;
import com.minibank.dto.response.TransferResponse;
import com.minibank.service.AccountService;
import com.minibank.service.ClientService;
import com.minibank.service.TransferService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class BankController {
    private final ClientService clientService;
    private final AccountService accountService;
    private final TransferService transferService;

    public BankController(ClientService clientService, AccountService accountService, TransferService transferService) {
        this.clientService = clientService;
        this.accountService = accountService;
        this.transferService = transferService;
    }

    @PostMapping("/clients")
    public ResponseEntity<ClientResponse> createClient(@RequestBody ClientRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.registerClient(req.name(), req.email()));
    }

    @PostMapping("/accounts")
    public ResponseEntity<AccountResponse> createAccount(@RequestBody AccountRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.openAccount(req.clientId(), req.accountNumber()));
    }

    @PostMapping("/transfers")
    public ResponseEntity<TransferResponse> transfer(@RequestBody TransferRequest req) {
        transferService.transfer(req.fromAccountId(), req.toAccountId(), req.amount());
        return ResponseEntity.ok(new TransferResponse("SUCCESS", "Transfer completed successfully"));
    }

    @GetMapping("/accounts/{id}/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getTransactionsByAccountId(id));
    }
}
