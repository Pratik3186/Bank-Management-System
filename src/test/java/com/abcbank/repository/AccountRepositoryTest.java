
package com.abcbank.repository;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.abcbank.exception.AccountNotFoundException;
import com.abcbank.model.Customer;
import com.abcbank.model.SavingsAccount;

class AccountRepositoryTest {

    private static final AtomicInteger CUSTOMER_IDS =
            new AtomicInteger(500000000);

    private static final AtomicLong ACCOUNT_IDS =
            new AtomicLong(System.currentTimeMillis() * 1000);

    private AccountRepository accountRepository;
    private CustomerRepository customerRepository;

    private Customer customer;
    private SavingsAccount account;

    @BeforeEach
    void setUp() {

        accountRepository = new AccountRepository();
        customerRepository = new CustomerRepository();

        int customerId = CUSTOMER_IDS.incrementAndGet();
        long accountNumber = ACCOUNT_IDS.incrementAndGet();

        customer = new Customer(
                customerId,
                "Test Customer",
                "test" + customerId + "@gmail.com",
                "9876543210",
                "Bangalore"
        );

        // Save customer first because accounts have a foreign key.
        customerRepository.save(customer);

        account = new SavingsAccount(
                accountNumber,
                customer,
                5000.0,
                4.5
        );
    }

    @AfterEach
    void tearDown() {

        if (account != null) {
            accountRepository.deleteByAccountNumber(
                    account.getAccountNumber()
            );
        }

        if (customer != null) {
            customerRepository.deleteById(
                    customer.getCustomerId()
            );
        }
    }

    @Test
    void saveShouldStoreAccount() {

        accountRepository.save(account);

        assertEquals(
                account.getAccountNumber(),
                accountRepository
                        .findByAccountNumber(account.getAccountNumber())
                        .getAccountNumber()
        );
    }

    @Test
    void duplicateAccountShouldThrowException() {

        accountRepository.save(account);

        assertThrows(
                IllegalArgumentException.class,
                () -> accountRepository.save(account)
        );
    }

    @Test
    void findNonExistingAccountShouldThrowException() {

        long nonExistingAccount = account.getAccountNumber() + 999999;

        assertThrows(
                AccountNotFoundException.class,
                () -> accountRepository.findByAccountNumber(
                        nonExistingAccount
                )
        );
    }

    @Test
    void deleteShouldRemoveAccount() {

        accountRepository.save(account);

        accountRepository.deleteByAccountNumber(
                account.getAccountNumber()
        );

        assertThrows(
                AccountNotFoundException.class,
                () -> accountRepository.findByAccountNumber(
                        account.getAccountNumber()
                )
        );
    }
}
