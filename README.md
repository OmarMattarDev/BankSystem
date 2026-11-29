# 🏦 Bank System – JDBC Project

A console-based Banking Management System developed using **Java, JDBC, and MySQL**. The project demonstrates how to build a structured database-driven application using Object-Oriented Programming and a layered architecture.

The system supports customer management, bank account operations, money transfers, transaction tracking, and financial reports.

---

## ✨ Features

### 👤 Customer Management
- Register new customers.
- Retrieve customers by ID, email, or phone number.
- View all registered customers.
- Update customer information.
- Delete customer records.

### 💳 Account Management
- Open and manage different types of bank accounts.
- Retrieve accounts by account number or customer ID.
- View accounts based on their status.
- Activate, freeze, and close accounts.
- Track account balances.

### 💰 Savings Accounts
- Create savings accounts.
- Configure interest rates and minimum balance requirements.
- Calculate interest based on account balance and interest rate.
- Apply interest to eligible accounts.

### 🏧 Current Accounts
- Create current accounts.
- Configure transaction fees.
- Charge transaction fees.

### 🔄 Money Transfers
- Transfer funds between accounts.
- Retrieve transfer details.
- View transfers by sender or receiver account.
- Track transfer records.

### 📜 Transaction Management
- Retrieve transactions by ID.
- View transactions associated with an account.
- Filter transactions by transaction type.
- Retrieve transactions related to a specific transfer.

### 📊 Reports & Statistics
- Account statistics by status and account type.
- Total and average account balances.
- Top accounts by balance.
- Customer account statistics.
- Customers without accounts.
- Transaction statistics by type.
- Total transaction amounts by type.
- Largest transactions and transfers.
- Total transferred amounts.
- Sent and received amounts per account.

---

## 🏗️ Project Architecture

The project follows a layered architecture to separate responsibilities and make the application easier to maintain and extend.

| Layer | Responsibility |
|---|---|
| `application` | Application entry point and execution. |
| `config` | Database connection configuration. |
| `model` | Represents the application's entities and enums. |
| `dao` | Handles database operations using JDBC. |
| `service` | Contains business logic and coordinates DAO operations. |
| `workflow` | Coordinates multi-step banking operations. |
| `report` | Generates banking reports and statistics. |

### 📁 Project Structure

```text
BankSystem/
│
├── BankSystemDB/
│   ├── basic_queries.sql
│   ├── database_setup.sql
│   ├── indexes.sql
│   └── tables.sql
│
├── src/
│   ├── com/
│   │   └── banksystem/
│   │       ├── application/
│   │       │   └── Main.java
│   │       │
│   │       ├── config/
│   │       │   └── DatabaseConnection.java
│   │       │
│   │       ├── dao/
│   │       │   ├── AccountDAO.java
│   │       │   ├── AccountTransactionDAO.java
│   │       │   ├── CurrentAccountDAO.java
│   │       │   ├── CustomerDAO.java
│   │       │   ├── SavingsAccountDAO.java
│   │       │   └── TransferDAO.java
│   │       │
│   │       ├── model/
│   │       │   ├── enums/
│   │       │   │   ├── AccountStatus.java
│   │       │   │   ├── AccountType.java
│   │       │   │   └── TransactionType.java
│   │       │   │
│   │       │   ├── Account.java
│   │       │   ├── AccountTransaction.java
│   │       │   ├── CurrentAccount.java
│   │      