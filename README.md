# 🏦 Bank Management System

A Java-based Bank Management System that demonstrates Object-Oriented Programming, Inheritance, Encapsulation, Enums, Java Collections, Lambda Expressions, Comparators, Optional, and the Stream API.

The project simulates a banking system where different types of bank accounts can be created, managed, searched, filtered, sorted, grouped, and analyzed using Java Collections and Stream API operations.

## 🚀 Features

- Add, find, and remove bank accounts
- Support different account types:
  - `BankAccount`
  - `SavingsAccount`
  - `CurrentAccount`
- Manage account statuses (`ACTIVE`, `FROZEN`, `CLOSED`)
- Deposit and withdraw money with status and balance validations
- Apply interest to savings accounts
- Enforce minimum balance requirements for savings accounts
- Apply transaction fees to current accounts during withdrawals
- Search for accounts by account number or owner name
- Filter accounts by balance, status, and account type
- Multi-level sorting by balance, owner name, and account status
- Retrieve top richest accounts and accounts with the lowest balances
- Generate comprehensive balance statistics (`count`, `sum`, `min`, `max`, `average`)
- Group and partition accounts by status, owner, and account type
- Perform matching operations (`anyMatch`, `allMatch`, `noneMatch`)
- Safely handle absent search results using `Optional`

## 🛠️ Technologies Used

- Java
- IntelliJ IDEA
- Git
- GitHub

## 🧠 Concepts Practiced

### Object-Oriented Programming

The project applies core OOP principles, including:

- Classes and Objects
- Encapsulation
- Inheritance
- Polymorphism
- Constructor Chaining
- Method Overriding
- Access Modifiers
- Data Validation

### Inheritance

The project uses inheritance to create specialized account types:

```text
BankAccount
├── SavingsAccount
└── CurrentAccount
SavingsAccount extends BankAccount and adds:

Interest rate

Minimum balance protection

Interest calculation

CurrentAccount extends BankAccount and adds:

Transaction fee

Fee-based withdrawal operations

Enum
The project uses an enum to represent the current status of a bank account:

Java
public enum BankStatus {
    ACTIVE,
    FROZEN,
    CLOSED
}
The account status controls whether banking operations such as deposits and withdrawals are allowed.

Java Collections
The project uses Java Collections to store and process bank accounts:

Map & HashMap (storing accounts using account numbers as keys)

List

Set

Lambda Expressions
Lambda expressions are used throughout the project for filtering, sorting, matching, and processing collections:

Java
bankAccount -> bankAccount.getStatus() == BankStatus.ACTIVE
Java
bankAccount -> bankAccount.getBalance() > amount
Comparator
The project uses Comparator for single and multi-level sorting operations:

Sorting accounts by balance (ascending & descending)

Sorting accounts by owner name

Sorting accounts by status and then by balance

Sorting accounts by owner name and then by balance

Multi-level sorting is implemented using:

Java
Comparator.comparing(...).thenComparing(...)
Stream API & Collectors
The Bank class makes extensive use of the Java Stream API (filter, map, sorted, limit, anyMatch, allMatch, noneMatch, findFirst, min, max, toList) alongside Collectors:

toSet()

groupingBy()

partitioningBy()

counting()

summingDouble()

averagingDouble()

summarizingDouble()

maxBy()

Optional
Optional is used to safely handle queries that might not return a result:

richestAccount()

poorestAccount()

firstFrozenAccount()

firstAccountByOwner()

richestOwner()

Summary Statistics
The project uses DoubleSummaryStatistics to generate statistical insights about account balances (count, sum, min, max, and average).

📂 Project Structure
Plaintext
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
🏦 Account Types
BankAccount
The base account class containing:

Account number

Owner name

Balance

Account status

Provides common banking operations: deposit(), withdraw(), and changeStatus().

SavingsAccount
A specialized account providing:

Interest rate & addInterest() calculation

Minimum balance enforcement during withdrawals

CurrentAccount
A specialized account providing:

Transaction fee deduction on every withdrawal

Combined balance validation (amount + transactionFee)

📌 Main Operations (Bank Class)
Account Management
addAccount()

removeAccount()

findAccount()

getAccounts()

getAccountsMap()

getAccountNumbers()

numberOfAccounts()

Account Types & Status
getSavingsAccounts() / countSavingsAccounts()

getCurrentAccounts() / countCurrentAccounts()

getActiveAccounts() / countActiveAccounts()

getFrozenAccounts() / getClosedAccounts()

getStatuses() / countStatus()

Balance Filtering & Queries
getBalances()

getAccountsAboveBalance()

getAccountsBelowBalance()

getAccountsBetween()

topRichestAccounts()

lowestBalances()

richestAccount()

poorestAccount()

firstFrozenAccount()

Owner Operations
getAccountsByOwner()

firstAccountByOwner()

getOwnerNames()

countAccountsPerOwner()

totalBalancePerOwner()

richestOwner()

ownersSortedByTotalBalance()

Sorting
sortAccountsByBalance()

sortAccountsByOwner()

sortByStatusThenBalance()

sortByOwnerThenBalance()

Grouping, Partitioning & Statistics
groupAccountsByStatus()

groupAccountsByOwner()

groupByAccountType()

richestPerStatus()

totalBalance() / averageBalance()

balanceStatistics()

totalBalancePerStatus() / averageBalancePerStatus()

ownerBalanceStatistics()

partitionByActive() / partitionCountByActive()

Matching Operations
hasFrozenAccounts()

allAccountsActive()

anyAccountAbove()

noneClosedAccounts()

💰 Banking Operations
Deposit
Java
deposit(double amount)
Validates that the account is ACTIVE and the deposit amount is positive.

Withdrawal
Java
withdraw(double amount)
Validates account status (ACTIVE), positive amount, and sufficient balance (accounting for minimumBalance in SavingsAccount and transactionFee in CurrentAccount).

Savings Interest
Java
addInterest()
Calculates interest based on the current balance and interest rate, then deposits it into the account.

Current Account Fees
Total withdrawal deduction is calculated as:

Plaintext
Withdrawal Amount + Transaction Fee
🔐 Validation & Encapsulation
All fields are kept private and validated before assignment:

Account number must be greater than 0

Owner name cannot be null, blank, or shorter than 3 characters

Initial balance cannot be negative

Account status cannot be null (and cannot be changed to the same current status)

Transaction amounts must be greater than 0

Interest rate and transaction fee cannot be negative

Minimum balance must be between 0 and the initial balance

▶️ How to Run
Clone the repository:

Bash
git clone [https://github.com/OmarMattarDev/BankSystem.git](https://github.com/OmarMattarDev/BankSystem.git)
Open the project in IntelliJ IDEA.

Ensure JDK is installed and configured.

Open src/Main.java and run the main method.

🔮 Future Improvements
Adding transfer operations between accounts

Maintaining a transaction history log per account

Persisting data using File I/O or a relational database (MySQL + JDBC)

Using BigDecimal for high-precision financial calculations

Building a REST API backend with Spring Boot

👨‍💻 Author
Omar Mattar

Java Backend Developer in Progress 🚀