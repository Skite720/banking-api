package com.ritvik.banking.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Account {

    private final String id;
    private final String ownerName;
    private double balance;
    private final List<Transaction> transactionHistory;

    public Account(String ownerName, double initialBalance) {
        if (ownerName == null || ownerName.isBlank()) {
            throw new IllegalArgumentException("Owner name cannot be empty");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.id = UUID.randomUUID().toString();
        this.ownerName = ownerName;
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getOwnerName() { return ownerName; }
    public double getBalance() { return balance; }
    public List<Transaction> getTransactionHistory() { return transactionHistory; }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive");
        balance += amount;
        transactionHistory.add(new Transaction(TransactionType.DEPOSIT, amount, balance));
    }

    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive");
        if (amount > balance) throw new IllegalStateException("Insufficient funds");
        balance -= amount;
        transactionHistory.add(new Transaction(TransactionType.WITHDRAWAL, amount, balance));
    }

    public void recordTransfer(TransactionType type, double amount) {
        transactionHistory.add(new Transaction(type, amount, balance));
    }
}
