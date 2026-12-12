
package com.banksystem.dao;

import com.banksystem.model.CurrentAccount;
import com.banksystem.model.enums.AccountStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CurrentAccountDAO {

    private final Connection connection;

    public CurrentAccountDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.connection = connection;
    }


    // Add Current Account
    public Long addCurrentAccount(CurrentAccount account)
            throws SQLException {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Current account cannot be null.");
        }

        boolean originalAutoCommit = connection.getAutoCommit();

        try {

            connection.setAutoCommit(false);

            String accountSql = """
                    INSERT INTO accounts
                    (customer_id, account_type, account_status, balance)
                    VALUES (?, ?, ?, ?)
                    """;

            Long accountNumber;

            try (PreparedStatement ps = connection.prepareStatement(
                    accountSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setLong(1, account.getCustomerId());
                ps.setString(2, account.getAccountType().name());
                ps.setString(3, account.getAccountStatus().name());
                ps.setBigDecimal(4, account.getBalance());

                if (ps.executeUpdate() == 0) {
                    throw new SQLException(
                            "Creating current account failed.");
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {

                    if (!keys.next()) {
                        throw new SQLException(
                                "No account number obtained.");
                    }

                    accountNumber = keys.getLong(1);
                }
            }

            String currentSql = """
                    INSERT INTO current_accounts
                    (account_number, transaction_fee)
                    VALUES (?, ?)
                    """;

            try (PreparedStatement ps =
                         connection.prepareStatement(currentSql)) {

                ps.setLong(1, accountNumber);
                ps.setBigDecimal(2, account.getTransactionFee());

                ps.executeUpdate();
            }

            connection.commit();

            return accountNumber;

        } catch (SQLException | RuntimeException e) {

            connection.rollback();
            throw e;

        } finally {
            connection.setAutoCommit(originalAutoCommit);
        }
    }


    // Get Current Account By Number
    public CurrentAccount getCurrentAccountByNumber(Long accountNumber)
            throws SQLException {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Account number must be positive.");
        }

        String sql = """
                SELECT a.*,
                       c.transaction_fee
                FROM accounts a
                INNER JOIN current_accounts c
                    ON a.account_number = c.account_number
                WHERE a.account_number = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet resultSet = ps.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToCurrentAccount(resultSet);
                }

                return null;
            }
        }
    }


    // Get All Current Accounts
    public List<CurrentAccount> getAllCurrentAccounts()
            throws SQLException {

        String sql = """
                SELECT a.*,
                       c.transaction_fee
                FROM accounts a
                INNER JOIN current_accounts c
                    ON a.account_number = c.account_number
                ORDER BY a.account_number
                """;

        List<CurrentAccount> accounts = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                accounts.add(mapResultSetToCurrentAccount(resultSet));
            }
        }

        return accounts;
    }


    // Get Current Accounts By Customer ID
    public List<CurrentAccount> getCurrentAccountsByCustomerId(
            Long customerId) throws SQLException {

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be positive.");
        }

        String sql = """
                SELECT a.*,
                       c.transaction_fee
                FROM accounts a
                INNER JOIN current_accounts c
                    ON a.account_number = c.account_number
                WHERE a.customer_id = ?
                ORDER BY a.account_number
                """;

        List<CurrentAccount> accounts = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, customerId);

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    accounts.add(
                            mapResultSetToCurrentAccount(resultSet));
                }
            }
        }

        return accounts;
    }


    // Update Current Account
    public boolean updateCurrentAccount(CurrentAccount account)
            throws SQLException {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Current account cannot be null.");
        }

        if (account.getAccountNumber() == null
                || account.getAccountNumber() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid account number.");
        }

        String sql = """
                UPDATE current_accounts
                SET transaction_fee = ?
                WHERE account_number = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setBigDecimal(1, account.getTransactionFee());
            ps.setLong(2, account.getAccountNumber());

            return ps.executeUpdate() > 0;
        }
    }


    // Delete Current Account
    public boolean deleteCurrentAccount(Long accountNumber)
            throws SQLException {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Account number must be positive.");
        }

        boolean originalAutoCommit = connection.getAutoCommit();

        try {

            connection.setAutoCommit(false);

            String currentSql = """
                    DELETE FROM current_accounts
                    WHERE account_number = ?
                    """;

            int deletedRows;

            try (PreparedStatement ps =
                         connection.prepareStatement(currentSql)) {

                ps.setLong(1, accountNumber);
                deletedRows = ps.executeUpdate();
            }

            if (deletedRows == 0) {
                connection.rollback();
                return false;
            }

            String accountSql = """
                    DELETE FROM accounts
                    WHERE account_number = ?
                    """;

            try (PreparedStatement ps =
                         connection.prepareStatement(accountSql)) {

                ps.setLong(1, accountNumber);
                ps.executeUpdate();
            }

            connection.commit();

            return true;

        } catch (SQLException | RuntimeException e) {

            connection.rollback();
            throw e;

        } finally {
            connection.setAutoCommit(originalAutoCommit);
        }
    }


    // ResultSet Mapping
    private CurrentAccount mapResultSetToCurrentAccount(
            ResultSet resultSet) throws SQLException {

        return new CurrentAccount(
                resultSet.getLong("account_number"),
                resultSet.getLong("customer_id"),
                AccountStatus.valueOf(
                        resultSet.getString("account_status")),
                resultSet.getBigDecimal("balance"),
                resultSet.getTimestamp("created_at")
                        .toLocalDateTime(),
                resultSet.getBigDecimal("transaction_fee")
        );
    }
}
