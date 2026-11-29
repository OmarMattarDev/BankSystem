
package com.banksystem.dao;

import com.banksystem.model.AccountTransaction;
import com.banksystem.model.enums.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AccountTransactionDAO {

    private final Connection connection;

    public AccountTransactionDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.connection = connection;
    }


    // Add Transaction
    public Long addTransaction(AccountTransaction transaction)
            throws SQLException {

        if (transaction == null) {
            throw new IllegalArgumentException(
                    "Transaction cannot be null.");
        }

        String sql = """
                INSERT INTO account_transactions
                (account_number, transfer_id, transaction_type,
                 amount, balance_before, balance_after, description)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, transaction.getAccountNumber());

            if (transaction.getTransferId() == null) {
                ps.setNull(2, Types.BIGINT);
            } else {
                ps.setLong(2, transaction.getTransferId());
            }

            ps.setString(3, transaction.getTransactionType().name());
            ps.setBigDecimal(4, transaction.getAmount());
            ps.setBigDecimal(5, transaction.getBalanceBefore());
            ps.setBigDecimal(6, transaction.getBalanceAfter());
            ps.setString(7, transaction.getDescription());

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException(
                        "Creating transaction failed.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                }

                throw new SQLException(
                        "Creating transaction failed, no ID obtained.");
            }
        }
    }


    // Get Transaction By ID
    public AccountTransaction getTransactionById(Long transactionId)
            throws SQLException {

        if (transactionId == null || transactionId <= 0) {
            throw new IllegalArgumentException(
                    "Transaction ID must be positive.");
        }

        String sql = """
                SELECT *
                FROM account_transactions
                WHERE transaction_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, transactionId);

            try (ResultSet resultSet = ps.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToTransaction(resultSet);
                }

                return null;
            }
        }
    }


    // Get Transactions By Account Number
    public List<AccountTransaction> getTransactionsByAccountNumber(
            Long accountNumber) throws SQLException {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Account number must be positive.");
        }

        String sql = """
                SELECT *
                FROM account_transactions
                WHERE account_number = ?
                ORDER BY transaction_date DESC, transaction_id DESC
                """;

        List<AccountTransaction> transactions = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    transactions.add(
                            mapResultSetToTransaction(resultSet));
                }
            }
        }

        return transactions;
    }


    // Get Transactions By Type
    public List<AccountTransaction> getTransactionsByType(
            TransactionType transactionType) throws SQLException {

        if (transactionType == null) {
            throw new IllegalArgumentException(
                    "Transaction type cannot be null.");
        }

        String sql = """
                SELECT *
                FROM account_transactions
                WHERE transaction_type = ?
                ORDER BY transaction_date DESC
                """;

        List<AccountTransaction> transactions = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, transactionType.name());

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    transactions.add(
                            mapResultSetToTransaction(resultSet));
                }
            }
        }

        return transactions;
    }


    // Get Transactions By Transfer ID
    public List<AccountTransaction> getTransactionsByTransferId(
            Long transferId) throws SQLException {

        if (transferId == null || transferId <= 0) {
            throw new IllegalArgumentException(
                    "Transfer ID must be positive.");
        }

        String sql = """
                SELECT *
                FROM account_transactions
                WHERE transfer_id = ?
                ORDER BY transaction_id
                """;

        List<AccountTransaction> transactions = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, transferId);

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    transactions.add(
                            mapResultSetToTransaction(resultSet));
                }
            }
        }

        return transactions;
    }


    // Get All Transactions
    public List<AccountTransaction> getAllTransactions()
            throws SQLException {

        String sql = """
                SELECT *
                FROM account_transactions
                ORDER BY transaction_date DESC, transaction_id DESC
                """;

        List<AccountTransaction> transactions = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                transactions.add(
                        mapResultSetToTransaction(resultSet));
            }
        }

        return transactions;
    }


    // ResultSet Mapping
    private AccountTransaction mapResultSetToTransaction(
            ResultSet resultSet) throws SQLException {

        Long transactionId = resultSet.getLong("transaction_id");
        Long accountNumber = resultSet.getLong("account_number");

        long transferValue = resultSet.getLong("transfer_id");

        Long transferId = resultSet.wasNull()
                ? null : transferValue;

        TransactionType transactionType =
                TransactionType.valueOf(
                        resultSet.getString("transaction_type"));

        java.math.BigDecimal amount =
                resultSet.getBigDecimal("amount");

        java.math.BigDecimal balanceBefore =
                resultSet.getBigDecimal("balance_before");

        java.math.BigDecimal balanceAfter =
                resultSet.getBigDecimal("balance_after");

        String description = resultSet.getString("description");

        Timestamp timestamp =
                resultSet.getTimestamp("transaction_date");

        return new AccountTransaction(
                transactionId,
                accountNumber,
                transferId,
                transactionType,
                amount,
                balanceBefore,
                balanceAfter,
                description,
                timestamp.toLocalDateTime()
        );
    }
}
