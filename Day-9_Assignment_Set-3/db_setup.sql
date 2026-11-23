-- telecom low-balance follow-up
-- database setup: create all required tables and sample records

create database if not exists telecom_db;
use telecom_db;

-- store available recharge plans
create table if not exists plans (
    plan_id int primary key,
    plan_name varchar(50),
    plan_amount decimal(10,2),
    validity_days int,
    is_active boolean
);

-- store prepaid and postpaid subscriber details
create table if not exists subscribers (
    subscriber_id int primary key,
    subscriber_name varchar(50),
    phone_number varchar(15),
    email varchar(100),
    address varchar(150),
    subscriber_type varchar(20),
    balance decimal(10,2),
    plan_id int,
    validity_end_date date,
    foreign key (plan_id) references plans(plan_id)
);

-- store every successful recharge
create table if not exists recharge_history (
    recharge_id int auto_increment primary key,
    subscriber_id int,
    plan_id int,
    amount decimal(10,2),
    recharge_date datetime default current_timestamp,
    foreign key (subscriber_id) references subscribers(subscriber_id),
    foreign key (plan_id) references plans(plan_id)
);

-- store low-balance notification messages
create table if not exists notifications (
    notification_id int auto_increment primary key,
    subscriber_id int,
    message varchar(200),
    created_at datetime default current_timestamp,
    status varchar(20) default 'pending',
    foreign key (subscriber_id) references subscribers(subscriber_id)
);

-- insert sample recharge plans
insert into plans values
(1, 'basic', 99.00, 28, true),
(2, 'standard', 199.00, 56, true),
(3, 'premium', 299.00, 84, true),
(4, 'old plan', 49.00, 14, false)
on duplicate key update
    plan_name = values(plan_name),
    plan_amount = values(plan_amount),
    validity_days = values(validity_days),
    is_active = values(is_active);

-- insert sample prepaid and postpaid subscribers
insert into subscribers values
(101, 'arun', '9000000001', 'arun@mail.com', 'chennai', 'prepaid', 30.00, 1, date_add(curdate(), interval 10 day)),
(102, 'priya', '9000000002', 'priya@mail.com', 'chennai', 'prepaid', 100.00, 2, date_add(curdate(), interval 25 day)),
(103, 'kumar', '9000000003', 'kumar@mail.com', 'madurai', 'postpaid', 20.00, 1, date_add(curdate(), interval 5 day)),
(104, 'divya', '9000000004', 'divya@mail.com', 'coimbatore', 'prepaid', 45.00, 3, date_add(curdate(), interval 3 day)),
(105, 'rahul', '9000000005', 'rahul@mail.com', 'chennai', 'prepaid', 75.00, 1, date_add(curdate(), interval -2 day))
on duplicate key update
    subscriber_name = values(subscriber_name),
    phone_number = values(phone_number),
    email = values(email),
    address = values(address),
    subscriber_type = values(subscriber_type),
    balance = values(balance),
    plan_id = values(plan_id),
    validity_end_date = values(validity_end_date);

-- check the inserted sample data
select * from plans;
select * from subscribers;
