package com.banksystem.service;

import java.sql.Connection;
import java.sql.SQLException;

public abstract class BaseService {

    protected final Connection connection;

    protected BaseService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null.");
        }

        this.connection = connection;
    }


    // Common Validation
    protected void validateId(Long id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero.");
        }
    }


    // Transaction Management
    protected <T> T executeTransaction(SqlOperation<T> operation)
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
    protected interface SqlOperation<T> {
        T execute() throws SQLException;
    }
}