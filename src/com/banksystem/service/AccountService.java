
package com.banksystem.service;

import com.banksystem.dao.AccountDAO;
import com.banksystem.model.Account;
import com.banksystem.model.enums.AccountStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AccountService {

    private final Connection connection;
    private final AccountDAO accountDAO;

    public AccountService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.connection = connection;
        this.accountDAO = new AccountDAO(connection);
    }


    // Get Account By Number
    public Account getAccountByNumber(Long accountNumber)
            throws SQLException {

        validateId(accountNumber, "Account number");

        return accountDAO.getAccountByNumber(accountNumber);
    }


    // Get Accounts By Customer ID
    public List<Account> getAccountsByCustomerId(Long customerId)
            throws SQLException {

        validateId(customerId, "Customer ID");

        return accountDAO.getAccountsByCustomerId(customerId);
    }


    // Get Accounts By Status
    public List<Account> getAccountsByStatus(AccountStatus status)
            throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Account status cannot be null.");
        }

        return accountDAO.getAccountsByStatus(status);
    }


    // Get All Accounts
    public List<Account> getAllAccounts()
            throws SQLException {

        return accountDAO.getAllAccounts();
    }


    // Activate Account
    public boolean activateAccount(Long accountNumber)
            throws SQLException {

        validateId(accountNumber, "Account number");

        return executeTransaction(() -> {

            Account account =
                    accountDAO.getAccountByNumber(accountNumber);

            if (account == null) {
                return false;
            }

            if (account.isClosed()) {
                throw new IllegalArgumentException(
                        "Closed accounts cannot be activated.");
            }

            account.activate();

            return accountDAO.updateAccount(account);
        });
    }


    // Freeze Account
    public boolean freezeAccount(Long accountNumber)
            throws SQLException {

        validateId(accountNumber, "Account number");

        return executeTransaction(() -> {

            Account account =
                    accountDAO.getAccountByNumber(accountNumber);

            if (account == null) {
                return false;
            }

            if (account.isClosed()) {
                throw new IllegalArgumentException(
                        "Closed accounts cannot be frozen.");
            }

            account.freeze();

            return accountDAO.updateAccount(account);
        });
    }


    // Close Account
    public boolean closeAccount(Long accountNumber)
            throws SQLException {

        validateId(accountNumber, "Account number");

        return executeTransaction(() -> {

            Account account =
                    accountDAO.getAccountByNumber(accountNumber);

            if (account == null) {
                return false;
            }

            if (account.isClosed()) {
                return false;
            }

            if (account.getBalance().compareTo(
                    java.math.BigDecimal.ZERO) > 0) {

                throw new IllegalArgumentException(
                        "Account balance must be zero before closing.");
            }

            account.close();

            return accountDAO.updateAccount(account);
        });
    }


    // Validation
    private void validateId(Long id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero.");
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
