
package com.banksystem.dao;

import com.banksystem.model.Transfer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TransferDAO {

    private final Connection connection;

    public TransferDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.connection = connection;
    }


    // Add Transfer
    public Long addTransfer(Transfer transfer) throws SQLException {

        if (transfer == null) {
            throw new IllegalArgumentException(
                    "Transfer cannot be null.");
        }

        String sql = """
                INSERT INTO transfers
                (from_account, to_account, amount)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, transfer.getFromAccount());
            ps.setLong(2, transfer.getToAccount());
            ps.setBigDecimal(3, transfer.getAmount());

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException(
                        "Creating transfer failed.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                }

                throw new SQLException(
                        "Creating transfer failed, no ID obtained.");
            }
        }
    }


    // Get Transfer By ID
    public Transfer getTransferById(Long transferId)
            throws SQLException {

        if (transferId == null || transferId <= 0) {
            throw new IllegalArgumentException(
                    "Transfer ID must be positive.");
        }

        String sql = """
                SELECT *
                FROM transfers
                WHERE transfer_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, transferId);

            try (ResultSet resultSet = ps.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToTransfer(resultSet);
                }

                return null;
            }
        }
    }


    // Get Transfers By Sender Account
    public List<Transfer> getTransfersByFromAccount(Long accountNumber)
            throws SQLException {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Account number must be positive.");
        }

        String sql = """
                SELECT *
                FROM transfers
                WHERE from_account = ?
                ORDER BY transfer_date DESC
                """;

        List<Transfer> transfers = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    transfers.add(mapResultSetToTransfer(resultSet));
                }
            }
        }

        return transfers;
    }


    // Get Transfers By Receiver Account
    public List<Transfer> getTransfersByToAccount(Long accountNumber)
            throws SQLException {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Account number must be positive.");
        }

        String sql = """
                SELECT *
                FROM transfers
                WHERE to_account = ?
                ORDER BY transfer_date DESC
                """;

        List<Transfer> transfers = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    transfers.add(mapResultSetToTransfer(resultSet));
                }
            }
        }

        return transfers;
    }


    // Get Transfers By Account
    public List<Transfer> getTransfersByAccount(Long accountNumber)
            throws SQLException {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Account number must be positive.");
        }

        String sql = """
                SELECT *
                FROM transfers
                WHERE from_account = ?
                   OR to_account = ?
                ORDER BY transfer_date DESC
                """;

        List<Transfer> transfers = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);
            ps.setLong(2, accountNumber);

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    transfers.add(mapResultSetToTransfer(resultSet));
                }
            }
        }

        return transfers;
    }


    // Get All Transfers
    public List<Transfer> getAllTransfers() throws SQLException {

        String sql = """
                SELECT *
                FROM transfers
                ORDER BY transfer_date DESC, transfer_id DESC
                """;

        List<Transfer> transfers = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                transfers.add(mapResultSetToTransfer(resultSet));
            }
        }

        return transfers;
    }


    // ResultSet Mapping
    private Transfer mapResultSetToTransfer(ResultSet resultSet)
            throws SQLException {

        Long transferId = resultSet.getLong("transfer_id");
        Long fromAccount = resultSet.getLong("from_account");
        Long toAccount = resultSet.getLong("to_account");

        java.math.BigDecimal amount =
                resultSet.getBigDecimal("amount");

        Timestamp timestamp =
                resultSet.getTimestamp("transfer_date");

        return new Transfer(
                transferId,
                fromAccount,
                toAccount,
                amount,
                timestamp.toLocalDateTime()
        );
    }
}
