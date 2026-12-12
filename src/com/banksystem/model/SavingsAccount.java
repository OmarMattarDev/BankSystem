
package com.banksystem.model;

import com.banksystem.model.enums.AccountStatus;
import com.banksystem.model.enums.AccountType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class SavingsAccount extends Account {

    // Fields
    private BigDecimal interestRate;
    private BigDecimal minimumBalance;


    // Constructor for new accounts
    public SavingsAccount(Long customerId, BigDecimal balance,
                          BigDecimal interestRate,
                          BigDecimal minimumBalance) {

        super(customerId, balance);

        setInterestRate(interestRate);
        setMinimumBalance(minimumBalance);

        if (balance.compareTo(minimumBalance) < 0) {
            throw new IllegalArgumentException(
                    "Initial balance cannot be less than minimum balance.");
        }
    }


    // Constructor for database mapping
    public SavingsAccount(Long accountNumber, Long customerId,
                          AccountStatus accountStatus,
                          BigDecimal balance,
                          LocalDateTime createdAt,
                          BigDecimal interestRate,
                          BigDecimal minimumBalance) {

        super(accountNumber, customerId,
                accountStatus, balance, createdAt);

        setInterestRate(interestRate);
        setMinimumBalance(minimumBalance);
    }


    // Getters
    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public BigDecimal getMinimumBalance() {
        return minimumBalance;
    }


    // Setters
    public void setInterestRate(BigDecimal interestRate) {

        if (interestRate == null
                || interestRate.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Interest rate cannot be null or negative.");
        }

        this.interestRate = interestRate;
    }

    public void setMinimumBalance(BigDecimal minimumBalance) {

        if (minimumBalance == null
                || minimumBalance.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Minimum balance cannot be null or negative.");
        }

        this.minimumBalance = minimumBalance;
    }


    // Business Methods
    @Override
    public AccountType getAccountType() {
        return AccountType.SAVINGS;
    }

    public boolean hasMinimumBalance() {

        return getBalance().compareTo(minimumBalance) >= 0;
    }

    public BigDecimal calculateInterest() {

        return getBalance()
                .multiply(interestRate)
                .divide(new BigDecimal("100"), 2,
                        RoundingMode.HALF_UP);
    }


    // Object Methods
    @Override
    public String toString() {

        return "SavingsAccount{" +
                "accountNumber=" + getAccountNumber() +
                ", customerId=" + getCustomerId() +
                ", balance=" + getBalance() +
                ", accountStatus=" + getAccountStatus() +
                ", interestRate=" + interestRate +
                ", minimumBalance=" + minimumBalance +
                ", createdAt=" + getCreatedAt() +
                '}';
    }
}
