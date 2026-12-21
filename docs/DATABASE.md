# MySQL 字段与初始化规范

最低 MySQL 8.0.16，统一使用 InnoDB、utf8mb4 和带符号 INT 主键。每个 id 都是自增主键，表中字段全部非空。姓名不能用作主键。业务日期采用 DATE，不存时间。

| 表 / 负责人 | 字段及 MySQL 类型 | 约束 | Java 字段 |
|---|---|---|---|
| patient / M1 | id INT | 主键 | int id |
| patient | name VARCHAR(30) | 去首尾空白后 1–30 字符 | String name |
| patient | age INT | 0–150 | int age |
| doctor / M2 | id INT | 主键 | int id |
| doctor | name VARCHAR(30) | 1–30 字符，允许同名 | String name |
| doctor | department VARCHAR(30) | 1–30 字符，科室由此去重 | String department |
| registration / M3 | id INT | 主键 | int id |
| registration | patient_id INT | 外键引用 patient.id，限制删除 | int patientId |
| registration | doctor_id INT | 外键引用 doctor.id，限制删除 | int doctorId |
| registration | visit_date DATE | 办理时校验不能早于今天 | LocalDate visitDate |
| registration | status ENUM | ACTIVE 或 CANCELLED | String status |

组合唯一键为 (patient_id, doctor_id, visit_date)。取消保留原行，再挂号恢复原行。挂号查询使用两条外键联查姓名和科室。表结构以 [patient.sql](../sql/patient.sql)、[doctor.sql](../sql/doctor.sql)、[registration.sql](../sql/registration.sql) 为准。

## 初始化联调库

在工程根目录运行 `mysql --default-character-set=utf8mb4 -u root -p`，也可以使用具有相应权限的本机账号。进入 MySQL 命令行后逐行执行以下命令，SOURCE 是客户端指令。

```sql
SOURCE sql/init.sql
SHOW TABLES;
SOURCE sql/sample.sql
SELECT id, patient_id, doctor_id, visit_date, status FROM registration ORDER BY id;
```

init.sql 选择 hospital_registration_test，按 patient、doctor、registration 顺序建表。sample.sql 只在首次建好的空库导入一次。使用 Workbench 时手动选择同名测试库，按上述顺序逐个执行三份表脚本，最后执行样例。重复建表不会更新旧表结构，字段变更时需由负责人提供迁移说明。

样例含三个患者、三个医生和三条挂号。记导入次日为 D。D 有 1 条有效和 1 条已取消，D+1 无记录，D+2 有 1 条有效。A04、A07 使用原始样例，先运行这两项再做手动增删改。A03 使用患者 3、医生 1 和运行当天。

| 用途 | 库名 | 说明 |
|---|---|---|
| M1 独立 A01 | hospital_m1_a01 | 自动建立简化挂号表，禁止导入组内脚本 |
| 六人联调 | hospital_registration_test | 使用三张完整表，M5 读取本地 db.properties |
| 后续课程演示 | hospital_registration | 拟用名称，另选库后依次执行三份建表 SQL；init.sql 和 sample.sql 固定使用测试库 |

复制 db.properties.example 为 db.properties，填写本地账号密码，禁止提交。使用 M5 的 Db.open() 实现时，联调库和独立 A01 使用两套配置。非默认端口需分别修改 db.url 和 M1_DB_PORT。
