# 🏦 Bank Management System

A Java-based Bank Management System that demonstrates Object-Oriented Programming, Inheritance, Encapsulation, Enums, Java Collections, Lambda Expressions, Comparators, Optional, and the Stream API.

The project simulates a simple banking system where different types of bank accounts can be created, managed, searched, filtered, sorted, grouped, and analyzed using Java Collections and Stream API operations.

## 🚀 Features

* Add and manage bank accounts
* Support different account types:

  * `BankAccount`
  * `SavingsAccount`
  * `CurrentAccount`
* Manage account statuses (`ACTIVE`, `FROZEN`, `CLOSED`)
* Deposit money into accounts
* Withdraw money from accounts
* Validate account operations based on account status
* Apply interest to savings accounts
* Enforce minimum balance requirements for savings accounts
* Apply transaction fees to current accounts
* Change account status
* Search for accounts by account number and owner
* Filter accounts by balance
* Filter accounts by account status
* Filter accounts by account type
* Sort accounts by balance
* Sort accounts by owner name
* Sort accounts by status and balance
* Sort accounts by owner and balance
* Get top richest accounts
* Get accounts with the lowest balances
* Find richest and poorest accounts
* Calculate total and average balances
* Generate balance statistics
* Count accounts by status and account type
* Group accounts by status
* Group accounts by owner
* Group accounts by account type
* Calculate total balance per status
* Calculate average balance per status
* Calculate total balance per owner
* Find the richest owner
* Sort owners by total balance
* Partition accounts by active status
* Perform matching operations using `anyMatch`, `allMatch`, and `noneMatch`
* Find accounts using `Optional`
* Process and analyze banking data using Java Streams

## 🛠️ Technologies Used

* Java
* IntelliJ IDEA
* Git
* GitHub

## 🧠 Concepts Practiced

### Object-Oriented Programming

The project applies several OOP concepts, including:

* Classes and Objects
* Encapsulation
* Inheritance
* Polymorphism
* Constructor Chaining
* Method Overriding
* Access Modifiers
* Data Validation

### Inheritance

The project uses inheritance to create specialized account types:

```text
BankAccount
├── SavingsAccount
└── CurrentAccount
```

`SavingsAccount` extends `BankAccount` and adds:

* Interest rate
* Minimum balance
* Interest calculation

`CurrentAccount` extends `BankAccount` and adds:

* Transaction fee
* Fee-based withdrawal operations

### Enum

The project uses an enum to represent the current status of a bank account:

```java
BankStatus {
    ACTIVE,
    FROZEN,
    CLOSED
}
```

The account status controls whether banking operations such as deposits and withdrawals are allowed.

### Java Collections

The project uses Java Collections to manage bank accounts:

* `Map`
* `HashMap`
* `List`
* `Set`

A `HashMap` is used to store bank accounts using their account numbers as keys.

### Lambda Expressions

Lambda expressions are used throughout the project for:

* Filtering accounts
* Sorting accounts
* Matching operations
* Finding accounts
* Processing collections

Examples include:

```java
bankAccount -> bankAccount.getStatus() == BankStatus.ACTIVE
```

and:

```java
bankAccount -> bankAccount.getBalance() > amount
```

### Comparator

The project uses `Comparator` for different sorting operations, including:

* Sorting accounts by balance
* Sorting accounts by owner name
* Sorting accounts by status
* Sorting accounts by status and balance
* Sorting accounts by owner and balance
* Sorting in ascending and descending order

Examples of multi-level sorting are implemented using:

```java
thenComparing()
```

### Stream API

The project makes extensive use of Java Streams for:

* Filtering
* Mapping
* Sorting
* Finding elements
* Matching elements
* Collecting
* Grouping
* Partitioning
* Counting
* Calculating totals
* Calculating averages
* Calculating statistics
* Processing map entries

The Stream API is heavily used inside the `Bank` class to process account data.

### Collectors

The project practices several `Collectors` operations, including:

* `toList()`
* `toSet()`
* `groupingBy()`
* `partitioningBy()`
* `counting()`
* `summingDouble()`
* `averagingDouble()`
* `summarizingDouble()`
* `maxBy()`

These collectors are used for grouping accounts, calculating balances, counting accounts, and generating statistics.

### Optional

`Optional` is used when searching for accounts that may not exist.

Examples include:

* Finding the richest account
* Finding the poorest account
* Finding the first frozen account
* Finding the first account belonging to an owner
* Finding the richest owner

### Summary Statistics

The project uses:

```java
DoubleSummaryStatistics
```

to generate statistical information about account balances, including:

* Count
* Sum
* Minimum
* Maximum
* Average

## 📂 Project Structure

```text
BankSystem/
│
├── src/
│   ├── Main.java
│   ├── Bank.java
│   ├── BankAccount.java
│   ├── BankStatus.java
│   ├── SavingsAccount.java
│   └── CurrentAccount.java
│
├── .gitignore
└── README.md
```

## 🏦 Account Types

### BankAccount

The base account class contains:

* Account number
* Owner name
* Balance
* Account status

