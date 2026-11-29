
-- Accounts

CREATE INDEX idx_accounts_status
ON accounts(account_status);

CREATE INDEX idx_accounts_type
ON accounts(account_type);


-- Account Transactions

CREATE INDEX idx_transactions_account_date
ON account_transactions(account_number, transaction_date);

CREATE INDEX idx_transactions_type
ON account_transactions(transaction_type);


-- Transfers

CREATE INDEX idx_transfers_date
ON transfers(transfer_date);
