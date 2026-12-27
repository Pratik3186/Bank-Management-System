
package com.abcbank.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

import com.abcbank.model.Customer;

class CustomerRepositoryJdbcTest {

    @Test
    void shouldSaveAndFindCustomer() {

        CustomerRepository repository = new CustomerRepository();

        int customerId = (int) (System.currentTimeMillis() % 1_000_000_000);

        Customer customer = new Customer(
                customerId,
                "Amit",
                "amit" + customerId + "@gmail.com",
                "9876543212",
                "Bangalore"
        );

        try {
            // Save customer
            repository.save(customer);

            // Retrieve customer
            Customer savedCustomer = repository.findById(customerId);

            // Verify
            assertNotNull(savedCustomer);
            assertEquals(customerId, savedCustomer.getCustomerId());
            assertEquals("Amit", savedCustomer.getName());
            assertEquals(customer.getEmail(), savedCustomer.getEmail());

        } finally {
            // Clean up test data
            repository.deleteById(customerId);
        }
    }
}
