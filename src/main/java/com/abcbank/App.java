
package com.abcbank;

import java.util.Scanner;

import com.abcbank.model.Account;
import com.abcbank.model.CurrentAccount;
import com.abcbank.model.Customer;
import com.abcbank.model.SavingsAccount;
import com.abcbank.model.TransactionRecord;
import com.abcbank.repository.AccountRepository;
import com.abcbank.repository.CustomerRepository;
import com.abcbank.repository.TransactionRepository;
import com.abcbank.service.BankService;

public class App {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        AccountRepository accountRepository =
                new AccountRepository();

        CustomerRepository customerRepository =
                new CustomerRepository();

        TransactionRepository transactionRepository =
                new TransactionRepository();

        // Create BankService
        BankService bankService = new BankService(
                accountRepository,
                customerRepository,
                transactionRepository
        );

        boolean running = true;

        while (running) {

            System.out.println("\n========== ABC BANK ==========");
            System.out.println("1. Register Customer");
            System.out.println("2. Create Account");
            System.out.println("3. Deposit Money");
            System.out.println("4. Withdraw Money");
            System.out.println("5. Transfer Money");
            System.out.println("6. Check Account Balance");
            System.out.println("7. View All Accounts");
            System.out.println("8. View Transaction History");
            System.out.println("9. Block Account");
            System.out.println("10. Activate Account");
            System.out.println("0. Exit");

            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();

            try {
                switch (choice) {

                    case 1 -> registerCustomer(bankService);

                    case 2 -> createAccount(
                            bankService,
                            accountRepository
                    );

                    case 3 -> deposit(bankService);

                    case 4 -> withdraw(bankService);

                    case 5 -> transfer(bankService);

                    case 6 -> checkBalance(bankService);

                    case 7 -> viewAllAccounts(bankService);

                    case 8 -> viewTransactions(bankService);

                    case 9 -> blockAccount(bankService);

                    case 10 -> activateAccount(bankService);

                    case 0 -> {
                        running = false;
                        System.out.println(
                                "Thank you for using ABC Bank!"
                        );
                    }

                    default -> System.out.println("Invalid choice!");
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        scanner.close();
    }

    // REGISTER CUSTOMER
    private static void registerCustomer(BankService bankService) {

        System.out.print("Customer ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Name: ");
        String name = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        System.out.print("Address: ");
        String address = scanner.nextLine();

        Customer customer = new Customer(
                id, name, email, phone, address
        );

        bankService.registerCustomer(customer);
    }

    // CREATE ACCOUNT
    private static void createAccount(
            BankService bankService,
            AccountRepository accountRepository) {

        System.out.print("Customer ID: ");
        int customerId = scanner.nextInt();

        Customer customer = bankService.getCustomer(customerId);

        if (customer == null) {
            System.out.println("Customer not found!");
            return;
        }

        System.out.print("Account Number: ");
        long accountNumber = scanner.nextLong();

        System.out.print("Initial Balance: ");
        double balance = scanner.nextDouble();

        System.out.println("1. Savings Account");
        System.out.println("2. Current Account");

        int type = scanner.nextInt();

        Account account;

        if (type == 1) {
            account = new SavingsAccount(
                    accountNumber, customer, balance, 4.5
            );
        } else if (type == 2) {
            account = new CurrentAccount(
                    accountNumber, customer, balance, 2000
            );
        } else {
            System.out.println("Invalid account type!");
            return;
        }

        accountRepository.save(account);

        System.out.println("Account created successfully!");
    }

    // DEPOSIT
    private static void deposit(BankService bankService) {

        System.out.print("Account Number: ");
        long accountNumber = scanner.nextLong();

        System.out.print("Amount: ");
        double amount = scanner.nextDouble();

        bankService.deposit(accountNumber, amount);
    }

    // WITHDRAW
    private static void withdraw(BankService bankService) {

        System.out.print("Account Number: ");
        long accountNumber = scanner.nextLong();

        System.out.print("Amount: ");
        double amount = scanner.nextDouble();

        bankService.withdraw(accountNumber, amount);
    }

    // TRANSFER
    private static void transfer(BankService bankService) {

        System.out.print("Sender Account: ");
        long sender = scanner.nextLong();

        System.out.print("Receiver Account: ");
        long receiver = scanner.nextLong();

        System.out.print("Amount: ");
        double amount = scanner.nextDouble();

        bankService.transfer(sender, receiver, amount);
    }

    // CHECK BALANCE
    private static void checkBalance(BankService bankService) {

        System.out.print("Account Number: ");
        long accountNumber = scanner.nextLong();

        Account account = bankService.getAccount(accountNumber);

        System.out.println(
                "Available Balance: " + account.getBalance()
        );
    }

    // VIEW ALL ACCOUNTS
    private static void viewAllAccounts(BankService bankService) {

        for (Account account : bankService.getAllAccounts()) {
            account.displayAccountDetails();
            System.out.println("-------------------------");
        }
    }

    // VIEW TRANSACTION HISTORY
    private static void viewTransactions(BankService bankService) {

        for (TransactionRecord transaction :
                bankService.getAllTransactions()) {

            System.out.println(transaction);
            System.out.println("-------------------------");
        }
    }

    // BLOCK ACCOUNT
    private static void blockAccount(BankService bankService) {

        System.out.print("Account Number: ");
        long accountNumber = scanner.nextLong();

        Account account = bankService.getAccount(accountNumber);
        account.blockAccount();

        new AccountRepository().update(account);

        System.out.println("Account blocked successfully!");
    }

    // ACTIVATE ACCOUNT
    private static void activateAccount(BankService bankService) {

        System.out.print("Account Number: ");
        long accountNumber = scanner.nextLong();

        Account account = bankService.getAccount(accountNumber);
        account.activateAccount();

        new AccountRepository().update(account);

        System.out.println("Account activated successfully!");
    }
}
