
package com.banksystem.service;

import com.banksystem.dao.AccountDAO;
import com.banksystem.dao.AccountTransactionDAO;
import com.banksystem.dao.CustomerDAO;
import com.banksystem.dao.SavingsAccountDAO;
import com.banksystem.model.AccountTransaction;
import com.banksystem.model.Customer;
import com.banksystem.model.SavingsAccount;
import com.banksystem.model.enums.TransactionType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class SavingsAccountService {

    private final Connection connection;
    private final SavingsAccountDAO savingsAccountDAO;
    private final AccountDAO accountDAO;
    private final CustomerDAO customerDAO;
    private final AccountTransactionDAO transactionDAO;

    public SavingsAccountService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.connection = connection;

        this.savingsAccountDAO =
                new SavingsAccountDAO(connection);

        this.accountDAO =
                new AccountDAO(connection);

        this.customerDAO =
                new CustomerDAO(connection);

        this.transactionDAO =
                new AccountTransactionDAO(connection);
    }


    // Open Savings Account
    public Long openSavingsAccount(SavingsAccount account)
            throws SQLException {

        validateSavingsAccount(account);

        Customer customer =
                customerDAO.getCustomerById(account.getCustomerId());

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer does not exist.");
        }

        if (account.getBalance().compareTo(
                account.getMinimumBalance()) < 0) {

            throw new IllegalArgumentException(
                    "Initial balance must meet the minimum balance.");
        }

        return savingsAccountDAO.addSavingsAccount(account);
    }


    // Get Savings Account By Number
    public SavingsAccount getSavingsAccountByNumber(
            Long accountNumber) throws SQLException {

        validateId(accountNumber, "Account number");

        return savingsAccountDAO.getSavingsAccountByNumber(
                accountNumber);
    }


    // Get All Savings Accounts
    public List<SavingsAccount> getAllSavingsAccounts()
            throws SQLException {

        return savingsAccountDAO.getAllSavingsAccounts();
    }


    // Get Savings Accounts By Customer ID
    public List<SavingsAccount> getSavingsAccountsByCustomerId(
            Long customerId) throws SQLException {

        validateId(customerId, "Customer ID");

        return savingsAccountDAO.getSavingsAccountsByCustomerId(
                customerId);
    }


    // Update Savings Account
    public boolean updateSavingsAccount(SavingsAccount account)
            throws SQLException {

        validateSavingsAccount(account);
        validateId(account.getAccountNumber(), "Account number");

        return executeTransaction(() -> {

            SavingsAccount existingAccount =
                    savingsAccountDAO.getSavingsAccountByNumber(
                            account.getAccountNumber());

            if (existingAccount == null) {
                return false;
            }

            if (account.getBalance().compareTo(
                    account.getMinimumBalance()) < 0) {

                throw new IllegalArgumentException(
                        "Balance cannot be lower than minimum balance.");
            }

            return savingsAccountDAO.updateSavingsAccount(account);
        });
    }


    // Calculate Interest
    public BigDecimal calculateInterest(Long accountNumber)
            throws SQLException {

        validateId(accountNumber, "Account number");

        SavingsAccount account =
                savingsAccountDAO.getSavingsAccountByNumber(
                        accountNumber);

        if (account == null) {
            throw new IllegalArgumentException(
                    "Savings account does not exist.");
        }

        if (!account.isActive()) {
            throw new IllegalArgumentException(
                    "Interest can only be calculated for active accounts.");
        }

        if (!account.hasMinimumBalance()) {
            return BigDecimal.ZERO;
        }

        return account.calculateInterest();
    }


    // Apply Interest
    public boolean applyInterest(Long accountNumber)
            throws SQLException {

        validateId(accountNumber, "Account number");

        return executeTransaction(() -> {

            SavingsAccount account =
                    savingsAccountDAO.getSavingsAccountByNumber(
                            accountNumber);

            if (account == null) {
                return false;
            }

            if (!account.isActive()) {
                throw new IllegalArgumentException(
                        "Interest can only be applied to active accounts.");
            }

            if (!account.hasMinimumBalance()) {
                throw new IllegalArgumentException(
                        "Account does not meet minimum balance.");
            }

            BigDecimal interest = account.calculateInterest();

            if (interest.compareTo(BigDecimal.ZERO) <= 0) {
                return false;
            }

            BigDecimal balanceBefore = account.getBalance();

            BigDecimal balanceAfter =
                    balanceBefore.add(interest);

            account.setBalance(balanceAfter);

            if (!accountDAO.updateAccount(account)) {
                throw new SQLException(
                        "Failed to update savings account balance.");
            }

            AccountTransaction transaction =
                    new AccountTransaction(
                            accountNumber,
                            null,
                            TransactionType.INTEREST,
                            interest,
                            balanceBefore,
                            balanceAfter,
                            "Savings account interest"
                    );

            transactionDAO.addTransaction(transaction);

            return true;
        });
    }


    // Validation
    private void validateSavingsAccount(SavingsAccount account) {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Savings account cannot be null.");
        }
    }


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
