
package com.abcbank.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.abcbank.config.DatabaseConnection;
import com.abcbank.enums.AccountStatus;
import com.abcbank.enums.AccountType;
import com.abcbank.exception.AccountNotFoundException;
import com.abcbank.exception.InsufficientBalanceException;
import com.abcbank.model.Account;
import com.abcbank.model.CurrentAccount;
import com.abcbank.model.Customer;
import com.abcbank.model.SavingsAccount;
import com.abcbank.model.TransactionRecord;

public class AccountRepository {

    // SAVE ACCOUNT
    public void save(Account account) {

        String sql = """
                INSERT INTO accounts
                (account_number, customer_id, balance, account_type,
                 account_status, interest_rate, overdraft_limit)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, account.getAccountNumber());
            ps.setInt(2, account.getCustomer().getCustomerId());
            ps.setDouble(3, account.getBalance());
            ps.setString(4, account.getAccountType().name());
            ps.setString(5, account.getAccountStatus().name());

            if (account instanceof SavingsAccount savings) {
                ps.setDouble(6, savings.getInterestRate());
                ps.setNull(7, Types.NUMERIC);

            } else if (account instanceof CurrentAccount current) {
                ps.setNull(6, Types.NUMERIC);
                ps.setDouble(7, current.getOverdraftLimit());

            } else {
                ps.setNull(6, Types.NUMERIC);
                ps.setNull(7, Types.NUMERIC);
            }

            ps.executeUpdate();

            System.out.println("Account saved successfully!");

        } catch (SQLException e) {

            System.err.println("SQL Error: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());

            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "Account already exists: "
                                + account.getAccountNumber(),
                        e);
            }

            throw new RuntimeException("Unable to save account", e);
        }
    }

    public void transferWithTransaction(
            long fromAccount,
            long toAccount,
            double amount,
            TransactionRecord transaction) {

        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        if (fromAccount == toAccount) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        String selectSql = """
                SELECT balance, account_status
                FROM accounts
                WHERE account_number = ?
                FOR UPDATE
                """;

        String updateSql = """
                UPDATE accounts
                SET balance = ?
                WHERE account_number = ?
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                // Lock accounts in consistent order to reduce deadlocks
                long first = Math.min(fromAccount, toAccount);
                long second = Math.max(fromAccount, toAccount);

                AccountSnapshot firstAccount = lockAccount(con, selectSql, first);

                AccountSnapshot secondAccount = lockAccount(con, selectSql, second);

                AccountSnapshot sender = fromAccount == first ? firstAccount : secondAccount;

                AccountSnapshot receiver = toAccount == first ? firstAccount : secondAccount;

                if (!"ACTIVE".equals(sender.status())) {
                    throw new IllegalStateException("Sender account is not active");
                }

                if (!"ACTIVE".equals(receiver.status())) {
                    throw new IllegalStateException("Receiver account is not active");
                }

                if (sender.balance() < amount) {
                    throw new InsufficientBalanceException(
                            "Insufficient balance");
                }

                double newSenderBalance = sender.balance() - amount;
                double newReceiverBalance = receiver.balance() + amount;

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {

                    ps.setDouble(1, newSenderBalance);
                    ps.setLong(2, fromAccount);
                    ps.executeUpdate();

                    ps.setDouble(1, newReceiverBalance);
                    ps.setLong(2, toAccount);
                    ps.executeUpdate();
                }

                // Insert history using the SAME connection
                new TransactionRepository().save(con, transaction);

                con.commit();

            } catch (Exception e) {

                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                if (e instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }

                throw new RuntimeException("Transfer failed", e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database transaction failed", e);
        }
    }

    public void testRollback(Connection con) throws SQLException {

        String sql = """
                INSERT INTO transactions
                (transaction_type, amount)
                VALUES ('INVALID_TYPE', 1000)
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    private AccountSnapshot lockAccount(
            Connection con,
            String sql,
            long accountNumber) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new AccountNotFoundException(
                            "Account not found: " + accountNumber);
                }

                return new AccountSnapshot(
                        rs.getDouble("balance"),
                        rs.getString("account_status"));
            }
        }
    }

    private record AccountSnapshot(double balance, String status) {
    }

    public void updateWithTransaction(
            Account account,
            TransactionRecord transaction) {

        String sql = """
                UPDATE accounts
                SET balance = ?,
                    account_status = ?
                WHERE account_number = ?
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setDouble(1, account.getBalance());
                ps.setString(2, account.getAccountStatus().name());
                ps.setLong(3, account.getAccountNumber());

                int rows = ps.executeUpdate();

                if (rows == 0) {
                    throw new AccountNotFoundException(
                            "Account not found: " + account.getAccountNumber());
                }

                // Save transaction using the SAME connection
                new TransactionRepository().save(con, transaction);

                // Both operations succeeded
                con.commit();

            } catch (Exception e) {

                // Undo both operations
                con.rollback();
                throw new RuntimeException(
                        "Transaction failed. Changes rolled back.", e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database transaction failed.", e);
        }
    }

