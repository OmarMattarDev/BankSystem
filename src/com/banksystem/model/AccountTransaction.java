
package com.banksystem.model;

import com.banksystem.model.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class AccountTransaction {

    // Fields
    private Long transactionId;
    private Long accountNumber;
    private Long transferId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private String description;
    private LocalDateTime transactionDate;


    // Constructor for new transactions
    public AccountTransaction(Long accountNumber, Long transferId,
                              TransactionType transactionType,
                              BigDecimal amount,
                              BigDecimal balanceBefore,
                              BigDecimal balanceAfter,
                              String description) {

        setAccountNumber(accountNumber);
        setTransferId(transferId);
        setTransactionType(transactionType);
        setAmount(amount);
        setBalanceBefore(balanceBefore);
        setBalanceAfter(balanceAfter);
        setDescription(description);

        this.transactionDate = LocalDateTime.now();
    }


    // Constructor for database mapping
    public AccountTransaction(Long transactionId,
                              Long accountNumber,
                              Long transferId,
                              TransactionType transactionType,
                              BigDecimal amount,
                              BigDecimal balanceBefore,
                              BigDecimal balanceAfter,
                              String description,
                              LocalDateTime transactionDate) {

        if (transactionId == null || transactionId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid transaction ID.");
        }

        this.transactionId = transactionId;

        setAccountNumber(accountNumber);
        setTransferId(transferId);
        setTransactionType(transactionType);
        setAmount(amount);
        setBalanceBefore(balanceBefore);
        setBalanceAfter(balanceAfter);
        setDescription(description);

        if (transactionDate == null
                || transactionDate.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Invalid transaction date.");
        }

        this.transactionDate = transactionDate;
    }


    // Getters
    public Long getTransactionId() {
        return transactionId;
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public Long getTransferId() {
        return transferId;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceBefore() {
        return balanceBefore;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }


    // Setters
    private void setAccountNumber(Long accountNumber) {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account number.");
        }

        this.accountNumber = accountNumber;
    }

    private void setTransferId(Long transferId) {

        if (transferId != null && transferId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid transfer ID.");
        }

        this.transferId = transferId;
    }

    private void setTransactionType(TransactionType transactionType) {

        if (transactionType == null) {
            throw new IllegalArgumentException(
                    "Transaction type cannot be null.");
        }

        this.transactionType = transactionType;
    }

    private void setAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Transaction amount must be greater than zero.");
        }

        this.amount = amount;
    }

    private void setBalanceBefore(BigDecimal balanceBefore) {

        validateBalance(balanceBefore, "Balance before");
        this.balanceBefore = balanceBefore;
    }

    private void setBalanceAfter(BigDecimal balanceAfter) {

        validateBalance(balanceAfter, "Balance after");
        this.balanceAfter = balanceAfter;
    }

    private void setDescription(String description) {

        if (description != null && description.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "Description cannot exceed 255 characters.");
        }

        this.description = description == null || description.isBlank()
                ? null : description.trim();
    }


    // Validation Methods
    private void validateBalance(BigDecimal balance, String fieldName) {

        if (balance == null
                || balance.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    fieldName + " cannot be null or negative.");
        }
    }


    // Object Methods
    @Override
    public String toString() {

        return "AccountTransaction{" +
                "transactionId=" + transactionId +
                ", accountNumber=" + accountNumber +
                ", transferId=" + transferId +
                ", transactionType=" + transactionType +
                ", amount=" + amount +
                ", balanceBefore=" + balanceBefore +
                ", balanceAfter=" + balanceAfter +
                ", description='" + description + '\'' +
                ", transactionDate=" + transactionDate +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof AccountTransaction)) {
            return false;
        }

        AccountTransaction transaction =
                (AccountTransaction) obj;

        return transactionId != null
                && transactionId.equals(transaction.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(transactionId);
    }
}
