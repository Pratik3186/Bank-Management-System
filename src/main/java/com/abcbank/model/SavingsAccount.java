package com.abcbank.model;

import com.abcbank.enums.AccountType;

public class SavingsAccount extends Account {

    private double interestRate;

    public SavingsAccount(long accountNumber,
                          Customer customer,
                          double balance,
                          double interestRate) {

        super(accountNumber, customer, balance, AccountType.SAVINGS);
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }

    @Override
    public void displayAccountDetails() {
        super.displayAccountDetails();
        System.out.println("Interest Rate: " + interestRate + "%");
    }
}