    public void transferAccounts(Account sender, Account receiver) {

        String sql = """
                UPDATE accounts
                SET balance = ?, account_status = ?
                WHERE account_number = ?
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            // Disable automatic commit
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                // Update sender
                ps.setDouble(1, sender.getBalance());
                ps.setString(2, sender.getAccountStatus().name());
                ps.setLong(3, sender.getAccountNumber());

                int senderRows = ps.executeUpdate();

                if (senderRows != 1) {
                    throw new SQLException("Sender account update failed");
                }

                // Update receiver
                ps.setDouble(1, receiver.getBalance());
                ps.setString(2, receiver.getAccountStatus().name());
                ps.setLong(3, receiver.getAccountNumber());

                int receiverRows = ps.executeUpdate();

                if (receiverRows != 1) {
                    throw new SQLException("Receiver account update failed");
                }

                // Save both updates permanently
                con.commit();

                System.out.println("Transfer committed successfully!");

            } catch (SQLException e) {

                // Undo both updates
                con.rollback();

                throw new RuntimeException(
                        "Transfer failed. Transaction rolled back!", e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database transaction failed!", e);
        }
    }

    // FIND ACCOUNT BY ACCOUNT NUMBER

    public Account findByAccountNumber(long accountNumber) {

        String sql = """
                SELECT * FROM accounts
                WHERE account_number = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapRowToAccount(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Unable to find account", e);
        }

        throw new AccountNotFoundException(
                "Account not found: " + accountNumber);
    }

    public void update(Account account) {

        String sql = """
                UPDATE accounts
                SET balance = ?,
                    account_status = ?
                WHERE account_number = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, account.getBalance());
            ps.setString(2, account.getAccountStatus().name());
            ps.setLong(3, account.getAccountNumber());

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new AccountNotFoundException(
                        "Account not found: " + account.getAccountNumber());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Unable to update account", e);
        }
    }

    // FIND ALL ACCOUNTS
    public List<Account> findAll() {

        List<Account> accounts = new ArrayList<>();

        String sql = "SELECT * FROM accounts ORDER BY account_number";

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                accounts.add(mapRowToAccount(rs));
            }

            return accounts;

        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
            throw new RuntimeException("Unable to fetch accounts", e);
        }
    }

    // DELETE ACCOUNT
    public void deleteByAccountNumber(long accountNumber) {

        String sql = """
                DELETE FROM accounts
                WHERE account_number = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Account deleted successfully!");
            } else {
                System.out.println("Account not found!");
            }

        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
            throw new RuntimeException("Unable to delete account", e);
        }
    }

    // MAP DATABASE ROW TO JAVA OBJECT
    private Account mapRowToAccount(ResultSet rs) throws SQLException {

        long accountNumber = rs.getLong("account_number");
        int customerId = rs.getInt("customer_id");

        double balance = rs.getDouble("balance");

        AccountType accountType = AccountType.valueOf(rs.getString("account_type"));

        AccountStatus accountStatus = AccountStatus.valueOf(rs.getString("account_status"));

        // Retrieve customer
        CustomerRepository customerRepository = new CustomerRepository();

        Customer customer = customerRepository.findById(customerId);

        if (customer == null) {
            throw new SQLException("Customer not found: " + customerId);
        }

        Account account;

        if (accountType == AccountType.SAVINGS) {

            double interestRate = rs.getDouble("interest_rate");

            account = new SavingsAccount(
                    accountNumber, customer, balance, interestRate);

        } else {

            double overdraftLimit = rs.getDouble("overdraft_limit");

            account = new CurrentAccount(
                    accountNumber, customer, balance, overdraftLimit);
        }

        // Restore account status
        if (accountStatus == AccountStatus.BLOCKED) {
            account.blockAccount();
        } else if (accountStatus == AccountStatus.CLOSED) {
            account.closeAccount();
        }

        return account;
    }
}
