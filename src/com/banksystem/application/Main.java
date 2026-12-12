package com.banksystem.application;

import com.banksystem.config.DatabaseConnection;
import com.banksystem.model.Account;
import com.banksystem.model.AccountTransaction;
import com.banksystem.model.CurrentAccount;
import com.banksystem.model.Customer;
import com.banksystem.model.SavingsAccount;
import com.banksystem.model.Transfer;
import com.banksystem.model.enums.AccountStatus;
import com.banksystem.model.enums.TransactionType;
import com.banksystem.report.AccountReport;
import com.banksystem.report.CustomerReport;
import com.banksystem.report.TransactionReport;
import com.banksystem.report.TransferReport;
import com.banksystem.service.AccountService;
import com.banksystem.service.AccountTransactionService;
import com.banksystem.service.CurrentAccountService;
import com.banksystem.service.CustomerService;
import com.banksystem.service.SavingsAccountService;
import com.banksystem.service.TransferService;
import com.banksystem.workflow.AccountOpeningWorkflow;
import com.banksystem.workflow.PeriodicBankingWorkflow;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Main {

    private static final BigDecimal DEMO_TRANSFER_AMOUNT =
            new BigDecimal("250.00");

    private static final BigDecimal DEMO_DEPOSIT_AMOUNT =
            new BigDecimal("1000.00");

    private static final BigDecimal DEMO_WITHDRAWAL_AMOUNT =
            new BigDecimal("300.00");

    private Main() {
    }

    public static void main(String[] args) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            System.out.println("==========================================");
            System.out.println("       BANK SYSTEM - APPLICATION");
            System.out.println("==========================================");

            // ========================================
            // 1. Services
            // ========================================

            CustomerService customerService =
                    new CustomerService(connection);

            AccountService accountService =
                    new AccountService(connection);

            SavingsAccountService savingsAccountService =
                    new SavingsAccountService(connection);

            CurrentAccountService currentAccountService =
                    new CurrentAccountService(connection);

            AccountTransactionService transactionService =
                    new AccountTransactionService(connection);

            TransferService transferService =
                    new TransferService(connection);


            // ========================================
            // 2. Workflows
            // ========================================

            AccountOpeningWorkflow accountOpeningWorkflow =
                    new AccountOpeningWorkflow(
                            customerService,
                            savingsAccountService,
                            currentAccountService
                    );

            PeriodicBankingWorkflow periodicBankingWorkflow =
                    new PeriodicBankingWorkflow(
                            savingsAccountService,
                            currentAccountService
                    );


            // ========================================
            // 3. Reports
            // ========================================

            CustomerReport customerReport =
                    new CustomerReport(
                            customerService,
                            accountService
                    );

            AccountReport accountReport =
                    new AccountReport(accountService);

            TransactionReport transactionReport =
                    new TransactionReport(transactionService);

            TransferReport transferReport =
                    new TransferReport(transferService);


            // ========================================
            // 4. Create or Retrieve Customers
            // ========================================

            System.out.println("\n[1] CUSTOMER SETUP");

            Customer alice = getOrCreateCustomer(
                    customerService,
                    new Customer(
                            "Alice",
                            "Johnson",
                            "alice.johnson@banksystem.com",
                            "+201000000001",
                            "Cairo, Egypt"
                    )
            );

            Customer bob = getOrCreateCustomer(
                    customerService,
                    new Customer(
                            "Bob",
                            "Smith",
                            "bob.smith@banksystem.com",
                            "+201000000002",
                            "Giza, Egypt"
                    )
            );

            Customer charlie = getOrCreateCustomer(
                    customerService,
                    new Customer(
                            "Charlie",
                            "Brown",
                            "charlie.brown@banksystem.com",
                            "+201000000003",
                            "Alexandria, Egypt"
                    )
            );

            printCustomer(alice);
            printCustomer(bob);
            printCustomer(charlie);


            // ========================================
            // 5. Create or Retrieve Accounts
            // ========================================

            System.out.println("\n[2] ACCOUNT SETUP");

            SavingsAccount aliceSavings =
                    getOrCreateSavingsAccount(
                            alice.getCustomerId(),
                            new BigDecimal("15000.00"),
                            new BigDecimal("5.00"),
                            new BigDecimal("5000.00"),
                            savingsAccountService,
                            accountOpeningWorkflow
                    );

            CurrentAccount aliceCurrent =
                    getOrCreateCurrentAccount(
                            alice.getCustomerId(),
                            new BigDecimal("7000.00"),
                            new BigDecimal("25.00"),
                            currentAccountService,
                            accountOpeningWorkflow
                    );

            SavingsAccount bobSavings =
                    getOrCreateSavingsAccount(
                            bob.getCustomerId(),
                            new BigDecimal("12000.00"),
                            new BigDecimal("4.50"),
                            new BigDecimal("5000.00"),
                            savingsAccountService,
                            accountOpeningWorkflow
                    );

            CurrentAccount bobCurrent =
                    getOrCreateCurrentAccount(
                            bob.getCustomerId(),
                            new BigDecimal("5000.00"),
                            new BigDecimal("20.00"),
                            currentAccountService,
                            accountOpeningWorkflow
                    );

            printAccount(aliceSavings);
            printAccount(aliceCurrent);
            printAccount(bobSavings);
            printAccount(bobCurrent);

            // Charlie intentionally has no account.
            // This helps us test the customers-without-accounts report.


            // ========================================
            // 6. Account Service & Status Tests
            // ========================================

            System.out.println("\n[3] ACCOUNT SERVICE & STATUS TESTS");

            Account foundAccount =
                    accountService.getAccountByNumber(
                            aliceSavings.getAccountNumber()
                    );

            System.out.println("Account lookup:");
            System.out.println(foundAccount);

            System.out.println("Active accounts count: "
                    + accountService.getAccountsByStatus(
                    AccountStatus.ACTIVE
            ).size());

            System.out.println("Alice savings calculated interest: "
                    + savingsAccountService.calculateInterest(
                    aliceSavings.getAccountNumber()
            ));

            // Test freeze and re-activate lifecycle on Bob's savings account
            accountService.freezeAccount(bobSavings.getAccountNumber());
            System.out.println("Bob savings status after freeze: "
                    + accountService.getAccountByNumber(
                    bobSavings.getAccountNumber()
            ).getAccountStatus());

            accountService.activateAccount(bobSavings.getAccountNumber());
            System.out.println("Bob savings status after activate: "
                    + accountService.getAccountByNumber(
                    bobSavings.getAccountNumber()
            ).getAccountStatus());


            // ========================================
            // 7. Deposit & Withdrawal Tests
            // ========================================

            System.out.println("\n[4] DEPOSIT & WITHDRAWAL TESTS");

            ensureDemoDeposit(
                    accountService,
                    transactionService,
                    aliceSavings.getAccountNumber(),
                    DEMO_DEPOSIT_AMOUNT
            );

            ensureDemoWithdrawal(
                    accountService,
                    transactionService,
                    bobCurrent.getAccountNumber(),
                    DEMO_WITHDRAWAL_AMOUNT
            );

            System.out.println("Alice savings balance after deposit: "
                    + accountService.getAccountByNumber(
                    aliceSavings.getAccountNumber()
            ).getBalance());

            System.out.println("Bob current balance after withdrawal (incl. fee): "
                    + accountService.getAccountByNumber(
                    bobCurrent.getAccountNumber()
            ).getBalance());


            // ========================================
            // 8. Transfer Service Test
            // ========================================

            System.out.println("\n[5] TRANSFER SERVICE TEST");

            Long transferId = ensureDemoTransfer(
                    transferService,
                    aliceCurrent.getAccountNumber(),
                    bobCurrent.getAccountNumber(),
                    DEMO_TRANSFER_AMOUNT
            );

            Transfer demoTransfer =
                    transferService.getTransferById(transferId);

            System.out.println("Demo transfer:");
            System.out.println(demoTransfer);


            // ========================================
            // 9. Transaction Service Tests
            // ========================================

            System.out.println("\n[6] TRANSACTION SERVICE TESTS");

            List<AccountTransaction> aliceTransactions =
                    transactionService.getTransactionsByAccountNumber(
                            aliceCurrent.getAccountNumber()
                    );

            System.out.println("Alice current account transactions: "
                    + aliceTransactions.size());

            System.out.println("All transactions count: "
                    + transactionService.getAllTransactions().size());

            System.out.println("Transactions for this transfer: "
                    + transactionService.getTransactionsByTransferId(
                    transferId
            ).size());

            System.out.println("Transfer-out transactions count: "
                    + transactionService.getTransactionsByType(
                    TransactionType.TRANSFER_OUT
            ).size());


            // ========================================
            // 10. Customer Reports
            // ========================================

            System.out.println("\n[7] CUSTOMER REPORTS");

            System.out.println("Account count per customer:");
            System.out.println(
                    customerReport.getAccountCountPerCustomer()
            );

            System.out.println("Customers without accounts:");

            customerReport.getCustomersWithoutAccounts()
                    .forEach(System.out::println);

            System.out.println("Customers with most accounts:");

            customerReport.getCustomersWithMostAccounts(3)
                    .forEach(System.out::println);


            // ========================================
            // 11. Account Reports
            // ========================================

            System.out.println("\n[8] ACCOUNT REPORTS");

            System.out.println("Account count by status:");
            System.out.println(
                    accountReport.getAccountCountByStatus()
            );

            System.out.println("Account count by type:");
            System.out.println(
                    accountReport.getAccountCountByType()
            );

            System.out.println("Total balance:");
            System.out.println(accountReport.getTotalBalance());

            System.out.println("Average balance:");
            System.out.println(accountReport.getAverageBalance());

            System.out.println("Top accounts by balance:");

            accountReport.getTopAccountsByBalance(3)
                    .forEach(System.out::println);

            System.out.println("Total balance per customer:");
            System.out.println(
                    accountReport.getTotalBalancePerCustomer()
            );


            // ========================================
            // 12. Transaction Reports
            // ========================================

            System.out.println("\n[9] TRANSACTION REPORTS");

            System.out.println("Transaction count by type:");
            System.out.println(
                    transactionReport.getTransactionCountByType()
            );

            System.out.println("Total transaction amount by type:");
            System.out.println(
                    transactionReport.getTotalAmountByType()
            );

            System.out.println("Largest transactions:");

            transactionReport.getLargestTransactions(5)
                    .forEach(System.out::println);

            System.out.println("Transactions above 100.00:");

            transactionReport.getTransactionsAboveAmount(
                            new BigDecimal("100.00"))
                    .forEach(System.out::println);


            // ========================================
            // 13. Transfer Reports
            // ========================================

            System.out.println("\n[10] TRANSFER REPORTS");

            System.out.println("Total transferred amount:");
            System.out.println(
                    transferReport.getTotalTransferredAmount()
            );

            System.out.println("Total sent per account:");
            System.out.println(
                    transferReport.getTotalSentPerAccount()
            );

            System.out.println("Total received per account:");
            System.out.println(
                    transferReport.getTotalReceivedPerAccount()
            );

            System.out.println("Largest transfers:");

            transferReport.getLargestTransfers(5)
                    .forEach(System.out::println);


            // ========================================
            // 14. Final Database Summary
            // ========================================

            System.out.println("\n[11] FINAL SUMMARY");

            System.out.println("Customers: "
                    + customerService.getAllCustomers().size());

            System.out.println("Accounts: "
                    + accountService.getAllAccounts().size());

            System.out.println("Savings accounts: "
                    + savingsAccountService.getAllSavingsAccounts().size());

            System.out.println("Current accounts: "
                    + currentAccountService.getAllCurrentAccounts().size());

            System.out.println("Transfers: "
                    + transferService.getAllTransfers().size());

            System.out.println("Transactions: "
                    + transactionService.getAllTransactions().size());


            /*
             * Periodic operations are intentionally not executed
             * automatically when Main starts.
             *
             * Applying interest or charging fees changes account balances.
             * Running these methods every time Main starts would repeatedly
             * apply interest and fees.
             *
             * Run them manually when you intentionally want to process
             * the periodic banking operations:
             *
             * List<Long> interestProcessed =
             *         periodicBankingWorkflow.processSavingsInterest();
             *
             * List<Long> feesProcessed =
             *         periodicBankingWorkflow.processCurrentAccountFees();
             *
             * System.out.println(interestProcessed);
             * System.out.println(feesProcessed);
             */


            System.out.println("\n==========================================");
            System.out.println("       BANK SYSTEM FINISHED");
            System.out.println("==========================================");

        } catch (SQLException e) {

            System.err.println("Database operation failed:");
            e.printStackTrace();

        } catch (IllegalArgumentException e) {

            System.err.println("Invalid operation: " + e.getMessage());

        } catch (Exception e) {

            System.err.println("Unexpected application error:");
            e.printStackTrace();
        }
    }


    // ========================================
    // Helper Methods
    // ========================================

    private static Customer getOrCreateCustomer(
            CustomerService customerService,
            Customer newCustomer) throws SQLException {

        Customer existingCustomer =
                customerService.getCustomerByEmail(
                        newCustomer.getEmail()
                );

        if (existingCustomer != null) {
            return existingCustomer;
        }

        Long customerId =
                customerService.registerCustomer(newCustomer);

        return customerService.getCustomerById(customerId);
    }


    private static SavingsAccount getOrCreateSavingsAccount(
            Long customerId,
            BigDecimal initialBalance,
            BigDecimal interestRate,
            BigDecimal minimumBalance,
            SavingsAccountService savingsAccountService,
            AccountOpeningWorkflow accountOpeningWorkflow)
            throws SQLException {

        SavingsAccount existingAccount =
                savingsAccountService.getAllSavingsAccounts().stream()
                        .filter(account ->
                                account.getCustomerId().equals(customerId))
                        .filter(SavingsAccount::isActive)
                        .findFirst()
                        .orElse(null);

        if (existingAccount != null) {
            return existingAccount;
        }

        SavingsAccount newAccount =
                new SavingsAccount(
                        customerId,
                        initialBalance,
                        interestRate,
                        minimumBalance
                );

        Long accountNumber =
                accountOpeningWorkflow.openSavingsAccount(newAccount);

        return savingsAccountService.getSavingsAccountByNumber(
                accountNumber
        );
    }


    private static CurrentAccount getOrCreateCurrentAccount(
            Long customerId,
            BigDecimal initialBalance,
            BigDecimal transactionFee,
            CurrentAccountService currentAccountService,
            AccountOpeningWorkflow accountOpeningWorkflow)
            throws SQLException {

        CurrentAccount existingAccount =
                currentAccountService.getAllCurrentAccounts().stream()
                        .filter(account ->
                                account.getCustomerId().equals(customerId))
                        .filter(CurrentAccount::isActive)
                        .findFirst()
                        .orElse(null);

        if (existingAccount != null) {
            return existingAccount;
        }

        CurrentAccount newAccount =
                new CurrentAccount(
                        customerId,
                        initialBalance,
                        transactionFee
                );

        Long accountNumber =
                accountOpeningWorkflow.openCurrentAccount(newAccount);

        return currentAccountService.getCurrentAccountByNumber(
                accountNumber
        );
    }


    private static void ensureDemoDeposit(
            AccountService accountService,
            AccountTransactionService transactionService,
            Long accountNumber,
            BigDecimal amount) throws SQLException {

        boolean alreadyDeposited =
                transactionService.getTransactionsByAccountNumber(accountNumber)
                        .stream()
                        .anyMatch(tx ->
                                tx.getTransactionType() == TransactionType.DEPOSIT
                                        && tx.getAmount().compareTo(amount) == 0);

        if (!alreadyDeposited) {
            accountService.deposit(accountNumber, amount);
        }
    }


    private static void ensureDemoWithdrawal(
            AccountService accountService,
            AccountTransactionService transactionService,
            Long accountNumber,
            BigDecimal amount) throws SQLException {

        boolean alreadyWithdrawn =
                transactionService.getTransactionsByAccountNumber(accountNumber)
                        .stream()
                        .anyMatch(tx ->
                                tx.getTransactionType() == TransactionType.WITHDRAWAL
                                        && tx.getAmount().compareTo(amount) == 0);

        if (!alreadyWithdrawn) {
            accountService.withdraw(accountNumber, amount);
        }
    }


    private static Long ensureDemoTransfer(
            TransferService transferService,
            Long fromAccount,
            Long toAccount,
            BigDecimal amount) throws SQLException {

        Transfer existingTransfer =
                transferService.getTransfersByFromAccount(fromAccount)
                        .stream()
                        .filter(transfer ->
                                transfer.getToAccount().equals(toAccount))
                        .filter(transfer ->
                                transfer.getAmount().compareTo(amount) == 0)
                        .findFirst()
                        .orElse(null);

        if (existingTransfer != null) {
            return existingTransfer.getTransferId();
        }

        return transferService.transferFunds(
                fromAccount,
                toAccount,
                amount
        );
    }


    private static void printCustomer(Customer customer) {

        System.out.println(
                customer.getCustomerId() + " | "
                        + customer.getFullName() + " | "
                        + customer.getEmail()
        );
    }


    private static void printAccount(Account account) {

        System.out.println(
                account.getAccountType() + " | "
                        + account.getAccountNumber()
                        + " | Customer: " + account.getCustomerId()
                        + " | Balance: " + account.getBalance()
                        + " | Status: " + account.getAccountStatus()
        );
    }
}