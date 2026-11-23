-- task 3: function to calculate remaining validity days
use telecom_db;

drop function if exists fn_validity_days_left;
delimiter //

create function fn_validity_days_left(p_subscriber_id int)
returns int
reads sql data
begin
    declare v_end_date date;

    -- get the validity end date for the given subscriber
    select max(validity_end_date)
    into v_end_date
    from subscribers
    where subscriber_id = p_subscriber_id;

    -- return zero if no validity date is available
    if v_end_date is null then
        return 0;
    end if;

    -- calculate remaining days; do not return a negative value
    return greatest(datediff(v_end_date, curdate()), 0);
end //

delimiter ;

-- use the function in a select query
select
    subscriber_id,
    subscriber_name,
    fn_validity_days_left(subscriber_id) as validity_days_left
from subscribers;
