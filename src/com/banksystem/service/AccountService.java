
package com.banksystem.service;

import com.banksystem.dao.AccountDAO;
import com.banksystem.model.Account;
import com.banksystem.model.enums.AccountStatus;
import com.banksystem.dao.AccountTransactionDAO;
import com.banksystem.model.AccountTransaction;
import com.banksystem.model.CurrentAccount;
import com.banksystem.model.SavingsAccount;
import com.banksystem.model.enums.TransactionType;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.math.BigDecimal;

public class AccountService extends BaseService {

    private final AccountDAO accountDAO;
    private final AccountTransactionDAO transactionDAO;

    public AccountService(Connection connection) {

        super(connection);
        this.accountDAO = new AccountDAO(connection);
        this.transactionDAO = new AccountTransactionDAO(connection);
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

    // Deposit
    public boolean deposit(Long accountNumber, BigDecimal amount)
            throws SQLException {

        validateId(accountNumber, "Account number");
        validateAmount(amount);

        return executeTransaction(() -> {

            Account account =
                    accountDAO.getAccountByNumber(accountNumber);

            if (account == null) {
                throw new IllegalArgumentException(
                        "Account does not exist.");
            }

            if (!account.isActive()) {
                throw new IllegalArgumentException(
                        "Cannot deposit into an inactive account.");
            }

            BigDecimal balanceBefore = account.getBalance();
            BigDecimal balanceAfter = balanceBefore.add(amount);

            account.setBalance(balanceAfter);

            if (!accountDAO.updateAccount(account)) {
                throw new SQLException(
                        "Failed to update account balance.");
            }

            AccountTransaction transaction =
                    new AccountTransaction(
                            accountNumber,
                            null,
                            TransactionType.DEPOSIT,
                            amount,
                            balanceBefore,
                            balanceAfter,
                            "Cash deposit"
                    );

            transactionDAO.addTransaction(transaction);

            return true;
        });
    }


    // Withdraw
    public boolean withdraw(Long accountNumber, BigDecimal amount)
            throws SQLException {

        validateId(accountNumber, "Account number");
        validateAmount(amount);

        return executeTransaction(() -> {

            Account account =
                    accountDAO.getAccountByNumber(accountNumber);

            if (account == null) {
                throw new IllegalArgumentException(
                        "Account does not exist.");
            }

            if (!account.isActive()) {
                throw new IllegalArgumentException(
                        "Cannot withdraw from an inactive account.");
            }

            BigDecimal balanceBefore = account.getBalance();

            if (account instanceof SavingsAccount savingsAccount) {

                BigDecimal balanceAfter =
                        balanceBefore.subtract(amount);

                if (balanceAfter.compareTo(
                        savingsAccount.getMinimumBalance()) < 0) {

                    throw new IllegalArgumentException(
                            "Withdrawal would bring balance below minimum balance.");
                }

                account.setBalance(balanceAfter);

                if (!accountDAO.updateAccount(account)) {
                    throw new SQLException(
                            "Failed to update savings account balance.");
                }

                AccountTransaction withdrawalTx =
                        new AccountTransaction(
                                accountNumber,
                                null,
                                TransactionType.WITHDRAWAL,
                                amount,
                                balanceBefore,
                                balanceAfter,
                                "Cash withdrawal"
                        );

                transactionDAO.addTransaction(withdrawalTx);

                return true;
            }

            if (account instanceof CurrentAccount currentAccount) {

                BigDecimal fee = currentAccount.getTransactionFee();
                BigDecimal totalDeduction = amount.add(fee);

                if (balanceBefore.compareTo(totalDeduction) < 0) {
                    throw new IllegalArgumentException(
                            "Insufficient balance for withdrawal and transaction fee.");
                }

                BigDecimal balanceAfterWithdrawal =
                        balanceBefore.subtract(amount);

                BigDecimal finalBalance =
                        balanceAfterWithdrawal.subtract(fee);

                account.setBalance(finalBalance);

                if (!accountDAO.updateAccount(account)) {
                    throw new SQLException(
                            "Failed to update current account balance.");
                }

                AccountTransaction withdrawalTx =
                        new AccountTransaction(
                                accountNumber,
                                null,
                                TransactionType.WITHDRAWAL,
                                amount,
                                balanceBefore,
                                balanceAfterWithdrawal,
                                "Cash withdrawal"
                        );

                transactionDAO.addTransaction(withdrawalTx);

                if (fee.compareTo(BigDecimal.ZERO) > 0) {

                    AccountTransaction feeTx =
                            new AccountTransaction(
                                    accountNumber,
                                    null,
                                    TransactionType.FEE,
                                    fee,
                                    balanceAfterWithdrawal,
                                    finalBalance,
                                    "Withdrawal transaction fee"
                            );

                    transactionDAO.addTransaction(feeTx);
                }

                return true;
            }

            throw new IllegalStateException(
                    "Unsupported account type.");
        });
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
                    BigDecimal.ZERO) > 0) {

                throw new IllegalArgumentException(
                        "Account balance must be zero before closing.");
            }

            account.close();

            return accountDAO.updateAccount(account);
        });
    }


    // Validation
    private void validateAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero.");
        }
    }
}
