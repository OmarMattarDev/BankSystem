
-- =========================================
-- 1. Customers
-- =========================================

CREATE TABLE customers (

    customer_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    first_name VARCHAR(50) NOT NULL,

    last_name VARCHAR(50) NOT NULL,

    email VARCHAR(100) NOT NULL UNIQUE,

    phone VARCHAR(20) NOT NULL UNIQUE,

    address VARCHAR(255),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP

);


-- =========================================
-- 2. Accounts
-- =========================================

CREATE TABLE accounts (

    account_number BIGINT PRIMARY KEY AUTO_INCREMENT,

    customer_id BIGINT NOT NULL,

    account_type ENUM(
        'SAVINGS',
        'CURRENT'
    ) NOT NULL,

    account_status ENUM(
        'ACTIVE',
        'FROZEN',
        'CLOSED'
    ) NOT NULL DEFAULT 'ACTIVE',

    balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_accounts_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT chk_account_balance
        CHECK (balance >= 0)

);


-- =========================================
-- 3. Savings Accounts
-- =========================================

CREATE TABLE savings_accounts (

    account_number BIGINT PRIMARY KEY,

    interest_rate DECIMAL(5,2) NOT NULL DEFAULT 0.00,

    minimum_balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,

    CONSTRAINT fk_savings_account
        FOREIGN KEY (account_number)
        REFERENCES accounts(account_number)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT chk_savings_interest
        CHECK (interest_rate >= 0),

    CONSTRAINT chk_savings_minimum
        CHECK (minimum_balance >= 0)

);


-- =========================================
-- 4. Current Accounts
-- =========================================

CREATE TABLE current_accounts (

    account_number BIGINT PRIMARY KEY,

    transaction_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00,

    CONSTRAINT fk_current_account
        FOREIGN KEY (account_number)
        REFERENCES accounts(account_number)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT chk_current_fee
        CHECK (transaction_fee >= 0)

);


-- =========================================
-- 5. Transfers
-- =========================================


CREATE TABLE transfers (

    transfer_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    from_account BIGINT NOT NULL,

    to_account BIGINT NOT NULL,

    amount DECIMAL(15,2) NOT NULL,

    transfer_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transfer_sender
        FOREIGN KEY (from_account)
        REFERENCES accounts(account_number)
        ON DELETE RESTRICT,

    CONSTRAINT fk_transfer_receiver
        FOREIGN KEY (to_account)
        REFERENCES accounts(account_number)
        ON DELETE RESTRICT,

    CONSTRAINT chk_transfer_amount
        CHECK (amount > 0)

);



-- =========================================
-- 6. Account Transactions
-- =========================================

CREATE TABLE account_transactions (

    transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    account_number BIGINT NOT NULL,

    transfer_id BIGINT NULL,

    transaction_type ENUM(
        'DEPOSIT',
        'WITHDRAWAL',
        'INTEREST',
        'FEE',
        'TRANSFER_IN',
        'TRANSFER_OUT'
    ) NOT NULL,

    amount DECIMAL(15,2) NOT NULL,

    balance_before DECIMAL(15,2) NOT NULL,

    balance_after DECIMAL(15,2) NOT NULL,

    description VARCHAR(255),

    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transaction_account
        FOREIGN KEY (account_number)
        REFERENCES accounts(account_number)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT fk_transaction_transfer
        FOREIGN KEY (transfer_id)
        REFERENCES transfers(transfer_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT chk_transaction_amount
        CHECK (amount > 0),

    CONSTRAINT chk_transaction_balances
        CHECK (
            balance_before >= 0
            AND balance_after >= 0
        )

);
