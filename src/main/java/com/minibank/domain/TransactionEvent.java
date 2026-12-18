package com.minibank.domain;

public class TransactionEvent {
    private String eventId;
    private String transactionId;
    private String fromAccount;
    private String toAccount;
    private double amount;

    public TransactionEvent() {}

    public TransactionEvent(String eventId, String transactionId,
                            String fromAccount, String toAccount, double amount) {
        this.eventId = eventId;
        this.transactionId = transactionId;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getFromAccount() { return fromAccount; }
    public void setFromAccount(String fromAccount) { this.fromAccount = fromAccount; }
    public String getToAccount() { return toAccount; }
    public void setToAccount(String toAccount) { this.toAccount = toAccount; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
