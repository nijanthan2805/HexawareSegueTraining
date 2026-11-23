-- task 4: cursor notification and insert-select comparison
use telecom_db;

drop procedure if exists sp_notify_low_balance_cursor;
delimiter //

create procedure sp_notify_low_balance_cursor()
begin
    declare v_done boolean default false;
    declare v_subscriber_id int;

    -- cursor selects prepaid subscribers with balance below 50
    declare subscriber_cursor cursor for
        select subscriber_id
        from subscribers
        where subscriber_type = 'prepaid'
          and balance < 50;

    -- not found handler stops the loop when no rows remain
    declare continue handler for not found
        set v_done = true;

    open subscriber_cursor;

    read_loop: loop
        fetch subscriber_cursor into v_subscriber_id;

        if v_done then
            leave read_loop;
        end if;

        -- insert one notification for the current subscriber
        insert into notifications (subscriber_id, message)
        values (v_subscriber_id, 'your prepaid balance is below 50');
    end loop;

    close subscriber_cursor;
end //

delimiter ;

-- measure cursor execution time
delete from notifications;

set @start_time = now(6);
call sp_notify_low_balance_cursor();
set @cursor_time = timestampdiff(microsecond, @start_time, now(6));

select count(*) as cursor_notifications
from notifications;

-- measure insert-select execution time for the same condition
delete from notifications;

set @start_time = now(6);

insert into notifications (subscriber_id, message)
select subscriber_id, 'your prepaid balance is below 50'
from subscribers
where subscriber_type = 'prepaid'
  and balance < 50;

set @insert_select_time = timestampdiff(microsecond, @start_time, now(6));

select count(*) as insert_select_notifications
from notifications;

-- compare both execution times in microseconds
select
    @cursor_time as cursor_time_microseconds,
    @insert_select_time as insert_select_time_microseconds;

-- insert-select is usually simpler and faster for a set of rows
-- actual timing depends on data size and system performance
