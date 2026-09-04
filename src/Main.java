import java.util.*;

public class Main {

    public static void main(String[] args) {

        // =========================
        // Create Bank
        // =========================

        Bank bank = new Bank();


        // =========================
        // Create Accounts
        // =========================

        BankAccount account1 =
                new BankAccount(
                        1001,
                        "Omar",
                        5000,
                        BankStatus.ACTIVE
                );

        BankAccount account2 =
                new BankAccount(
                        1002,
                        "Ahmed",
                        3000,
                        BankStatus.FROZEN
                );

        SavingsAccount account3 =
                new SavingsAccount(
                        1003,
                        "Sara",
                        10000,
                        BankStatus.ACTIVE,
                        5.0,
                        2000
                );

        SavingsAccount account4 =
                new SavingsAccount(
                        1004,
                        "Mona",
                        7000,
                        BankStatus.ACTIVE,
                        3.5,
                        1500
                );

        CurrentAccount account5 =
                new CurrentAccount(
                        1005,
                        "Omar",
                        8000,
                        BankStatus.ACTIVE,
                        50
                );

        CurrentAccount account6 =
                new CurrentAccount(
                        1006,
                        "Youssef",
                        2000,
                        BankStatus.CLOSED,
                        25
                );


        // =========================
        // Add Accounts
        // =========================

        bank.addAccount(account1);
        bank.addAccount(account2);
        bank.addAccount(account3);
        bank.addAccount(account4);
        bank.addAccount(account5);
        bank.addAccount(account6);


        // =========================
        // Display All Accounts
        // =========================

        System.out.println("========== ALL ACCOUNTS ==========");

        bank.getAccounts()
                .forEach(System.out::println);


        // =========================
        // Deposit & Withdraw
        // =========================

        System.out.println("========== TRANSACTIONS ==========");

        account1.deposit(1000);
        account1.withdraw(500);

        System.out.println("Omar Balance After Transactions: "
                + account1.getBalance());


        // =========================
        // Savings Account
        // =========================

        System.out.println("\n========== SAVINGS ACCOUNT ==========");

        System.out.println(account3);

        account3.addInterest();

        System.out.println("After Adding Interest:");
        System.out.println(account3);


        // =========================
        // Current Account
        // =========================

        System.out.println("========== CURRENT ACCOUNT ==========");

        System.out.println(account5);

        account5.withdraw(1000);

        System.out.println("After Withdrawal:");
        System.out.println(account5);


        // =========================
        // Change Status
        // =========================

        System.out.println("========== STATUS ==========");

        account2.changeStatus(BankStatus.ACTIVE);

        System.out.println(
                "Ahmed Status: " + account2.getStatus()
        );


        // =========================
        // Account Types
        // =========================

        System.out.println("\n========== ACCOUNT TYPES ==========");

        System.out.println(
                "Savings Accounts: "
                        + bank.getSavingsAccounts().size()
        );

        System.out.println(
                "Current Accounts: "
                        + bank.getCurrentAccounts().size()
        );


        // =========================
        // Active / Frozen / Closed
        // =========================

        System.out.println("\n========== ACCOUNT STATUS ==========");

        System.out.println(
                "Active Accounts: "
                        + bank.getActiveAccounts().size()
        );

        System.out.println(
                "Frozen Accounts: "
                        + bank.getFrozenAccounts().size()
        );

        System.out.println(
                "Closed Accounts: "
                        + bank.getClosedAccounts().size()
        );


        // =========================
        // Sorting
        // =========================

        System.out.println("\n========== SORT BY BALANCE ==========");

        bank.sortAccountsByBalance()
                .forEach(System.out::println);


        System.out.println("\n========== SORT BY OWNER ==========");

        bank.sortAccountsByOwner()
                .forEach(System.out::println);


        System.out.println("\n========== SORT BY STATUS THEN BALANCE ==========");

        bank.sortByStatusThenBalance()
                .forEach(System.out::println);


        // =========================
        // Top Richest Accounts
        // =========================

        System.out.println("\n========== TOP 3 RICHEST ACCOUNTS ==========");

        bank.topRichestAccounts(3)
                .forEach(System.out::println);


        // =========================
        // Balance Queries
        // =========================

        System.out.println("\n========== BALANCE QUERIES ==========");

        System.out.println("Accounts Above 5000:");

        bank.getAccountsAboveBalance(5000)
                .forEach(System.out::println);


        System.out.println("Accounts Between 2000 and 8000:");

        bank.getAccountsBetween(2000, 8000)
                .forEach(System.out::println);


        // =========================
        // Owner Search
        // =========================

        System.out.println("\n========== OWNER SEARCH ==========");

        bank.getAccountsByOwner("Omar")
                .forEach(System.out::println);


        // =========================
        // Statistics
        // =========================

        System.out.println("\n========== STATISTICS ==========");

        System.out.println(
                "Number Of Accounts: "
                        + bank.numberOfAccounts()
        );

        System.out.println(
                "Total Balance: "
                        + bank.totalBalance()
        );

        System.out.println(
                "Average Balance: "
                        + bank.averageBalance()
        );

        System.out.println(
                "Balance Statistics: "
                        + bank.balanceStatistics()
        );


        // =========================
        // Richest & Poorest
        // =========================

        System.out.println("\n========== RICHEST & POOREST ==========");

        bank.richestAccount()
                .ifPresent(account ->
                        System.out.println(
                                "Richest Account:\n" + account
                        )
                );

        bank.poorestAccount()
                .ifPresent(account ->
                        System.out.println(
                                "Poorest Account:\n" + account
                        )
                );


        // =========================
        // Match Operations
        // =========================

        System.out.println("\n========== MATCH OPERATIONS ==========");

        System.out.println(
                "Has Frozen Accounts: "
                        + bank.hasFrozenAccounts()
        );

        System.out.println(
                "All Accounts Active: "
                        + bank.allAccountsActive()
        );

        System.out.println(
                "Any Account Above 15000: "
                        + bank.anyAccountAbove(15000)
        );

        System.out.println(
                "No Closed Accounts: "
                        + bank.noneClosedAccounts()
        );


        // =========================
        // Grouping By Status
        // =========================

        System.out.println("\n========== GROUP BY STATUS ==========");

        bank.groupAccountsByStatus()
                .forEach(
                        (status, accounts) -> {
                            System.out.println(
                                    "\n" + status
                            );

                            accounts.forEach(
                                    account ->
                                            System.out.println(
                                                    "  Account "
                                                            + account.getAccountNumber()
                                            )
                            );
                        }
                );


        // =========================
        // Grouping By Account Type
        // =========================

        System.out.println("\n========== GROUP BY ACCOUNT TYPE ==========");

        bank.groupByAccountType()
                .forEach(
                        (type, accounts) ->
                                System.out.println(
                                        type.getSimpleName()
                                                + " = "
                                                + accounts.size()
                                )
                );


        // =========================
        // Total Balance Per Status
        // =========================

        System.out.println("\n========== TOTAL BALANCE PER STATUS ==========");

        bank.totalBalancePerStatus()
                .forEach(
                        (status, total) ->
                                System.out.println(
                                        status + " : " + total
                                )
                );


        // =========================
        // Average Balance Per Status
        // =========================

        System.out.println("\n========== AVERAGE BALANCE PER STATUS ==========");

        bank.averageBalancePerStatus()
                .forEach(
                        (status, average) ->
                                System.out.println(
                                        status + " : " + average
                                )
                );


        // =========================
        // Total Balance Per Owner
        // =========================

        System.out.println("\n========== TOTAL BALANCE PER OWNER ==========");

        bank.totalBalancePerOwner()
                .forEach(
                        (owner, total) ->
                                System.out.println(
                                        owner + " : " + total
                                )
                );


        // =========================
        // Richest Owner
        // =========================

        System.out.println("\n========== RICHEST OWNER ==========");

        bank.richestOwner()
                .ifPresent(
                        owner ->
                                System.out.println(
                                        "Richest Owner: " + owner
                                )
                );


        // =========================
        // Owners Sorted By Total Balance
        // =========================

        System.out.println(
                "\n========== OWNERS SORTED BY TOTAL BALANCE =========="
        );

        bank.ownersSortedByTotalBalance()
                .forEach(System.out::println);


        // =========================
        // Partitioning
        // =========================

        System.out.println("\n========== PARTITION BY ACTIVE ==========");

        bank.partitionByActive()
                .forEach(
                        (active, accounts) ->
                                System.out.println(
                                        active
                                                + " : "
                                                + accounts.size()
                                )
                );


        System.out.println(
                "\n========== PARTITION COUNT BY ACTIVE =========="
        );

        bank.partitionCountByActive()
                .forEach(
                        (active, count) ->
                                System.out.println(
                                        active
                                                + " : "
                                                + count
                                )
                );


        // =========================
        // Final Message
        // =========================

        System.out.println(
                "\n========== BANK SYSTEM DEMO COMPLETED =========="
        );
    }
}
