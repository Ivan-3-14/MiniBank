package com.minibank.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number")
    private String accountNumber;

    @Column(name = "balance")
    private BigDecimal balance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Transaction> transactions = new ArrayList<>();

    private final AtomicReference<BigDecimal> atomicBalance = new AtomicReference<>(BigDecimal.ZERO);

    public Account() {
    }

    public Account(String accountNumber, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public Account(String accountNumber, BigDecimal balance, Client client) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.client = client;
    }

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void depositUnsafe(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }

    public void withdrawUnsafe(BigDecimal amount) {
        this.balance = this.balance.subtract(amount);
    }

    public synchronized void depositSafe(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }

    public synchronized void withdrawSafe(BigDecimal amount) {
        this.balance = this.balance.subtract(amount);
    }

    public void depositAtomic(BigDecimal amount) {
        atomicBalance.updateAndGet(b -> b.add(amount));
    }

    public void withdrawAtomic(BigDecimal amount) {
        atomicBalance.updateAndGet(b -> b.subtract(amount));
    }

    public BigDecimal getAtomicBalance() {
        return atomicBalance.get();
    }

    public void initAtomicBalance(BigDecimal initial) {
        atomicBalance.set(initial);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Account other)) return false;
        return accountNumber != null && accountNumber.equals(other.accountNumber);
    }

    @Override
    public int hashCode() {
        return accountNumber != null ? accountNumber.hashCode() : 0;
    }
}
