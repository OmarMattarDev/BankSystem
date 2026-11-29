
package com.banksystem.model;

import com.banksystem.model.enums.AccountStatus;
import com.banksystem.model.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public abstract class Account {

    // Fields
    private Long accountNumber;
    private Long customerId;
    private AccountStatus accountStatus;
    private BigDecimal balance;
    private LocalDateTime createdAt;


    // Constructor for new accounts
    protected Account(Long customerId, BigDecimal balance) {

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        this.customerId = customerId;

        setBalance(balance);

        this.accountStatus = AccountStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
    }


    // Constructor for database mapping
    protected Account(Long accountNumber, Long customerId,
                      AccountStatus accountStatus,
                      BigDecimal balance,
                      LocalDateTime createdAt) {

        if (accountNumber == null || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account number.");
        }

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        this.accountNumber = accountNumber;
        this.customerId = customerId;

        setAccountStatus(accountStatus);
        setBalance(balance);

        if (createdAt == null
                || createdAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Invalid account creation date.");
        }

        this.createdAt = createdAt;
    }


    // Getters
    public Long getAccountNumber() {
        return accountNumber;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public abstract AccountType getAccountType();


    // Setters
    public void setAccountStatus(AccountStatus accountStatus) {

        if (accountStatus == null) {
            throw new IllegalArgumentException(
                    "Account status cannot be null.");
        }

        this.accountStatus = accountStatus;
    }

    public void setBalance(BigDecimal balance) {

        if (balance == null
                || balance.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Balance cannot be null or negative.");
        }

        this.balance = balance;
    }


    // Business Methods
    public boolean isActive() {
        return accountStatus == AccountStatus.ACTIVE;
    }

    public boolean isFrozen() {
        return accountStatus == AccountStatus.FROZEN;
    }

    public boolean isClosed() {
        return accountStatus == AccountStatus.CLOSED;
    }

    public void activate() {
        setAccountStatus(AccountStatus.ACTIVE);
    }

    public void freeze() {
        setAccountStatus(AccountStatus.FROZEN);
    }

    public void close() {
        setAccountStatus(AccountStatus.CLOSED);
    }


    // Object Methods
    @Override
    public String toString() {

        return "Account{" +
                "accountNumber=" + accountNumber +
                ", customerId=" + customerId +
                ", accountType=" + getAccountType() +
                ", accountStatus=" + accountStatus +
                ", balance=" + balance +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Account)) {
            return false;
        }

        Account account = (Account) obj;

        return accountNumber != null
                && accountNumber.equals(account.accountNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(accountNumber);
    }
}
