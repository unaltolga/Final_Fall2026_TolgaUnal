-- 1. Run this file first in MySQL Workbench:
create database if not exists college_registration;
use college_registration;
create table if not exists registrations(
registration_id int not null auto_increment,
student_id varchar(20) not null,
student_name varchar(100) not null,
course_code varchar(20) not null,
course_name varchar(100) not null,
semester varchar(20) not null,
registration_date date not null,
primary key(registration_id)
);
-- 2. After pressing Register Student in the application, check the table:
select * from registrations;
