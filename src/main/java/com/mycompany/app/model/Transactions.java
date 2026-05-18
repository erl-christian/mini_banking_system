package com.mycompany.app.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transactions {
    private int transactionId;
    private Integer senderAccountId;
    private Integer receiverAccountId;
    private BigDecimal amount;
    private String transactionType;
    private Timestamp transaction_at;

    public Transactions(int transactionId, Integer senderAccountId, Integer receiverAccountId, BigDecimal amount, String transactionType, Timestamp transaction_at) {
        this.transactionId = transactionId;
        this.senderAccountId = senderAccountId;
        this.receiverAccountId = receiverAccountId;
        this.amount = amount;
        this.transactionType = transactionType;
        this.transaction_at = transaction_at;
    }


    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public Integer getSenderAccountId() {
        return senderAccountId;
    }

    public void setSenderAccountId(Integer senderAccountId) {
        this.senderAccountId = senderAccountId;
    }

    public Integer getReceiverAccountId() {
        return receiverAccountId;
    }

    public void setReceiverAccountId(Integer receiverAccountId) {
        this.receiverAccountId = receiverAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public Timestamp getTransaction_at() {
        return transaction_at;
    }

    public void setTransaction_at(Timestamp transaction_at) {
        this.transaction_at = transaction_at;
    }

}
