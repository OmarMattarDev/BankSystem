
package com.banksystem.workflow;

import com.banksystem.model.CurrentAccount;
import com.banksystem.model.SavingsAccount;
import com.banksystem.service.CurrentAccountService;
import com.banksystem.service.SavingsAccountService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PeriodicBankingWorkflow {

    private final SavingsAccountService savingsAccountService;
    private final CurrentAccountService currentAccountService;

    public PeriodicBankingWorkflow(
            SavingsAccountService savingsAccountService,
            CurrentAccountService currentAccountService) {

        if (savingsAccountService == null
                || currentAccountService == null) {

            throw new IllegalArgumentException(
                    "Services cannot be null.");
        }

        this.savingsAccountService = savingsAccountService;
        this.currentAccountService = currentAccountService;
    }

    // Process Savings Interest
    public List<Long> processSavingsInterest()
            throws SQLException {

        List<SavingsAccount> savingsAccounts =
                savingsAccountService.getAllSavingsAccounts();

        List<Long> eligibleAccountNumbers =
                savingsAccounts.stream()

                        .filter(SavingsAccount::isActive)

                        .filter(SavingsAccount::hasMinimumBalance)

                        .filter(account ->
                                account.calculateInterest()
                                        .compareTo(BigDecimal.ZERO) > 0)

                        .map(SavingsAccount::getAccountNumber)

                        .toList();

        List<Long> processedAccounts = new ArrayList<>();

        for (Long accountNumber : eligibleAccountNumbers) {

            if (savingsAccountService.applyInterest(accountNumber)) {
                processedAccounts.add(accountNumber);
            }
        }

        return processedAccounts;
    }

    // Process Current Account Fees
    public List<Long> processCurrentAccountFees()
            throws SQLException {

        List<CurrentAccount> currentAccounts =
                currentAccountService.getAllCurrentAccounts();

        List<Long> eligibleAccountNumbers =
                currentAccounts.stream()

                        .filter(CurrentAccount::isActive)

                        .filter(account ->
                                account.getTransactionFee()
                                        .compareTo(BigDecimal.ZERO) > 0)

                        .filter(account ->
                                account.getBalance().compareTo(
                                        account.getTransactionFee()) >= 0)

                        .map(CurrentAccount::getAccountNumber)

                        .toList();

        List<Long> processedAccounts = new ArrayList<>();

        for (Long accountNumber : eligibleAccountNumbers) {

            if (currentAccountService.chargeTransactionFee(
                    accountNumber)) {

                processedAccounts.add(accountNumber);
            }
        }

        return processedAccounts;
    }
}
