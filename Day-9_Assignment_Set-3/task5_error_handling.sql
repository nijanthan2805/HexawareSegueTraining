-- task 5: demonstrate sqlexception handler and signal
use telecom_db;

drop procedure if exists sp_demo_error;
delimiter //

create procedure sp_demo_error()
begin
    -- handle an sql exception raised inside this procedure
    declare exit handler for sqlexception
    begin
        select 'an sql error was handled' as message;
    end;

    -- raise a custom error using signal
    signal sqlstate '45000'
    set message_text = 'demo error raised using signal';
end //

delimiter ;

-- call the procedure to test the handler
call sp_demo_error();
