-- task 1: create views
use telecom_db;

-- show only prepaid subscribers
-- phone number, email and address are hidden as sensitive columns
create or replace view vw_prepaid_subscribers as
select
    subscriber_id,
    subscriber_name,
    balance,
    plan_id,
    validity_end_date
from subscribers
where subscriber_type = 'prepaid';

-- show recharge count, total amount and latest recharge date
-- postpaid subscribers are excluded from this summary
create or replace view vw_recharge_summary as
select
    s.subscriber_id,
    s.subscriber_name,
    count(r.recharge_id) as total_recharges,
    coalesce(sum(r.amount), 0) as total_recharge_amount,
    max(r.recharge_date) as last_recharge_date
from subscribers s
left join recharge_history r
    on s.subscriber_id = r.subscriber_id
where s.subscriber_type = 'prepaid'
group by s.subscriber_id, s.subscriber_name;

-- display the view results
select * from vw_prepaid_subscribers;
select * from vw_recharge_summary;
