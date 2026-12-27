
package com.abcbank.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.abcbank.config.DatabaseConnection;
import com.abcbank.model.Customer;

public class CustomerRepository {

    // SAVE CUSTOMER
    public void save(Customer customer) {

        String sql = """
                INSERT INTO customers
                (customer_id, name, email, phone, address)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customer.getCustomerId());
            ps.setString(2, customer.getName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhone());
            ps.setString(5, customer.getAddress());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Customer saved successfully!");
            }

        } catch (SQLException e) {

            System.err.println("Error while saving customer!");
            System.err.println("SQL Error: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());

            throw new RuntimeException("Unable to save customer", e);
        }
    }

    // FIND CUSTOMER BY ID
    public Customer findById(int customerId) {

        String sql = """
                SELECT customer_id, name, email, phone, address
                FROM customers
                WHERE customer_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Customer(
                            rs.getInt("customer_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("address")
                    );
                }
            }

            return null;

        } catch (SQLException e) {

            System.err.println("Error while finding customer!");
            System.err.println("SQL Error: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());

            throw new RuntimeException("Unable to find customer", e);
        }
    }

    // FIND ALL CUSTOMERS
    public List<Customer> findAll() {

        List<Customer> customers = new ArrayList<>();

        String sql = """
                SELECT customer_id, name, email, phone, address
                FROM customers
                ORDER BY customer_id
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("address")
                );

                customers.add(customer);
            }

            return customers;

        } catch (SQLException e) {

            System.err.println("Error while fetching customers!");
            System.err.println("SQL Error: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());

            throw new RuntimeException("Unable to fetch customers", e);
        }
    }

    // DELETE CUSTOMER
    public void deleteById(int customerId) {

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Customer deleted successfully!");
            } else {
                System.out.println("Customer not found!");
            }

        } catch (SQLException e) {

            System.err.println("Error while deleting customer!");
            System.err.println("SQL Error: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());

            throw new RuntimeException("Unable to delete customer", e);
        }
    }
}
