
package com.banksystem.service;

import com.banksystem.dao.CustomerDAO;
import com.banksystem.model.Customer;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class CustomerService {

    private final Connection connection;
    private final CustomerDAO customerDAO;

    public CustomerService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.connection = connection;
        this.customerDAO = new CustomerDAO(connection);
    }


    // Register Customer
    public Long registerCustomer(Customer customer)
            throws SQLException {

        validateCustomer(customer);

        if (customerDAO.getCustomerByEmail(customer.getEmail()) != null) {
            throw new IllegalArgumentException(
                    "Email already exists.");
        }

        if (customerDAO.getCustomerByPhone(customer.getPhone()) != null) {
            throw new IllegalArgumentException(
                    "Phone number already exists.");
        }

        return executeTransaction(
                () -> customerDAO.addCustomer(customer));
    }


    // Get Customer By ID
    public Customer getCustomerById(Long customerId)
            throws SQLException {

        validateId(customerId, "Customer ID");

        return customerDAO.getCustomerById(customerId);
    }


    // Get Customer By Email
    public Customer getCustomerByEmail(String email)
            throws SQLException {

        validateString(email, "Email");

        return customerDAO.getCustomerByEmail(email.trim());
    }


    // Get Customer By Phone
    public Customer getCustomerByPhone(String phone)
            throws SQLException {

        validateString(phone, "Phone");

        return customerDAO.getCustomerByPhone(phone.trim());
    }


    // Get All Customers
    public List<Customer> getAllCustomers()
            throws SQLException {

        return customerDAO.getAllCustomers();
    }


    // Update Customer
    public boolean updateCustomer(Customer customer)
            throws SQLException {

        validateCustomer(customer);
        validateId(customer.getCustomerId(), "Customer ID");

        return executeTransaction(() -> {

            Customer existingCustomer =
                    customerDAO.getCustomerById(
                            customer.getCustomerId());

            if (existingCustomer == null) {
                return false;
            }

            Customer emailOwner =
                    customerDAO.getCustomerByEmail(
                            customer.getEmail());

            if (emailOwner != null
                    && !emailOwner.getCustomerId().equals(
                    customer.getCustomerId())) {

                throw new IllegalArgumentException(
                        "Email already exists.");
            }

            Customer phoneOwner =
                    customerDAO.getCustomerByPhone(
                            customer.getPhone());

            if (phoneOwner != null
                    && !phoneOwner.getCustomerId().equals(
                    customer.getCustomerId())) {

                throw new IllegalArgumentException(
                        "Phone number already exists.");
            }

            return customerDAO.updateCustomer(customer);
        });
    }


    // Delete Customer
    public boolean deleteCustomer(Long customerId)
            throws SQLException {

        validateId(customerId, "Customer ID");

        return executeTransaction(() -> {

            Customer customer =
                    customerDAO.getCustomerById(customerId);

            if (customer == null) {
                return false;
            }

            return customerDAO.deleteCustomer(customerId);
        });
    }


    // Validation
    private void validateCustomer(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null.");
        }
    }


    private void validateId(Long id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero.");
        }
    }


    private void validateString(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty.");
        }
    }


    // Transaction Management
    private <T> T executeTransaction(SqlOperation<T> operation)
            throws SQLException {

        boolean originalAutoCommit = connection.getAutoCommit();

        try {

            connection.setAutoCommit(false);

            T result = operation.execute();

            connection.commit();

            return result;

        } catch (SQLException | RuntimeException exception) {

            connection.rollback();

            throw exception;

        } finally {
            connection.setAutoCommit(originalAutoCommit);
        }
    }


    @FunctionalInterface
    private interface SqlOperation<T> {
        T execute() throws SQLException;
    }
}
