
-- =========================================
-- Customers
-- =========================================

SELECT * FROM customers;

SELECT *
FROM customers
WHERE customer_id = 1;


-- =========================================
-- Accounts
-- =========================================

SELECT * FROM accounts;

SELECT *
FROM accounts
WHERE account_number = 1;

SELECT *
FROM accounts
WHERE customer_id = 1;

SELECT *
FROM accounts
WHERE account_status = 'ACTIVE';


-- =========================================
-- Savings Accounts
-- =========================================

SELECT
    a.account_number,
    a.balance,
    a.account_status,
    s.interest_rate,
    s.minimum_balance
FROM accounts a
JOIN savings_accounts s
    ON a.account_number = s.account_number;


-- =========================================
-- Current Accounts
-- =========================================

SELECT
    a.account_number,
    a.balance,
    a.account_status,
    c.transaction_fee
FROM accounts a
JOIN current_accounts c
    ON a.account_number = c.account_number;


-- =========================================
-- Transactions
-- =========================================

SELECT *
FROM account_transactions
WHERE account_number = 1
ORDER BY transaction_date DESC;


-- =========================================
-- Transfers
-- =========================================

SELECT *
FROM transfers
ORDER BY transfer_date DESC;


-- =========================================
-- Statistics
-- =========================================

SELECT COUNT(*) AS total_customers
FROM customers;

SELECT COUNT(*) AS total_accounts
FROM accounts;

SELECT SUM(balance) AS total_balance
FROM accounts;

SELECT AVG(balance) AS average_balance
FROM accounts;

SELECT account_type, COUNT(*) AS total_accounts
FROM accounts
GROUP BY account_type;

SELECT account_status, COUNT(*) AS total_accounts
FROM accounts
GROUP BY account_status;


-- =========================================
-- Customer Account Details
-- =========================================

SELECT
    c.customer_id,
    c.first_name,
    c.last_name,
    a.account_number,
    a.account_type,
    a.account_status,
    a.balance
FROM customers c
JOIN accounts a
    ON c.customer_id = a.customer_id;
