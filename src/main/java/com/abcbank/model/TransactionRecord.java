
package com.abcbank.model;

import java.time.LocalDateTime;

import com.abcbank.enums.TransactionType;

public class TransactionRecord {

    private TransactionType transactionType;
    private long fromAccountNumber;
    private long toAccountNumber;
    private double amount;
    private LocalDateTime timestamp;
    private String description;
    private long transactionId;
    private static long counter = 1000;

    public TransactionRecord(
        TransactionType transactionType,
        long fromAccountNumber,
        long toAccountNumber,
        double amount,
        String description) {

    this.transactionId = ++counter;
    this.transactionType = transactionType;
    this.fromAccountNumber = fromAccountNumber;
    this.toAccountNumber = toAccountNumber;
    this.amount = amount;
    this.timestamp = LocalDateTime.now();
    this.description = description;
}
    public long getTransactionId() {
    return transactionId;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public long getFromAccountNumber() {
        return fromAccountNumber;
    }

    public long getToAccountNumber() {
        return toAccountNumber;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

   @Override
public String toString() {
    return "Transaction ID: " + transactionId +
            "\nTransaction Type: " + transactionType +
            "\nFrom Account: " + fromAccountNumber +
            "\nTo Account: " + toAccountNumber +
            "\nAmount: " + amount +
            "\nDate: " + timestamp +
            "\nDescription: " + description;
}
}