It provides common banking operations such as:

* Deposit
* Withdrawal
* Status management

### SavingsAccount

A specialized account that provides:

* Interest rate
* Minimum balance
* Interest calculation
* Minimum balance protection during withdrawals

### CurrentAccount

A specialized account that provides:

* Transaction fee
* Fee-based withdrawals
* Balance validation including transaction fees

## 📌 Main Operations

The `Bank` class provides many operations for managing and analyzing bank accounts.

### Account Management

* `addAccount()`
* `removeAccount()`
* `findAccount()`
* `getAccounts()`
* `getAccountsMap()`
* `numberOfAccounts()`

### Account Types

* `getSavingsAccounts()`
* `getCurrentAccounts()`
* `countSavingsAccounts()`
* `countCurrentAccounts()`
* `groupByAccountType()`

### Status Operations

* `getActiveAccounts()`
* `getFrozenAccounts()`
* `getClosedAccounts()`
* `countActiveAccounts()`
* `countStatus()`
* `hasFrozenAccounts()`
* `allAccountsActive()`
* `noneClosedAccounts()`

### Balance Filtering

* `getAccountsAboveBalance()`
* `getAccountsBelowBalance()`
* `getAccountsBetween()`

### Owner Operations

* `getAccountsByOwner()`
* `firstAccountByOwner()`
* `getOwnerNames()`
* `countAccountsPerOwner()`
* `totalBalancePerOwner()`
* `richestOwner()`
* `ownersSortedByTotalBalance()`

### Sorting

* `sortAccountsByBalance()`
* `sortAccountsByOwner()`
* `sortByStatusThenBalance()`
* `sortByOwnerThenBalance()`

### Top / Min / Max Operations

* `topRichestAccounts()`
* `lowestBalances()`
* `richestAccount()`
* `poorestAccount()`
* `firstFrozenAccount()`

### Statistics

* `totalBalance()`
* `averageBalance()`
* `balanceStatistics()`
* `totalBalancePerStatus()`
* `averageBalancePerStatus()`
* `ownerBalanceStatistics()`

### Grouping

* `groupAccountsByStatus()`
* `groupAccountsByOwner()`
* `groupByAccountType()`
* `countAccountsPerOwner()`

### Advanced Grouping & Aggregation

* `richestPerStatus()`
* `averageBalancePerStatus()`
* `totalBalancePerStatus()`
* `totalBalancePerOwner()`
* `ownerBalanceStatistics()`

### Partitioning

* `partitionByActive()`
* `partitionCountByActive()`

### Matching & Finding

The project uses Stream matching operations such as:

* `hasFrozenAccounts()`
* `allAccountsActive()`
* `anyAccountAbove()`
* `noneClosedAccounts()`

It also uses finding operations such as:

* `richestAccount()`
* `poorestAccount()`
* `firstFrozenAccount()`
* `firstAccountByOwner()`

## 💰 Banking Operations

### Deposit

Accounts can receive deposits using:

```java
deposit(double amount)
```

The operation validates the amount and ensures that the account is active.

### Withdrawal

Accounts can withdraw money using:

```java
withdraw(double amount)
```

The operation validates:

* Account status
* Positive withdrawal amount
* Sufficient balance

### Savings Interest

Savings accounts can calculate and add interest using:

```java
addInterest()
```

The interest is calculated based on the current balance and interest rate.

### Current Account Fees

Current accounts apply a transaction fee to withdrawals.

The total withdrawal amount is calculated as:

```text
Withdrawal Amount + Transaction Fee
```

The account must have enough balance to cover the complete transaction.

## 🔐 Validation & Encapsulation

The project applies validation to protect the integrity of account data.

Examples include:

* Account number must be greater than `0`
* Owner name cannot be null or blank
* Owner name must contain at least `3` characters
* Balance cannot be negative
* Account status cannot be null
* Transaction amounts must be positive
* Interest rate cannot be negative
* Minimum balance cannot be negative
* Transaction fee cannot be negative

Fields are kept private and accessed through controlled methods to maintain encapsulation.

## 🎯 Project Goal

The main goal of this project is to apply and reinforce core Java concepts by building a practical Bank Management System.

The project focuses on combining:

* Object-Oriented Programming
* Inheritance
* Encapsulation
* Enum
* Java Collections
* Lambda Expressions
* Comparators
* Optional
* Stream API
* Collectors
* Sorting
* Grouping
* Partitioning
* Data Analysis

The project also provides practical experience in processing real-world style banking data using Java Streams.

## ▶️ How to Run

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Make sure Java is installed and configured.
4. Open the `Main` class.
5. Run the `main` method.

## 🔮 Future Improvements

Possible future improvements include:

* Adding more account types
* Adding customer management
* Adding transaction history
* Adding transfer operations between accounts
* Adding transaction records
* Adding file-based data persistence
* Adding a database using JDBC
* Adding user authentication
* Adding a graphical user interface
* Connecting the project to a backend using Spring Boot

---

### 👨‍💻 Author

**Omar Mattar**

Java Developer in Progress 🚀
