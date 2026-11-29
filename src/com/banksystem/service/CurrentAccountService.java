
package com.banksystem.service;

import com.banksystem.dao.AccountDAO;
import com.banksystem.dao.AccountTransactionDAO;
import com.banksystem.dao.CurrentAccountDAO;
import com.banksystem.dao.CustomerDAO;
import com.banksystem.model.AccountTransaction;
import com.banksystem.model.CurrentAccount;
import com.banksystem.model.Customer;
import com.banksystem.model.enums.TransactionType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class CurrentAccountService {

    private final Connection connection;
    private final CurrentAccountDAO currentAccountDAO;
    private final AccountDAO accountDAO;
    private final CustomerDAO customerDAO;
    private final AccountTransactionDAO transactionDAO;

    public CurrentAccountService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.connection = connection;

        this.currentAccountDAO =
                new CurrentAccountDAO(connection);

        this.accountDAO =
                new AccountDAO(connection);

        this.customerDAO =
                new CustomerDAO(connection);

        this.transactionDAO =
                new AccountTransactionDAO(connection);
    }


    // Open Current Account
    public Long openCurrentAccount(CurrentAccount account)
            throws SQLException {

        validateCurrentAccount(account);

        Customer customer =
                customerDAO.getCustomerById(account.getCustomerId());

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer does not exist.");
        }

        return currentAccountDAO.addCurrentAccount(account);
    }


    // Get Current Account By Number
    public CurrentAccount getCurrentAccountByNumber(
            Long accountNumber) throws SQLException {

        validateId(accountNumber, "Account number");

        return currentAccountDAO.getCurrentAccountByNumber(
                accountNumber);
    }


    // Get All Current Accounts
    public List<CurrentAccount> getAllCurrentAccounts()
            throws SQLException {

        return currentAccountDAO.getAllCurrentAccounts();
    }


    // Get Current Accounts By Customer ID
    public List<CurrentAccount> getCurrentAccountsByCustomerId(
            Long customerId) throws SQLException {

        validateId(customerId, "Customer ID");

        return currentAccountDAO.getCurrentAccountsByCustomerId(
                customerId);
    }


    // Update Current Account
    public boolean updateCurrentAccount(CurrentAccount account)
            throws SQLException {

        validateCurrentAccount(account);
        validateId(account.getAccountNumber(), "Account number");

        return executeTransaction(() -> {

            CurrentAccount existingAccount =
                    currentAccountDAO.getCurrentAccountByNumber(
                            account.getAccountNumber());

            if (existingAccount == null) {
                return false;
            }

            return currentAccountDAO.updateCurrentAccount(account);
        });
    }


    // Charge Transaction Fee
    public boolean chargeTransactionFee(Long accountNumber)
            throws SQLException {

        validateId(accountNumber, "Account number");

        return executeTransaction(() -> {

            CurrentAccount account =
                    currentAccountDAO.getCurrentAccountByNumber(
                            accountNumber);

            if (account == null) {
                return false;
            }

            if (!account.isActive()) {
                throw new IllegalArgumentException(
                        "Cannot charge fees on an inactive account.");
            }

            BigDecimal fee = account.getTransactionFee();

            if (fee.compareTo(BigDecimal.ZERO) == 0) {
                return false;
            }

            BigDecimal balanceBefore = account.getBalance();

            if (balanceBefore.compareTo(fee) < 0) {
                throw new IllegalArgumentException(
                        "Insufficient balance to charge transaction fee.");
            }

            BigDecimal balanceAfter =
                    balanceBefore.subtract(fee);

            account.setBalance(balanceAfter);

            if (!accountDAO.updateAccount(account)) {
                throw new SQLException(
                        "Failed to update current account balance.");
            }

            AccountTransaction transaction =
                    new AccountTransaction(
                            accountNumber,
                            null,
                            TransactionType.FEE,
                            fee,
                            balanceBefore,
                            balanceAfter,
                            "Current account transaction fee"
                    );

            transactionDAO.addTransaction(transaction);

            return true;
        });
    }


    // Validation
    private void validateCurrentAccount(CurrentAccount account) {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Current account cannot be null.");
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
