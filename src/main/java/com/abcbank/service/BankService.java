
package com.abcbank.service;

import java.util.List;

import com.abcbank.enums.TransactionType;
import com.abcbank.model.Account;
import com.abcbank.model.Customer;
import com.abcbank.model.TransactionRecord;
import com.abcbank.repository.AccountRepository;
import com.abcbank.repository.CustomerRepository;
import com.abcbank.repository.TransactionRepository;

public class BankService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    // CONSTRUCTOR INJECTION
    public BankService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    // REGISTER CUSTOMER
    public void registerCustomer(Customer customer) {
        customerRepository.save(customer);
        System.out.println("Customer registered successfully!");
    }

    // FIND CUSTOMER
    public Customer getCustomer(int customerId) {
        return customerRepository.findById(customerId);
    }

    // FIND ACCOUNT
    public Account getAccount(long accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    // DEPOSIT
    public void deposit(long accountNumber, double amount) {

    Account account = getAccount(accountNumber);

    account.deposit(amount);

    TransactionRecord transaction = new TransactionRecord(
            TransactionType.DEPOSIT,
            accountNumber,
            0,
            amount,
            "Money deposited"
    );

    accountRepository.updateWithTransaction(account, transaction);

    System.out.println("Deposit successful!");
}

    // WITHDRAW
    public void withdraw(long accountNumber, double amount) {

    Account account = getAccount(accountNumber);

    account.withdraw(amount);

    TransactionRecord transaction = new TransactionRecord(
            TransactionType.WITHDRAWAL,
            accountNumber,
            0,
            amount,
            "Money withdrawn"
    );

    accountRepository.updateWithTransaction(account, transaction);

    System.out.println("Withdrawal successful!");
}

    // TRANSFER
    public void transfer(
        long fromAccountNumber,
        long toAccountNumber,
        double amount) {

    TransactionRecord transaction = new TransactionRecord(
            TransactionType.TRANSFER,
            fromAccountNumber,
            toAccountNumber,
            amount,
            "Money transferred successfully"
    );

    accountRepository.transferWithTransaction(
            fromAccountNumber,
            toAccountNumber,
            amount,
            transaction
    );

    System.out.println("Transfer successful!");
}

    // GET ALL ACCOUNTS
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // GET ALL CUSTOMERS
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // GET ALL TRANSACTIONS
    public List<TransactionRecord> getAllTransactions() {
        return transactionRepository.findAll();
    }

    // GET TRANSACTIONS BY ACCOUNT
    public List<TransactionRecord> getTransactionsByAccount(
            long accountNumber) {

        getAccount(accountNumber);

        return transactionRepository.findByAccountNumber(accountNumber);
    }
}
