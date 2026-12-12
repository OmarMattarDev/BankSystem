
package com.banksystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Transfer {

    // Fields
    private Long transferId;
    private Long fromAccount;
    private Long toAccount;
    private BigDecimal amount;
    private LocalDateTime transferDate;


    // Constructor for new transfers
    public Transfer(Long fromAccount, Long toAccount,
                    BigDecimal amount) {

        setFromAccount(fromAccount);
        setToAccount(toAccount);
        setAmount(amount);

        this.transferDate = LocalDateTime.now();
    }


    // Constructor for database mapping
    public Transfer(Long transferId, Long fromAccount,
                    Long toAccount, BigDecimal amount,
                    LocalDateTime transferDate) {

        if (transferId == null || transferId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid transfer ID.");
        }

        this.transferId = transferId;

        setFromAccount(fromAccount);
        setToAccount(toAccount);
        setAmount(amount);

        if (transferDate == null
                || transferDate.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Invalid transfer date.");
        }

        this.transferDate = transferDate;
    }


    // Getters
    public Long getTransferId() {
        return transferId;
    }

    public Long getFromAccount() {
        return fromAccount;
    }

    public Long getToAccount() {
        return toAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getTransferDate() {
        return transferDate;
    }


    // Setters
    private void setFromAccount(Long fromAccount) {

        if (fromAccount == null || fromAccount <= 0) {
            throw new IllegalArgumentException(
                    "Invalid sender account.");
        }

        this.fromAccount = fromAccount;
        validateDifferentAccounts();
    }

    private void setToAccount(Long toAccount) {

        if (toAccount == null || toAccount <= 0) {
            throw new IllegalArgumentException(
                    "Invalid receiver account.");
        }

        this.toAccount = toAccount;
        validateDifferentAccounts();
    }

    private void setAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Transfer amount must be greater than zero.");
        }

        this.amount = amount;
    }


    // Validation Methods
    private void validateDifferentAccounts() {

        if (fromAccount != null && toAccount != null
                && fromAccount.equals(toAccount)) {

            throw new IllegalArgumentException(
                    "Sender and receiver accounts must be different.");
        }
    }


    // Object Methods
    @Override
    public String toString() {

        return "Transfer{" +
                "transferId=" + transferId +
                ", fromAccount=" + fromAccount +
                ", toAccount=" + toAccount +
                ", amount=" + amount +
                ", transferDate=" + transferDate +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Transfer)) {
            return false;
        }

        Transfer transfer = (Transfer) obj;

        return transferId != null
                && transferId.equals(transfer.transferId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(transferId);
    }
}
