-- day 8 assignment set 2: bank account balance guard

USE bank_db;

-- 1. add the derived column used to store the latest transaction date.
-- run this only if the column does not already exist.
ALTER TABLE accounts
ADD COLUMN last_txn_date DATE NULL;

-- 2. transaction table.
-- this is the expected structure because no account_transaction table
-- was included in the earlier bank_db schema.
-- if your table already exists, compare its column names before running
-- the triggers below.

CREATE TABLE IF NOT EXISTS account_transaction (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    transaction_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transaction_account
        FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

-- 3. audit table.
CREATE TABLE IF NOT EXISTS account_transaction_audit (
    audit_id INT AUTO_INCREMENT PRIMARY KEY,
    transaction_id INT NOT NULL,
    account_id INT NOT NULL,
    action_type VARCHAR(10) NOT NULL,
    old_transaction_type VARCHAR(20),
    new_transaction_type VARCHAR(20),
    old_amount DECIMAL(10,2),
    new_amount DECIMAL(10,2),
    old_transaction_date DATETIME,
    new_transaction_date DATETIME,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

DELIMITER $$

-- 4. audit a newly inserted transaction.
CREATE TRIGGER trg_transaction_after_insert
AFTER INSERT ON account_transaction
FOR EACH ROW
BEGIN
    INSERT INTO account_transaction_audit (
        transaction_id, account_id, action_type,
        new_transaction_type, new_amount, new_transaction_date
    )
    VALUES (
        NEW.transaction_id, NEW.account_id, 'INSERT',
        NEW.transaction_type, NEW.amount, NEW.transaction_date
    );

    -- maintain the latest transaction date in accounts.
    UPDATE accounts
    SET last_txn_date = (
        SELECT MAX(DATE(transaction_date))
        FROM account_transaction
        WHERE account_id = NEW.account_id
    )
    WHERE account_id = NEW.account_id;
END$$

-- 5. audit an updated transaction.
CREATE TRIGGER trg_transaction_after_update
AFTER UPDATE ON account_transaction
FOR EACH ROW
BEGIN
    INSERT INTO account_transaction_audit (
        transaction_id, account_id, action_type,
        old_transaction_type, new_transaction_type,
        old_amount, new_amount,
        old_transaction_date, new_transaction_date
    )
    VALUES (
        NEW.transaction_id, NEW.account_id, 'UPDATE',
        OLD.transaction_type, NEW.transaction_type,
        OLD.amount, NEW.amount,
        OLD.transaction_date, NEW.transaction_date
    );

    -- recalculate the old account if the transaction was moved.
    UPDATE accounts
    SET last_txn_date = (
        SELECT MAX(DATE(transaction_date))
        FROM account_transaction
        WHERE account_id = OLD.account_id
    )
    WHERE account_id = OLD.account_id;

    -- recalculate the new account.
    UPDATE accounts
    SET last_txn_date = (
        SELECT MAX(DATE(transaction_date))
        FROM account_transaction
        WHERE account_id = NEW.account_id
    )
    WHERE account_id = NEW.account_id;
END$$

-- 6. audit a deleted transaction.
CREATE TRIGGER trg_transaction_after_delete
AFTER DELETE ON account_transaction
FOR EACH ROW
BEGIN
    INSERT INTO account_transaction_audit (
        transaction_id, account_id, action_type,
        old_transaction_type, old_amount, old_transaction_date
    )
    VALUES (
        OLD.transaction_id, OLD.account_id, 'DELETE',
        OLD.transaction_type, OLD.amount, OLD.transaction_date
    );

    -- recalculate the latest date after deletion.
    UPDATE accounts
    SET last_txn_date = (
        SELECT MAX(DATE(transaction_date))
        FROM account_transaction
        WHERE account_id = OLD.account_id
    )
    WHERE account_id = OLD.account_id;
END$$

-- 7. prevent a savings account from having a negative balance.
CREATE TRIGGER trg_accounts_before_update
BEFORE UPDATE ON accounts
FOR EACH ROW
BEGIN
    IF NEW.account_type = 'savings' AND NEW.balance < 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Savings account balance cannot be negative';
    END IF;
END$$

DELIMITER ;

-- end of triggers.sql
