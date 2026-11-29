
package com.banksystem.service;

import com.banksystem.dao.AccountTransactionDAO;
import com.banksystem.model.AccountTransaction;
import com.banksystem.model.enums.TransactionType;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AccountTransactionService {

    private final AccountTransactionDAO transactionDAO;

    public AccountTransactionService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.transactionDAO =
                new AccountTransactionDAO(connection);
    }


    // Get Transaction By ID
    public AccountTransaction getTransactionById(Long transactionId)
            throws SQLException {

        validateId(transactionId, "Transaction ID");

        return transactionDAO.getTransactionById(transactionId);
    }


    // Get Transactions By Account Number
    public List<AccountTransaction> getTransactionsByAccountNumber(
            Long accountNumber) throws SQLException {

        validateId(accountNumber, "Account number");

        return transactionDAO.getTransactionsByAccountNumber(
                accountNumber);
    }


    // Get Transactions By Type
    public List<AccountTransaction> getTransactionsByType(
            TransactionType transactionType) throws SQLException {

        if (transactionType == null) {
            throw new IllegalArgumentException(
                    "Transaction type cannot be null.");
        }

        return transactionDAO.getTransactionsByType(
                transactionType);
    }


    // Get Transactions By Transfer ID
    public List<AccountTransaction> getTransactionsByTransferId(
            Long transferId) throws SQLException {

        validateId(transferId, "Transfer ID");

        return transactionDAO.getTransactionsByTransferId(
                transferId);
    }


    // Get All Transactions
    public List<AccountTransaction> getAllTransactions()
            throws SQLException {

        return transactionDAO.getAllTransactions();
    }


    // Validation
    private void validateId(Long id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero.");
        }
    }
}
