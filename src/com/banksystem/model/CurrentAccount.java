
package com.banksystem.model;

import com.banksystem.model.enums.AccountStatus;
import com.banksystem.model.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CurrentAccount extends Account {

    // Fields
    private BigDecimal transactionFee;


    // Constructor for new accounts
    public CurrentAccount(Long customerId, BigDecimal balance,
                          BigDecimal transactionFee) {

        super(customerId, balance);

        setTransactionFee(transactionFee);
    }


    // Constructor for database mapping
    public CurrentAccount(Long accountNumber, Long customerId,
                          AccountStatus accountStatus,
                          BigDecimal balance,
                          LocalDateTime createdAt,
                          BigDecimal transactionFee) {

        super(accountNumber, customerId,
                accountStatus, balance, createdAt);

        setTransactionFee(transactionFee);
    }


    // Getter
    public BigDecimal getTransactionFee() {
        return transactionFee;
    }


    // Setter
    public void setTransactionFee(BigDecimal transactionFee) {

        if (transactionFee == null
                || transactionFee.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Transaction fee cannot be null or negative.");
        }

        this.transactionFee = transactionFee;
    }


    // Business Methods
    @Override
    public AccountType getAccountType() {
        return AccountType.CURRENT;
    }


    // Object Methods
    @Override
    public String toString() {

        return "CurrentAccount{" +
                "accountNumber=" + getAccountNumber() +
                ", customerId=" + getCustomerId() +
                ", balance=" + getBalance() +
                ", accountStatus=" + getAccountStatus() +
                ", transactionFee=" + transactionFee +
                ", createdAt=" + getCreatedAt() +
                '}';
    }
}
