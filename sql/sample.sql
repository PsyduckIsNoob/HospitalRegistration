-- M5 仅在全新的联调测试库执行一次。均为虚构数据，中间一天没有记录。
USE hospital_registration_test;
START TRANSACTION;
INSERT INTO patient (id, name, age) VALUES (1, '林小禾', 20), (2, '林小禾', 35), (3, '周宁', 42);
INSERT INTO doctor (id, name, department) VALUES
    (1, '沈知行', '内科'), (2, '沈知行', '内科'), (3, '苏晴', '外科');
INSERT INTO registration (id, patient_id, doctor_id, visit_date, status) VALUES
    (1, 1, 1, CURRENT_DATE + INTERVAL 1 DAY, 'ACTIVE'),
    (2, 2, 2, CURRENT_DATE + INTERVAL 1 DAY, 'CANCELLED'),
    (3, 2, 3, CURRENT_DATE + INTERVAL 3 DAY, 'ACTIVE');
COMMIT;
