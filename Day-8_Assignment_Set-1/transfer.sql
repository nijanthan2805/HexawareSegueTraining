-- day 8 - set 1: bank funds transfer

create database if not exists bank_transfer_db;
use bank_transfer_db;

-- use innodb because it supports transactions, savepoints and row locking.
drop table if exists account_transactions;
drop table if exists bank_accounts;

create table bank_accounts (
    account_id int primary key,
    account_holder varchar(50) not null,
    balance decimal(12,2) not null,
    account_status varchar(20) not null,
    constraint chk_account_balance check (balance >= 0),
    constraint chk_account_status check (account_status in ('active', 'inactive'))
) engine = innodb;

create table account_transactions (
    transaction_id int primary key auto_increment,
    account_id int not null,
    transaction_type varchar(20) not null,
    amount decimal(12,2) not null,
    balance_after decimal(12,2) not null,
    transaction_date timestamp default current_timestamp,
    description varchar(100),
    constraint fk_transaction_account
        foreign key (account_id) references bank_accounts(account_id),
    constraint chk_transaction_type
        check (transaction_type in ('credit', 'debit', 'fee')),
    constraint chk_transaction_amount check (amount > 0)
) engine = innodb;

insert into bank_accounts values
(101, 'arun', 10000.00, 'active'),
(102, 'priya', 5000.00, 'active'),
(103, 'kumar', 3000.00, 'inactive');

-- procedure: validates both accounts and transfers money as one transaction.
drop procedure if exists transfer_funds;

delimiter //

create procedure transfer_funds(
    in p_from_account int,
    in p_to_account int,
    in p_amount decimal(12,2)
)
begin
    declare v_sender_balance decimal(12,2);
    declare v_sender_status varchar(20);
    declare v_receiver_status varchar(20);

    declare exit handler for sqlexception
    begin
        rollback;
        resignal;
    end;

    declare exit handler for not found
    begin
        rollback;
        signal sqlstate '45000'
            set message_text = 'sender or receiver account not found';
    end;

    start transaction;

    if p_amount is null or p_amount <= 0
       or p_from_account = p_to_account then
        signal sqlstate '45000'
            set message_text = 'invalid transfer details';
    end if;

    select balance, account_status
    into v_sender_balance, v_sender_status
    from bank_accounts
    where account_id = p_from_account
    for update;

    select account_status
    into v_receiver_status
    from bank_accounts
    where account_id = p_to_account
    for update;

    if v_sender_status <> 'active' or v_receiver_status <> 'active' then
        signal sqlstate '45000'
            set message_text = 'both accounts must be active';
    end if;

    if v_sender_balance < p_amount then
        signal sqlstate '45000'
            set message_text = 'insufficient balance';
    end if;

    update bank_accounts
    set balance = balance - p_amount
    where account_id = p_from_account;

    insert into account_transactions
        (account_id, transaction_type, amount, balance_after, description)
    select account_id, 'debit', p_amount, balance, 'fund transfer'
    from bank_accounts
    where account_id = p_from_account;

    update bank_accounts
    set balance = balance + p_amount
    where account_id = p_to_account;

    insert into account_transactions
        (account_id, transaction_type, amount, balance_after, description)
    select account_id, 'credit', p_amount, balance, 'fund transfer'
    from bank_accounts
    where account_id = p_to_account;

    commit;
end //

delimiter ;

-- task 1: successful transfer.
call transfer_funds(101, 102, 2000.00);

-- verify task 1: expected balances are arun = 8000 and priya = 7000.
select * from bank_accounts order by account_id;
select * from account_transactions order by transaction_id;

-- task 2: deliberate failure after the debit.
-- the handler rolls back the debit when the deliberate error is raised.
drop procedure if exists demo_rollback;

delimiter //

create procedure demo_rollback()
begin
    declare exit handler for sqlexception
    begin
        rollback;
        resignal;
    end;

    start transaction;

    update bank_accounts
    set balance = balance - 500
    where account_id = 101;

    -- deliberate failure after debit; handler must roll back the debit.
    signal sqlstate '45000'
        set message_text = 'deliberate failure after debit';

    -- these statements are not reached.
    update bank_accounts
    set balance = balance + 500
    where account_id = 102;

    commit;
end //

delimiter ;

-- run this call separately. It is expected to return the deliberate error.
-- after the error, run the verification query below.
call demo_rollback();

-- rollback evidence: arun should still have 8000 and priya 7000.
select account_id, account_holder, balance
from bank_accounts
where account_id in (101, 102)
order by account_id;

-- task 3: savepoint - keep the transfer but undo only the fee posting.
-- run this block as a single session, statement by statement.
start transaction;

update bank_accounts
set balance = balance - 1000.00
where account_id = 101
  and account_status = 'active'
  and balance >= 1000.00;

update bank_accounts
set balance = balance + 1000.00
where account_id = 102
  and account_status = 'active';

-- record the transfer entries.
insert into account_transactions
    (account_id, transaction_type, amount, balance_after, description)
select account_id, 'debit', 1000.00, balance, 'savepoint demo transfer'
from bank_accounts
where account_id = 101;

insert into account_transactions
    (account_id, transaction_type, amount, balance_after, description)
select account_id, 'credit', 1000.00, balance, 'savepoint demo transfer'
from bank_accounts
where account_id = 102;

-- create a savepoint after the transfer is completed.
savepoint after_transfer;

-- fee posting step: deduct a fee from arun and record it.
update bank_accounts
set balance = balance - 25.00
where account_id = 101
  and balance >= 25.00;

insert into account_transactions
    (account_id, transaction_type, amount, balance_after, description)
select account_id, 'fee', 25.00, balance, 'transfer fee'
from bank_accounts
where account_id = 101;

-- undo only the fee step. The 1000 transfer remains in this transaction.
rollback to savepoint after_transfer;
release savepoint after_transfer;

commit;

-- verify: transfer remains; fee deduction and fee record are undone.
select * from bank_accounts order by account_id;
select * from account_transactions order by transaction_id;

-- useful validation examples (run one at a time; each invalid call should return an error):
-- call transfer_funds(101, 102, 50000.00); -- insufficient balance
-- call transfer_funds(103, 102, 500.00);  -- inactive sender
-- call transfer_funds(101, 999, 500.00);  -- receiver not found
-- call transfer_funds(101, 101, 500.00);  -- same sender and receiver