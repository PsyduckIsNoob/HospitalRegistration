-- M5 在工程根目录启动 mysql 客户端，再输入 SOURCE sql/init.sql
-- 仅初始化联调测试库的结构，不清空已有表。首次演示另行导入 sample.sql。
CREATE DATABASE IF NOT EXISTS hospital_registration_test CHARACTER SET utf8mb4;
USE hospital_registration_test;
SOURCE sql/patient.sql
SOURCE sql/doctor.sql
SOURCE sql/registration.sql
