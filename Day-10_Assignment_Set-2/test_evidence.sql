-- day 8 assignment set 2: test evidence

USE bank_db;

-- test 1: insert a transaction.
-- replace 1 with an existing account_id.
INSERT INTO account_transaction
    (account_id, transaction_type, amount, transaction_date)
VALUES
    (1, 'deposit', 500.00, NOW());

SELECT *
FROM account_transaction_audit
ORDER BY audit_id DESC
LIMIT 1;

-- test 2: update a transaction.
-- this updates the latest transaction inserted above.
UPDATE account_transaction
SET amount = 650.00
WHERE transaction_id = (
    SELECT transaction_id
    FROM (
        SELECT MAX(transaction_id) AS transaction_id
        FROM account_transaction
    ) AS latest_transaction
);

SELECT *
FROM account_transaction_audit
ORDER BY audit_id DESC
LIMIT 1;

-- test 3: delete a transaction.
-- this deletes the latest transaction inserted above.
DELETE FROM account_transaction
WHERE transaction_id = (
    SELECT transaction_id
    FROM (
        SELECT MAX(transaction_id) AS transaction_id
        FROM account_transaction
    ) AS latest_transaction
);

SELECT *
FROM account_transaction_audit
ORDER BY audit_id DESC
LIMIT 1;

-- test 4: check the derived last_txn_date column.
SELECT account_id, last_txn_date
FROM accounts
ORDER BY account_id;

-- test 5: check that a savings account cannot become negative.
-- replace 1 with an existing savings account_id.
-- this statement is expected to return an error from the trigger.
UPDATE accounts
SET balance = -100.00
WHERE account_id = 1;

-- test 6: batch update of five savings accounts.
-- requirement: at least five savings accounts must exist.
-- this statement is expected to fail because one row is set to -1.
-- the other four changes in this same statement are also rolled back.
-- run the START TRANSACTION and UPDATE statements, then run ROLLBACK
-- after the expected error.

START TRANSACTION;

-- remember the five account ids and their balances before the test.
SELECT account_id, balance
FROM accounts
WHERE account_type = 'savings'
ORDER BY account_id
LIMIT 5;

-- set the first savings account to a negative balance and add 10
-- to the other four accounts.
UPDATE accounts
SET balance = CASE
    WHEN account_id = (
        SELECT account_id
        FROM (
            SELECT account_id
            FROM accounts
            WHERE account_type = 'savings'
            ORDER BY account_id
            LIMIT 1
        ) AS first_savings
    )
    THEN -1.00
    ELSE balance + 10.00
END
WHERE account_id IN (
    SELECT account_id
    FROM (
        SELECT account_id
        FROM accounts
        WHERE account_type = 'savings'
        ORDER BY account_id
        LIMIT 5
    ) AS five_savings_accounts
);

-- after the expected error, execute this manually.
ROLLBACK;

-- verify that the five balances are unchanged after rollback.
SELECT account_id, balance
FROM accounts
WHERE account_type = 'savings'
ORDER BY account_id
LIMIT 5;

-- test 7: verify audit history.
SELECT *
FROM account_transaction_audit
ORDER BY audit_id;

-- test 8: verify the latest transaction date.
SELECT
    a.account_id,
    a.last_txn_date,
    MAX(DATE(t.transaction_date)) AS calculated_last_txn_date
FROM accounts a
LEFT JOIN account_transaction t
    ON a.account_id = t.account_id
GROUP BY a.account_id, a.last_txn_date
ORDER BY a.account_id;

-- end of test_evidence.sql
