package com.abcbank.model;

import com.abcbank.enums.AccountType;

public class CurrentAccount extends Account {

    private double overdraftLimit;

    public CurrentAccount(long accountNumber,
                          Customer customer,
                          double balance,
                          double overdraftLimit) {

        super(accountNumber, customer, balance, AccountType.CURRENT);
        this.overdraftLimit = overdraftLimit;
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public void displayAccountDetails() {
        super.displayAccountDetails();
        System.out.println("Overdraft Limit: " + overdraftLimit);
    }
}