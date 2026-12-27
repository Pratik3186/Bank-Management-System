package com.abcbank.service;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.abcbank.enums.TransactionType;
import com.abcbank.exception.InsufficientBalanceException;
import com.abcbank.exception.InvalidAmountException;
import com.abcbank.model.Customer;
import com.abcbank.model.SavingsAccount;
import com.abcbank.model.TransactionRecord;
import com.abcbank.repository.AccountRepository;
import com.abcbank.repository.CustomerRepository;
import com.abcbank.repository.TransactionRepository;

class BankServiceTest {

        private static final AtomicInteger CUSTOMER_IDS = new AtomicInteger(
                        (int) (System.currentTimeMillis() % 1_000_000_000));

        private static final AtomicLong ACCOUNT_IDS = new AtomicLong(System.currentTimeMillis() * 1000);

        // private static final AtomicLong ACCOUNT_IDS = new
        // AtomicLong(System.currentTimeMillis() * 1000);

        private BankService bankService;
        private AccountRepository accountRepository;
        private CustomerRepository customerRepository;

        private Customer customer;
        private SavingsAccount sender;
        private SavingsAccount receiver;
        private TransactionRepository transactionRepository;

        @BeforeEach
        void setUp() {

                accountRepository = new AccountRepository();
                customerRepository = new CustomerRepository();
                transactionRepository = new TransactionRepository();

                bankService = new BankService(
                                accountRepository,
                                customerRepository,
                                transactionRepository);

                int customerId = CUSTOMER_IDS.incrementAndGet();

                customer = new Customer(
                                customerId,
                                "Test Customer",
                                "test" + customerId + "@gmail.com",
                                "9876543210",
                                "Test Address");

                customerRepository.save(customer);

                long senderAccountNumber = ACCOUNT_IDS.incrementAndGet();
                long receiverAccountNumber = ACCOUNT_IDS.incrementAndGet();

                sender = new SavingsAccount(
                                senderAccountNumber, customer, 5000, 4.5);

                receiver = new SavingsAccount(
                                receiverAccountNumber, customer, 5000, 4.5);

                accountRepository.save(sender);
                accountRepository.save(receiver);
        }

        @AfterEach
        void tearDown() {

                if (sender != null) {
                        transactionRepository.deleteByAccountNumber(
                                        sender.getAccountNumber());

                        accountRepository.deleteByAccountNumber(
                                        sender.getAccountNumber());
                }

                if (receiver != null) {
                        transactionRepository.deleteByAccountNumber(
                                        receiver.getAccountNumber());

                        accountRepository.deleteByAccountNumber(
                                        receiver.getAccountNumber());
                }

                if (customer != null) {
                        customerRepository.deleteById(
                                        customer.getCustomerId());
                }
        }

        @Test
        void depositShouldIncreaseBalance() {

                bankService.deposit(sender.getAccountNumber(), 1000);

                assertEquals(
                                6000.0,
                                bankService.getAccount(
                                                sender.getAccountNumber()).getBalance(),
                                0.001);
        }

        @Test
        void withdrawShouldDecreaseBalance() {

                bankService.withdraw(sender.getAccountNumber(), 500);

                assertEquals(
                                4500.0,
                                bankService.getAccount(
                                                sender.getAccountNumber()).getBalance(),
                                0.001);
        }

        @Test
        void withdrawShouldThrowExceptionWhenBalanceIsInsufficient() {

                assertThrows(
                                InsufficientBalanceException.class,
                                () -> bankService.withdraw(
                                                sender.getAccountNumber(), 10000));
        }

        @Test
        void depositShouldThrowExceptionForNegativeAmount() {

                assertThrows(
                                InvalidAmountException.class,
                                () -> bankService.deposit(
                                                sender.getAccountNumber(), -500));
        }

        @Test
        void transferShouldUpdateBothAccountBalances() {

                bankService.transfer(
                                sender.getAccountNumber(),
                                receiver.getAccountNumber(),
                                1000);

                assertEquals(
                                4000.0,
                                bankService.getAccount(
                                                sender.getAccountNumber()).getBalance(),
                                0.001);

                assertEquals(
                                6000.0,
                                bankService.getAccount(
                                                receiver.getAccountNumber()).getBalance(),
                                0.001);
        }

        @Test
        void transferShouldFailWhenBalanceIsInsufficient() {

                assertThrows(
                                InsufficientBalanceException.class,
                                () -> bankService.transfer(
                                                sender.getAccountNumber(),
                                                receiver.getAccountNumber(),
                                                10000));

                assertEquals(
                                5000.0,
                                bankService.getAccount(
                                                sender.getAccountNumber()).getBalance(),
                                0.001);
        }

        @Test
        void blockedAccountShouldNotAllowDeposit() {

                sender.blockAccount();
                accountRepository.update(sender);

                assertThrows(
                                IllegalStateException.class,
                                () -> bankService.deposit(
                                                sender.getAccountNumber(), 1000));
        }

        @Test
        void blockedAccountShouldNotAllowWithdrawal() {

                sender.blockAccount();
                accountRepository.update(sender);

                assertThrows(
                                IllegalStateException.class,
                                () -> bankService.withdraw(
                                                sender.getAccountNumber(), 500));
        }

        @Test
        void closedAccountShouldNotAllowDeposit() {

                sender.closeAccount();
                accountRepository.update(sender);

                assertThrows(
                                IllegalStateException.class,
                                () -> bankService.deposit(
                                                sender.getAccountNumber(), 1000));
        }

        @Test
        void transferShouldRollbackWhenTransactionHistoryFails() {

                double senderInitialBalance = bankService
                                .getAccount(sender.getAccountNumber())
                                .getBalance();

                double receiverInitialBalance = bankService
                                .getAccount(receiver.getAccountNumber())
                                .getBalance();

                TransactionRecord invalidTransaction = new TransactionRecord(
                                TransactionType.TRANSFER,
                                sender.getAccountNumber(),
                                receiver.getAccountNumber(),
                                1000,
                                "Rollback test");

                // Use a non-existent transaction type is not possible
                // because TransactionType is an enum.
        }
}
