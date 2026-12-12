
package com.banksystem.dao;

import com.banksystem.model.Account;
import com.banksystem.model.CurrentAccount;
import com.banksystem.model.SavingsAccount;
import com.banksystem.model.enums.AccountStatus;
import com.banksystem.model.enums.AccountType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    private final Connection connection;

    public AccountDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.connection = connection;
    }


    // Add Account
    public Long addAccount(Account account) throws SQLException {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Account cannot be null.");
        }

        String sql = """
                INSERT INTO accounts
                (customer_id, account_type, account_status, balance)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, account.getCustomerId());
            ps.setString(2, account.getAccountType().name());
            ps.setString(3, account.getAccountStatus().name());
            ps.setBigDecimal(4, account.getBalance());

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating account failed.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                }

                throw new SQLException(
                        "Creating account failed, no ID obtained.");
            }
        }
    }


    // Get Account By Number
    public Account getAccountByNumber(Long accountNumber)
            throws SQLException {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Account number must be positive.");
        }

        String sql = """
                SELECT a.*,
                       s.interest_rate,
                       s.minimum_balance,
                       c.transaction_fee
                FROM accounts a
                LEFT JOIN savings_accounts s
                    ON a.account_number = s.account_number
                LEFT JOIN current_accounts c
                    ON a.account_number = c.account_number
                WHERE a.account_number = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet resultSet = ps.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToAccount(resultSet);
                }

                return null;
            }
        }
    }


    // Get Accounts By Customer ID
    public List<Account> getAccountsByCustomerId(Long customerId)
            throws SQLException {

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be positive.");
        }

        String sql = """
                SELECT a.*,
                       s.interest_rate,
                       s.minimum_balance,
                       c.transaction_fee
                FROM accounts a
                LEFT JOIN savings_accounts s
                    ON a.account_number = s.account_number
                LEFT JOIN current_accounts c
                    ON a.account_number = c.account_number
                WHERE a.customer_id = ?
                ORDER BY a.account_number
                """;

        List<Account> accounts = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, customerId);

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    accounts.add(mapResultSetToAccount(resultSet));
                }
            }
        }

        return accounts;
    }


    // Get Accounts By Status
    public List<Account> getAccountsByStatus(AccountStatus status)
            throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Account status cannot be null.");
        }

        String sql = """
                SELECT a.*,
                       s.interest_rate,
                       s.minimum_balance,
                       c.transaction_fee
                FROM accounts a
                LEFT JOIN savings_accounts s
                    ON a.account_number = s.account_number
                LEFT JOIN current_accounts c
                    ON a.account_number = c.account_number
                WHERE a.account_status = ?
                ORDER BY a.account_number
                """;

        List<Account> accounts = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status.name());

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    accounts.add(mapResultSetToAccount(resultSet));
                }
            }
        }

        return accounts;
    }


    // Get All Accounts
    public List<Account> getAllAccounts() throws SQLException {

        String sql = """
                SELECT a.*,
                       s.interest_rate,
                       s.minimum_balance,
                       c.transaction_fee
                FROM accounts a
                LEFT JOIN savings_accounts s
                    ON a.account_number = s.account_number
                LEFT JOIN current_accounts c
                    ON a.account_number = c.account_number
                ORDER BY a.account_number
                """;

        List<Account> accounts = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                accounts.add(mapResultSetToAccount(resultSet));
            }
        }

        return accounts;
    }


    // Update Account
    public boolean updateAccount(Account account) throws SQLException {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Account cannot be null.");
        }

        if (account.getAccountNumber() == null
                || account.getAccountNumber() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid account number.");
        }

        String sql = """
                UPDATE accounts
                SET account_status = ?,
                    balance = ?
                WHERE account_number = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, account.getAccountStatus().name());
            ps.setBigDecimal(2, account.getBalance());
            ps.setLong(3, account.getAccountNumber());

            return ps.executeUpdate() > 0;
        }
    }


    // Delete Account
    public boolean deleteAccount(Long accountNumber)
            throws SQLException {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Account number must be positive.");
        }

        String deleteSavingsSql = "DELETE FROM savings_accounts WHERE account_number = ?";
        String deleteCurrentSql = "DELETE FROM current_accounts WHERE account_number = ?";
        String deleteAccountSql = "DELETE FROM accounts WHERE account_number = ?";

        try (PreparedStatement psSavings = connection.prepareStatement(deleteSavingsSql);
             PreparedStatement psCurrent = connection.prepareStatement(deleteCurrentSql);
             PreparedStatement psAccount = connection.prepareStatement(deleteAccountSql)) {

            psSavings.setLong(1, accountNumber);
            psSavings.executeUpdate();

            psCurrent.setLong(1, accountNumber);
            psCurrent.executeUpdate();

            psAccount.setLong(1, accountNumber);
            return psAccount.executeUpdate() > 0;
        }
    }


    // ResultSet Mapping
    private Account mapResultSetToAccount(ResultSet resultSet)
            throws SQLException {

        Long accountNumber = resultSet.getLong("account_number");
        Long customerId = resultSet.getLong("customer_id");

        AccountType accountType = AccountType.valueOf(
                resultSet.getString("account_type"));

        AccountStatus accountStatus = AccountStatus.valueOf(
                resultSet.getString("account_status"));

        java.math.BigDecimal balance =
                resultSet.getBigDecimal("balance");

        Timestamp timestamp = resultSet.getTimestamp("created_at");

        if (accountType == AccountType.SAVINGS) {

            return new SavingsAccount(
                    accountNumber,
                    customerId,
                    accountStatus,
                    balance,
                    timestamp.toLocalDateTime(),
                    resultSet.getBigDecimal("interest_rate"),
                    resultSet.getBigDecimal("minimum_balance")
            );
        }

        return new CurrentAccount(
                accountNumber,
                customerId,
                accountStatus,
                balance,
                timestamp.toLocalDateTime(),
                resultSet.getBigDecimal("transaction_fee")
        );
    }
}
