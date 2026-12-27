package com.abcbank.model;

import com.abcbank.enums.AccountStatus;
import com.abcbank.enums.AccountType;
import com.abcbank.exception.InsufficientBalanceException;
import com.abcbank.exception.InvalidAmountException;
import com.abcbank.interfaces.Transaction;

public class Account implements Transaction {

    private long accountNumber;
    private Customer customer;
    private double balance;
    private AccountType accountType;
    private AccountStatus accountStatus;

    public Account(long accountNumber, Customer customer,
            double balance, AccountType accountType) {

        this.accountNumber = accountNumber;
        this.customer = customer;
        this.balance = balance;
        this.accountType = accountType;
        this.accountStatus = AccountStatus.ACTIVE;
    }

    public long getAccountNumber() {
        return accountNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public double getBalance() {
        return balance;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber=" + accountNumber +
                ", customer=" + customer.getName() +
                ", balance=" + balance +
                ", accountType=" + accountType +
                ", accountStatus=" + accountStatus +
                '}';
    }

    public void displayAccountDetails() {
        System.out.println("Account Number: " + accountNumber);
        System.out.println("Customer: " + customer.getName());
        System.out.println("Balance: " + balance);
        System.out.println("Account Type: " + accountType);
        System.out.println("Status: " + accountStatus);
    }

    public void validateAccountStatus() {

        if (accountStatus == AccountStatus.BLOCKED) {
            throw new IllegalStateException(
                    "Account is blocked. Transactions not allowed.");
        }

        if (accountStatus == AccountStatus.CLOSED) {
            throw new IllegalStateException(
                    "Account is closed. Transactions not allowed.");
        }
    }

    public void blockAccount() {
        accountStatus = AccountStatus.BLOCKED;
        System.out.println("Account blocked successfully!");
    }

    public void activateAccount() {

        if (accountStatus == AccountStatus.CLOSED) {
            throw new IllegalStateException(
                    "Closed account cannot be activated.");
        }

        accountStatus = AccountStatus.ACTIVE;
    }

    public void closeAccount() {
        accountStatus = AccountStatus.CLOSED;
        System.out.println("Account closed successfully!");
    }

    @Override
    public void deposit(double amount) {
        validateAccountStatus();

        if (amount <= 0) {
            throw new InvalidAmountException(
                    "Deposit amount must be greater than zero");
        }

        balance += amount;

        System.out.println("Deposit successful!");
        System.out.println("Updated Balance: " + balance);
    }

    @Override
    public void withdraw(double amount) {
        validateAccountStatus();

        if (amount <= 0) {
            throw new InvalidAmountException(
                    "Withdrawal amount must be greater than zero");
        }

        if (amount > balance) {
            throw new InsufficientBalanceException(
                    "Insufficient balance! Available: " + balance);
        }

        balance -= amount;

        System.out.println("Withdrawal successful!");
        System.out.println("Updated Balance: " + balance);
    }
}