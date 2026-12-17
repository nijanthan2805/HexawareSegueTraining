create database if not exists bank_transfer_db;
use bank_transfer_db;

drop procedure if exists transfer_funds;

create table if not exists accounts (
    account_id int primary key,
    account_holder varchar(100) not null,
    balance decimal(15,2) not null,
    constraint chk_balance_nonnegative check (balance >= 0)
);

insert into accounts (account_id, account_holder, balance) values
(101, 'arun kumar', 10000.00),
(102, 'priya sharma', 5000.00),
(103, 'karthik raj', 7500.00)
on duplicate key update
    account_holder = values(account_holder);

delimiter //

create procedure transfer_funds(
    in p_from_account int,
    in p_to_account int,
    in p_amount decimal(15,2)
)
begin
    declare v_from_balance decimal(15,2);

    declare exit handler for sqlexception
    begin
        rollback;
        resignal;
    end;

    if p_amount <= 0 then
        signal sqlstate '45000'
            set message_text = 'Transfer amount must be greater than zero';
    end if;

    if p_from_account = p_to_account then
        signal sqlstate '45000'
            set message_text = 'Source and destination accounts must be different';
    end if;

    start transaction;

    select balance into v_from_balance
    from accounts
    where account_id = p_from_account
    for update;

    if v_from_balance is null then
        signal sqlstate '45000'
            set message_text = 'Source account not found';
    end if;

    if v_from_balance < p_amount then
        signal sqlstate '45000'
            set message_text = 'Insufficient balance';
    end if;

    update accounts
    set balance = balance - p_amount
    where account_id = p_from_account;

    update accounts
    set balance = balance + p_amount
    where account_id = p_to_account;

    if row_count() = 0 then
        signal sqlstate '45000'
            set message_text = 'Destination account not found';
    end if;

    commit;
end //

delimiter ;

select * from accounts order by account_id;
