# 🏦 Bank System – JDBC Project

A console-based Banking Management System developed using **Java, JDBC, and MySQL**. The project demonstrates how to build a structured database-driven application using Object-Oriented Programming and a layered architecture.

The system supports customer management, bank account operations, deposits and withdrawals, money transfers, transaction tracking, and financial reports.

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
- Deposit and withdraw funds with account-specific rules (minimum balance checks for savings accounts and automatic transaction fee deductions for current accounts).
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
- Filter transactions by transaction type (`DEPOSIT`, `WITHDRAWAL`, `INTEREST`, `FEE`, `TRANSFER_IN`, `TRANSFER_OUT`).
- Retrieve transactions related to a specific transfer.

### 📊 Reports & Statistics
- Account statistics by status and account type.
- Total and average account balances.
- Top accounts by balance.
- Customer account statistics and total balance per customer.
- Customers without accounts and customers with most accounts.
- Transaction statistics by type.
- Total transaction amounts by type.
- Transactions above a specific threshold.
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
| `service` | Contains business logic, centralized transaction management (`BaseService`), and coordinates DAO operations. |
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
│   │       │   ├── Customer.java
│   │       │   ├── SavingsAccount.java
│   │       │   └── Transfer.java
│   │       │
│   │       ├── report/
│   │       │   ├── AccountReport.java
│   │       │   ├── CustomerReport.java
│   │       │   ├── TransactionReport.java
│   │       │   └── TransferReport.java
│   │       │
│   │       ├── service/
│   │       │   ├── AccountService.java
│   │       │   ├── AccountTransactionService.java
│   │       │   ├── BaseService.java
│   │       │   ├── CurrentAccountService.java
│   │       │   ├── CustomerService.java
│   │       │   ├── SavingsAccountService.java
│   │       │   └── TransferService.java
│   │       │
│   │       └── workflow/
│   │           ├── AccountOpeningWorkflow.java
│   │           └── PeriodicBankingWorkflow.java
│   │
│   └── config/
│       └── database.properties.example
│
├── .gitignore
└── README.md
```

---

## 🗄️ Database Design

The project uses **MySQL** as its relational database.

The database contains the following tables:

| Table | Description |
|---|---|
| `customers` | Stores customer information. |
| `accounts` | Stores common account information and balances. |
| `savings_accounts` | Stores savings account-specific information. |
| `current_accounts` | Stores current account-specific information. |
| `transfers` | Stores money transfer records. |
| `account_transactions` | Stores account transaction history. |

### Database Scripts

The `BankSystemDB` directory contains:

- `database_setup.sql` – Creates the database.
- `tables.sql` – Creates the database tables and relationships.
- `basic_queries.sql` – Contains useful SQL queries for retrieving and analyzing data.
- `indexes.sql` – Creates indexes to improve query performance.

---

## 🛠️ Technologies Used

- **Java** – Core application development.
- **JDBC** – Database connectivity and SQL execution.
- **MySQL** – Relational database management.
- **Object-Oriented Programming (OOP)** – Application design and organization.
- **Collections Framework** – Managing and processing application data.
- **Lambda Expressions** – Functional-style programming.
- **Stream API** – Filtering, mapping, and processing collections.
- **Git & GitHub** – Version control and project management.

---

## ⚙️ Setup & Installation

### 1. Clone the Repository

```bash
git clone -b jdbc-rebuild https://github.com/OmarMattarDev/BankSystem.git
```

### 2. Create the Database

1. Open MySQL Workbench or your preferred MySQL client.
2. Execute `database_setup.sql`.
3. Execute `tables.sql`.
4. Optionally execute `indexes.sql` and `basic_queries.sql`.

### 3. Configure Database Connection

The project uses a properties file to configure the database connection.

1. Locate `src/config/database.properties.example`.
2. Create a copy named `database.properties`.
3. Update the database connection details:

```properties
db.url=jdbc:mysql://localhost:3306/BankSystemDB
db.username=YOUR_USERNAME
db.password=YOUR_PASSWORD
```

**Important:** The actual `database.properties` file contains private database credentials and should never be committed to GitHub.

### 4. Add MySQL JDBC Driver

Make sure the **MySQL Connector/J** driver is added to the project's classpath.

### 5. Run the Application

Run the `Main.java` class located in:

```text
src/com/banksystem/application/Main.java
```

---

## 🧠 Design & Implementation

The project applies several software design and programming concepts:

- Separation of concerns through a layered architecture.
- Encapsulation, inheritance, and polymorphism through Object-Oriented Programming.
- DAO pattern for separating database access from business logic.
- Service layer with a shared `BaseService` for centralized JDBC transaction management and validation.
- Workflow classes for coordinating multi-step processes.
- Reusable reporting classes for generating statistics.
- JDBC transactions for coordinating database operations.
- Collections, Lambda Expressions, and Stream API for data processing.

---

## 🚀 Future Improvements

- Improve periodic interest and transaction-fee processing with execution tracking.
- Add automated unit and integration tests.
- Introduce a graphical user interface or REST API.
- Expand account and transaction management capabilities.

---

## 👨‍💻 Author

**Omar Mattar**

Computer Science Student | Java Backend Developer

- GitHub: [OmarMattarDev](https://github.com/OmarMattarDev)
- Repository: [BankSystem (jdbc-rebuild)](https://github.com/OmarMattarDev/BankSystem/tree/jdbc-rebuild)

---

⭐ If you find this project useful, feel free to explore the repository!