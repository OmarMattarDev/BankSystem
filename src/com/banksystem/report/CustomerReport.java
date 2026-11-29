
package com.banksystem.report;

import com.banksystem.model.Account;
import com.banksystem.model.Customer;
import com.banksystem.service.AccountService;
import com.banksystem.service.CustomerService;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class CustomerReport {

    private final CustomerService customerService;
    private final AccountService accountService;

    public CustomerReport(
            CustomerService customerService,
            AccountService accountService) {

        if (customerService == null || accountService == null) {
            throw new IllegalArgumentException(
                    "Services cannot be null.");
        }

        this.customerService = customerService;
        this.accountService = accountService;
    }

    // Get Account Count Per Customer
    public Map<Long, Long> getAccountCountPerCustomer()
            throws SQLException {

        List<Account> accounts =
                accountService.getAllAccounts();

        return accounts.stream()
                .collect(Collectors.groupingBy(
                        Account::getCustomerId,
                        Collectors.counting()
                ));
    }

    // Get Customers Without Accounts
    public List<Customer> getCustomersWithoutAccounts()
            throws SQLException {

        List<Customer> customers =
                customerService.getAllCustomers();

        List<Account> accounts =
                accountService.getAllAccounts();

        Set<Long> customerIdsWithAccounts =
                accounts.stream()
                        .map(Account::getCustomerId)
                        .collect(Collectors.toSet());

        return customers.stream()
                .filter(customer ->
                        !customerIdsWithAccounts.contains(
                                customer.getCustomerId()))
                .collect(Collectors.toList());
    }

    // Get Customers With Most Accounts
    public List<Customer> getCustomersWithMostAccounts(int limit)
            throws SQLException {

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Limit must be greater than zero.");
        }

        List<Customer> customers =
                customerService.getAllCustomers();

        Map<Long, Long> accountCounts =
                getAccountCountPerCustomer();

        return customers.stream()
                .sorted((first, second) ->
                        Long.compare(
                                accountCounts.getOrDefault(
                                        second.getCustomerId(), 0L),
                                accountCounts.getOrDefault(
                                        first.getCustomerId(), 0L)))
                .limit(limit)
                .collect(Collectors.toList());
    }
}
