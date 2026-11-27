-- day 8 - set 1: monthly account statement using cte and window functions

use bank_transfer_db;

-- select the month to display. This example uses the current month.
set @statement_month = date_format(curdate(), '%Y-%m-01');

-- the cte filters the selected month.
-- row_number gives each account's transaction sequence.
-- lag returns the previous transaction's closing balance.
with monthly_statement as (
    select
        transaction_id,
        account_id,
        transaction_date,
        transaction_type,
        amount,
        balance_after,
        description
    from account_transactions
    where transaction_date >= @statement_month
      and transaction_date < date_add(@statement_month, interval 1 month)
)
select
    account_id,
    row_number() over (
        partition by account_id
        order by transaction_date, transaction_id
    ) as transaction_number,
    transaction_date,
    transaction_type,
    amount,
    lag(balance_after) over (
        partition by account_id
        order by transaction_date, transaction_id
    ) as previous_balance,
    balance_after as current_balance,
    description
from monthly_statement
order by account_id, transaction_date, transaction_id;

-- optional: monthly totals for each account using a cte.
with monthly_totals as (
    select
        account_id,
        date_format(transaction_date, '%Y-%m') as statement_month,
        sum(case
                when transaction_type = 'credit' then amount
                else -amount
            end) as net_change,
        count(*) as transaction_count
    from account_transactions
    group by account_id, date_format(transaction_date, '%Y-%m')
)
select
    account_id,
    statement_month,
    transaction_count,
    net_change,
    row_number() over (
        partition by account_id
        order by statement_month
    ) as month_number,
    lag(net_change) over (
        partition by account_id
        order by statement_month
    ) as previous_month_net_change
from monthly_totals
order by account_id, statement_month;