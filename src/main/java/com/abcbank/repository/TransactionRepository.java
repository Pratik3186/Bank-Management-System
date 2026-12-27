
package com.abcbank.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.abcbank.config.DatabaseConnection;
import com.abcbank.enums.TransactionType;
import com.abcbank.model.TransactionRecord;

public class TransactionRepository {

    // SAVE TRANSACTION
    public void save(TransactionRecord transaction) {

        String sql = """
                INSERT INTO transactions
                (transaction_type, from_account_number,
                 to_account_number, amount, description)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, transaction.getTransactionType().name());

            if (transaction.getFromAccountNumber() == 0) {
                ps.setNull(2, Types.BIGINT);
            } else {
                ps.setLong(2, transaction.getFromAccountNumber());
            }

            if (transaction.getToAccountNumber() == 0) {
                ps.setNull(3, Types.BIGINT);
            } else {
                ps.setLong(3, transaction.getToAccountNumber());
            }

            ps.setDouble(4, transaction.getAmount());
            ps.setString(5, transaction.getDescription());

            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
            throw new RuntimeException("Unable to save transaction", e);
        }
    }
    public void save(Connection con, TransactionRecord transaction) {

    String sql = """
            INSERT INTO transactions
            (transaction_type, from_account_number,
             to_account_number, amount, description)
            VALUES (?, ?, ?, ?, ?)
            """;

    try (PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, transaction.getTransactionType().name());

        if (transaction.getFromAccountNumber() == 0) {
            ps.setNull(2, java.sql.Types.BIGINT);
        } else {
            ps.setLong(2, transaction.getFromAccountNumber());
        }

        if (transaction.getToAccountNumber() == 0) {
            ps.setNull(3, java.sql.Types.BIGINT);
        } else {
            ps.setLong(3, transaction.getToAccountNumber());
        }

        ps.setDouble(4, transaction.getAmount());
        ps.setString(5, transaction.getDescription());

        ps.executeUpdate();

    } catch (SQLException e) {
        throw new RuntimeException("Unable to save transaction", e);
    }
}

    public void deleteByAccountNumber(long accountNumber) {

        String sql = """
                DELETE FROM transactions
                WHERE from_account_number = ?
                   OR to_account_number = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);
            ps.setLong(2, accountNumber);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Unable to delete transactions", e);
        }
    }

    // FIND ALL TRANSACTIONS
    public List<TransactionRecord> findAll() {

        List<TransactionRecord> transactions = new ArrayList<>();

        String sql = """
                SELECT * FROM transactions
                ORDER BY transaction_id
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                transactions.add(mapRow(rs));
            }

            return transactions;

        } catch (SQLException e) {
            throw new RuntimeException("Unable to fetch transactions", e);
        }
    }

    // FIND TRANSACTIONS BY ACCOUNT
    public List<TransactionRecord> findByAccountNumber(long accountNumber) {

        List<TransactionRecord> transactions = new ArrayList<>();

        String sql = """
                SELECT * FROM transactions
                WHERE from_account_number = ?
                   OR to_account_number = ?
                ORDER BY transaction_id
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);
            ps.setLong(2, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
            }

            return transactions;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Unable to fetch account transactions", e);
        }
    }

    // MAP DATABASE ROW
    private TransactionRecord mapRow(ResultSet rs) throws SQLException {

        long fromAccount = rs.getLong("from_account_number");
        if (rs.wasNull()) {
            fromAccount = 0;
        }

        long toAccount = rs.getLong("to_account_number");
        if (rs.wasNull()) {
            toAccount = 0;
        }

        return new TransactionRecord(
                TransactionType.valueOf(rs.getString("transaction_type")),
                fromAccount,
                toAccount,
                rs.getDouble("amount"),
                rs.getString("description"));
    }
}
