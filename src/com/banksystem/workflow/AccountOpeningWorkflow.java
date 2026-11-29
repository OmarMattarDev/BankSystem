
package com.banksystem.workflow;

import com.banksystem.model.Customer;
import com.banksystem.model.SavingsAccount;
import com.banksystem.model.CurrentAccount;
import com.banksystem.service.CustomerService;
import com.banksystem.service.SavingsAccountService;
import com.banksystem.service.CurrentAccountService;

import java.sql.SQLException;

public class AccountOpeningWorkflow {

    private final CustomerService customerService;
    private final SavingsAccountService savingsAccountService;
    private final CurrentAccountService currentAccountService;

    public AccountOpeningWorkflow(
            CustomerService customerService,
            SavingsAccountService savingsAccountService,
            CurrentAccountService currentAccountService) {

        if (customerService == null
                || savingsAccountService == null
                || currentAccountService == null) {

            throw new IllegalArgumentException(
                    "Services cannot be null.");
        }

        this.customerService = customerService;
        this.savingsAccountService = savingsAccountService;
        this.currentAccountService = currentAccountService;
    }

    // Open Savings Account
    public Long openSavingsAccount(SavingsAccount account)
            throws SQLException {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Savings account cannot be null.");
        }

        validateCustomer(account.getCustomerId());

        return savingsAccountService.openSavingsAccount(account);
    }

    // Open Current Account
    public Long openCurrentAccount(CurrentAccount account)
            throws SQLException {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Current account cannot be null.");
        }

        validateCustomer(account.getCustomerId());

        return currentAccountService.openCurrentAccount(account);
    }

    // Validate Customer
    private void validateCustomer(Long customerId)
            throws SQLException {

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be greater than zero.");
        }

        Customer customer =
                customerService.getCustomerById(customerId);

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer does not exist.");
        }
    }
}
