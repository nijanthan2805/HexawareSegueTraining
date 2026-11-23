-- task 2: stored procedure for subscriber recharge
use telecom_db;

drop procedure if exists sp_recharge;
delimiter //

create procedure sp_recharge(
    in p_subscriber_id int,
    in p_plan_id int,
    in p_amount decimal(10,2),
    out p_new_balance decimal(10,2)
)
begin
    declare v_plan_amount decimal(10,2);
    declare v_validity_days int;
    declare v_subscriber_count int;
    declare v_subscriber_type varchar(20);

    -- rollback the transaction if any sql error occurs
    declare exit handler for sqlexception
    begin
        rollback;
        resignal;
    end;

    set p_new_balance = null;

    -- validate the recharge amount
    if p_amount <= 0 then
        signal sqlstate '45000'
        set message_text = 'recharge amount must be greater than zero';
    end if;

    -- check whether the subscriber exists
    select count(*) into v_subscriber_count
    from subscribers
    where subscriber_id = p_subscriber_id;

    if v_subscriber_count = 0 then
        signal sqlstate '45000'
        set message_text = 'subscriber not found';
    end if;

    -- allow recharge only for prepaid subscribers
    select subscriber_type into v_subscriber_type
    from subscribers
    where subscriber_id = p_subscriber_id;

    if v_subscriber_type <> 'prepaid' then
        signal sqlstate '45000'
        set message_text = 'recharge is allowed only for prepaid subscribers';
    end if;

    -- check whether the selected plan exists and is active
    select count(*) into v_subscriber_count
    from plans
    where plan_id = p_plan_id and is_active = true;

    if v_subscriber_count = 0 then
        signal sqlstate '45000'
        set message_text = 'invalid or inactive plan';
    end if;

    -- get plan amount and validity
    select plan_amount, validity_days
    into v_plan_amount, v_validity_days
    from plans
    where plan_id = p_plan_id;

    -- check whether the recharge amount matches the plan
    if p_amount <> v_plan_amount then
        signal sqlstate '45000'
        set message_text = 'recharge amount does not match the selected plan';
    end if;

    -- update balance and recharge history as one transaction
    start transaction;

    update subscribers
    set balance = balance + p_amount,
        plan_id = p_plan_id,
        validity_end_date = date_add(
            greatest(coalesce(validity_end_date, curdate()), curdate()),
            interval v_validity_days day
        )
    where subscriber_id = p_subscriber_id;

    insert into recharge_history (subscriber_id, plan_id, amount)
    values (p_subscriber_id, p_plan_id, p_amount);

    -- return the updated balance through the out parameter
    select balance into p_new_balance
    from subscribers
    where subscriber_id = p_subscriber_id;

    commit;
end //

delimiter ;

-- call the procedure and display the new balance
set @new_balance = 0;
call sp_recharge(101, 1, 99.00, @new_balance);
select @new_balance as new_balance;
