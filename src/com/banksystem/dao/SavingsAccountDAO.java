
package com.banksystem.dao;

import com.banksystem.model.SavingsAccount;
import com.banksystem.model.enums.AccountStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SavingsAccountDAO {

    private final Connection connection;

    public SavingsAccountDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.connection = connection;
    }


    // Add Savings Account
    public Long addSavingsAccount(SavingsAccount account)
            throws SQLException {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Savings account cannot be null.");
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
                            "Creating savings account failed.");
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {

                    if (!keys.next()) {
                        throw new SQLException(
                                "No account number obtained.");
                    }

                    accountNumber = keys.getLong(1);
                }
            }

            String savingsSql = """
                    INSERT INTO savings_accounts
                    (account_number, interest_rate, minimum_balance)
                    VALUES (?, ?, ?)
                    """;

            try (PreparedStatement ps =
                         connection.prepareStatement(savingsSql)) {

                ps.setLong(1, accountNumber);
                ps.setBigDecimal(2, account.getInterestRate());
                ps.setBigDecimal(3, account.getMinimumBalance());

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


    // Get Savings Account By Number
    public SavingsAccount getSavingsAccountByNumber(Long accountNumber)
            throws SQLException {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Account number must be positive.");
        }

        String sql = """
                SELECT a.*,
                       s.interest_rate,
                       s.minimum_balance
                FROM accounts a
                INNER JOIN savings_accounts s
                    ON a.account_number = s.account_number
                WHERE a.account_number = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet resultSet = ps.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToSavingsAccount(resultSet);
                }

                return null;
            }
        }
    }


    // Get All Savings Accounts
    public List<SavingsAccount> getAllSavingsAccounts()
            throws SQLException {

        String sql = """
                SELECT a.*,
                       s.interest_rate,
                       s.minimum_balance
                FROM accounts a
                INNER JOIN savings_accounts s
                    ON a.account_number = s.account_number
                ORDER BY a.account_number
                """;

        List<SavingsAccount> accounts = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                accounts.add(mapResultSetToSavingsAccount(resultSet));
            }
        }

        return accounts;
    }


    // Get Savings Accounts By Customer ID
    public List<SavingsAccount> getSavingsAccountsByCustomerId(
            Long customerId) throws SQLException {

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be positive.");
        }

        String sql = """
                SELECT a.*,
                       s.interest_rate,
                       s.minimum_balance
                FROM accounts a
                INNER JOIN savings_accounts s
                    ON a.account_number = s.account_number
                WHERE a.customer_id = ?
                ORDER BY a.account_number
                """;

        List<SavingsAccount> accounts = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, customerId);

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    accounts.add(
                            mapResultSetToSavingsAccount(resultSet));
                }
            }
        }

        return accounts;
    }


    // Update Savings Account
    public boolean updateSavingsAccount(SavingsAccount account)
            throws SQLException {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Savings account cannot be null.");
        }

        if (account.getAccountNumber() == null
                || account.getAccountNumber() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid account number.");
        }

        String sql = """
                UPDATE savings_accounts
                SET interest_rate = ?,
                    minimum_balance = ?
                WHERE account_number = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setBigDecimal(1, account.getInterestRate());
            ps.setBigDecimal(2, account.getMinimumBalance());
            ps.setLong(3, account.getAccountNumber());

            return ps.executeUpdate() > 0;
        }
    }


    // Delete Savings Account
    public boolean deleteSavingsAccount(Long accountNumber)
            throws SQLException {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Account number must be positive.");
        }

        boolean originalAutoCommit = connection.getAutoCommit();

        try {

            connection.setAutoCommit(false);

            String savingsSql = """
                    DELETE FROM savings_accounts
                    WHERE account_number = ?
                    """;

            int deletedRows;

            try (PreparedStatement ps =
                         connection.prepareStatement(savingsSql)) {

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
    private SavingsAccount mapResultSetToSavingsAccount(
            ResultSet resultSet) throws SQLException {

        return new SavingsAccount(
                resultSet.getLong("account_number"),
                resultSet.getLong("customer_id"),
                AccountStatus.valueOf(
                        resultSet.getString("account_status")),
                resultSet.getBigDecimal("balance"),
                resultSet.getTimestamp("created_at")
                        .toLocalDateTime(),
                resultSet.getBigDecimal("interest_rate"),
                resultSet.getBigDecimal("minimum_balance")
        );
    }
}
