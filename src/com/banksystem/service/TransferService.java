
package com.banksystem.service;

import com.banksystem.dao.AccountDAO;
import com.banksystem.dao.AccountTransactionDAO;
import com.banksystem.dao.TransferDAO;
import com.banksystem.model.Account;
import com.banksystem.model.AccountTransaction;
import com.banksystem.model.Transfer;
import com.banksystem.model.enums.TransactionType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class TransferService {

    private final Connection connection;
    private final TransferDAO transferDAO;
    private final AccountDAO accountDAO;
    private final AccountTransactionDAO transactionDAO;

    public TransferService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.connection = connection;

        this.transferDAO =
                new TransferDAO(connection);

        this.accountDAO =
                new AccountDAO(connection);

        this.transactionDAO =
                new AccountTransactionDAO(connection);
    }


    // Transfer Funds
    public Long transferFunds(Long fromAccount,
                              Long toAccount,
                              BigDecimal amount)
            throws SQLException {

        validateId(fromAccount, "Sender account");
        validateId(toAccount, "Receiver account");
        validateAmount(amount);

        if (fromAccount.equals(toAccount)) {
            throw new IllegalArgumentException(
                    "Sender and receiver accounts must be different.");
        }

        return executeTransaction(() -> {

            Account sender =
                    accountDAO.getAccountByNumber(fromAccount);

            Account receiver =
                    accountDAO.getAccountByNumber(toAccount);

            if (sender == null) {
                throw new IllegalArgumentException(
                        "Sender account does not exist.");
            }

            if (receiver == null) {
                throw new IllegalArgumentException(
                        "Receiver account does not exist.");
            }

            if (!sender.isActive()) {
                throw new IllegalArgumentException(
                        "Sender account is not active.");
            }

            if (!receiver.isActive()) {
                throw new IllegalArgumentException(
                        "Receiver account is not active.");
            }

            BigDecimal senderBalanceBefore =
                    sender.getBalance();

            BigDecimal receiverBalanceBefore =
                    receiver.getBalance();

            if (senderBalanceBefore.compareTo(amount) < 0) {
                throw new IllegalArgumentException(
                        "Insufficient balance.");
            }

            BigDecimal senderBalanceAfter =
                    senderBalanceBefore.subtract(amount);

            BigDecimal receiverBalanceAfter =
                    receiverBalanceBefore.add(amount);

            sender.setBalance(senderBalanceAfter);
            receiver.setBalance(receiverBalanceAfter);

            Transfer transfer =
                    new Transfer(
                            fromAccount,
                            toAccount,
                            amount
                    );

            Long transferId =
                    transferDAO.addTransfer(transfer);

            if (!accountDAO.updateAccount(sender)) {
                throw new SQLException(
                        "Failed to update sender account.");
            }

            if (!accountDAO.updateAccount(receiver)) {
                throw new SQLException(
                        "Failed to update receiver account.");
            }

            AccountTransaction outgoingTransaction =
                    new AccountTransaction(
                            fromAccount,
                            transferId,
                            TransactionType.TRANSFER_OUT,
                            amount,
                            senderBalanceBefore,
                            senderBalanceAfter,
                            "Transfer to account " + toAccount
                    );

            AccountTransaction incomingTransaction =
                    new AccountTransaction(
                            toAccount,
                            transferId,
                            TransactionType.TRANSFER_IN,
                            amount,
                            receiverBalanceBefore,
                            receiverBalanceAfter,
                            "Transfer from account " + fromAccount
                    );

            transactionDAO.addTransaction(outgoingTransaction);
            transactionDAO.addTransaction(incomingTransaction);

            return transferId;
        });
    }


    // Get Transfer By ID
    public Transfer getTransferById(Long transferId)
            throws SQLException {

        validateId(transferId, "Transfer ID");

        return transferDAO.getTransferById(transferId);
    }


    // Get Transfers By Sender Account
    public List<Transfer> getTransfersByFromAccount(
            Long accountNumber) throws SQLException {

        validateId(accountNumber, "Account number");

        return transferDAO.getTransfersByFromAccount(
                accountNumber);
    }


    // Get Transfers By Receiver Account
    public List<Transfer> getTransfersByToAccount(
            Long accountNumber) throws SQLException {

        validateId(accountNumber, "Account number");

        return transferDAO.getTransfersByToAccount(
                accountNumber);
    }


    // Get Transfers By Account
    public List<Transfer> getTransfersByAccount(
            Long accountNumber) throws SQLException {

        validateId(accountNumber, "Account number");

        return transferDAO.getTransfersByAccount(
                accountNumber);
    }


    // Get All Transfers
    public List<Transfer> getAllTransfers()
            throws SQLException {

        return transferDAO.getAllTransfers();
    }


    // Validation
    private void validateId(Long id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero.");
        }
    }


    private void validateAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Transfer amount must be greater than zero.");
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
