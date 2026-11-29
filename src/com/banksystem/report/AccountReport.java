
package com.banksystem.report;

import com.banksystem.model.Account;
import com.banksystem.model.enums.AccountStatus;
import com.banksystem.model.enums.AccountType;
import com.banksystem.service.AccountService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AccountReport {

    private final AccountService accountService;

    public AccountReport(AccountService accountService) {

        if (accountService == null) {
            throw new IllegalArgumentException(
                    "Account service cannot be null.");
        }

        this.accountService = accountService;
    }

    // Get Account Count By Status
    public Map<AccountStatus, Long> getAccountCountByStatus()
            throws SQLException {

        return accountService.getAllAccounts().stream()
                .collect(Collectors.groupingBy(
                        Account::getAccountStatus,
                        Collectors.counting()
                ));
    }

    // Get Account Count By Type
    public Map<AccountType, Long> getAccountCountByType()
            throws SQLException {

        return accountService.getAllAccounts().stream()
                .collect(Collectors.groupingBy(
                        Account::getAccountType,
                        Collectors.counting()
                ));
    }

    // Get Total Balance
    public BigDecimal getTotalBalance()
            throws SQLException {

        return accountService.getAllAccounts().stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Get Average Balance
    public BigDecimal getAverageBalance()
            throws SQLException {

        List<Account> accounts =
                accountService.getAllAccounts();

        if (accounts.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalBalance =
                accounts.stream()
                        .map(Account::getBalance)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalBalance.divide(
                BigDecimal.valueOf(accounts.size()),
                2,
                RoundingMode.HALF_UP
        );
    }

    // Get Top Accounts By Balance
    public List<Account> getTopAccountsByBalance(int limit)
            throws SQLException {

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Limit must be greater than zero.");
        }

        return accountService.getAllAccounts().stream()
                .sorted((first, second) ->
                        second.getBalance().compareTo(
                                first.getBalance()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Get Total Balance Per Customer
    public Map<Long, BigDecimal> getTotalBalancePerCustomer()
            throws SQLException {

        return accountService.getAllAccounts().stream()
                .collect(Collectors.groupingBy(
                        Account::getCustomerId,
                        Collectors.mapping(
                                Account::getBalance,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        BigDecimal::add
                                )
                        )
                ));
    }
}
