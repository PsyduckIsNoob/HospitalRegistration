# 组内 Java 接口约定

根包为 `com.hospital`。M1 的接口来自已完成代码，其余为供六人确认的初始约定。字段或方法变化先联系调用方，在同一合并请求中更新文档、自测和调用代码。

## 公共规则

- M6 从 `common.Db.open()` 取得 Connection，并通过构造器传给各 Service。用 try-with-resources 关闭连接。DAO 负责关闭 PreparedStatement 和 ResultSet。Service 不关闭传入的连接，不擅自提交调用方的事务。
- 下列四个 Service 的业务方法均声明 `throws SQLException`。参数、格式、过去日期或对象不存在用 IllegalArgumentException。重复操作、状态冲突和历史记录阻止删除用 IllegalStateException。界面显示业务异常消息，对 JDBC 和文件异常给出可操作提示并保留输入。
- 列表无结果返回空 List。按 ID 操作，下拉框显示姓名及 ID。同名可并存。日期用 LocalDate，界面严格按 yyyy-MM-dd 解析，建议使用 DateTimeFormatter.ISO_LOCAL_DATE。
- record 的字段直接用 `id()`、`name()` 等访问。示例方法仅列签名，返回类型和参数与源码一致。
- 骨架中的 UnsupportedOperationException 用来标明未实现的方法。接入时替换对应 TODO，禁止捕获它并伪造成功结果。

## M1 · patient · P01

```java
record Patient(int id, String name, int age)
PatientService(Connection connection)
Patient add(String name, String age)
List<Patient> search(String name)
Optional<Patient> findById(int id)
void update(int id, String name, String age)
boolean delete(int id, boolean confirmed)
```

姓名去首尾空白后为 1–30 个 Unicode 码点。年龄按文本传入，只接受 0–150 的十进制整数。姓名按字面子串匹配，null 或空白查全部，按 ID 升序。删除前由 M6 确认，取消返回 false，删除成功返回 true。任意挂号历史都阻止删除。

## M2 · doctor · D01

```java
record Doctor(int id, String name, String department)
DoctorService(Connection connection)
Doctor add(String name, String department)
List<Doctor> search(String name)
void update(int id, String name, String department)
List<String> getDepartments()
List<Doctor> findByDepartment(String department)
```

姓名与科室均去首尾空白，必填且最多 30 字符。姓名搜索规则同 M1。科室列表从 doctor 去重并升序排列，选择后按科室精确匹配，医生按 ID 升序。M6 切换科室时清除旧医生选择。

## M3 · registration · R01、R02

```java
record Registration(int id, int patientId, int doctorId, LocalDate visitDate, String status)
RegistrationService(Connection connection)
Registration register(int patientId, int doctorId, LocalDate visitDate)
void cancel(int registrationId)
```

状态使用 Registration.ACTIVE 和 Registration.CANCELLED。患者、医生须存在，日期为今天或之后。相同患者、医生、日期已有有效记录时拒绝，已取消则按原 ID 恢复。M6 确认后才调用 cancel，仅允许取消今天及以后的有效记录。取消和恢复按原状态更新并检查影响行数。

## M4 · query · Q01、T01

```java
record RegistrationView(int id, String patientName, String department,
                        String doctorName, LocalDate visitDate, String status)
record DailyStatistics(LocalDate visitDate, long activeCount, long cancelledCount)
RegistrationQueryService(Connection connection)
List<RegistrationView> search(LocalDate visitDate, String status)
List<DailyStatistics> statistics(LocalDate startDate, LocalDate endDate)
```

- id 为挂号 ID。日期为 null 表示不限，状态为 null 或空白表示不限。M6 把“全部”转成 null，“有效”“已取消”转成对应常量。按 visit_date、id 降序。
- 统计要求起止日期非空且起日不晚于止日。按就诊日期升序列出闭区间内的每一天，没有记录的日期补零。状态以查询时为准。
- 最后一行专用于汇总，`visitDate() == null` 时显示“合计”。`totalCount()` 返回两类状态之和。M6 无须再累计合计行。

## M5 · common · 数据库与 T02

```java
public static Connection Db.open() throws SQLException
public static void CsvExporter.write(Path path, List<String[]> rows) throws IOException
```

Db 读取工程根目录 db.properties 的 db.url、db.username、db.password。自测库名和脚本见 [数据库规范](DATABASE.md)。错误信息不得包含密码。

M6 传入当前显示的表头、每日数据及合计行，列顺序为“就诊日期、有效、已取消、合计”。M5 写 UTF-8 CSV，保留行序，正确转义逗号、引号和换行。日期变化后 M6 需禁用导出，重新查询后用 JFileChooser 选择路径，覆盖前确认。

## M6 · ui · 调用示例

```java
try (Connection connection = Db.open()) {
    PatientService service = new PatientService(connection);
    Patient saved = service.add(name.getText(), age.getText());
    // 保存成功，使用 saved.id() 定位新记录，然后刷新档案表和挂号页患者选项。
} catch (IllegalArgumentException | IllegalStateException ex) {
    JOptionPane.showMessageDialog(this, ex.getMessage());
} catch (SQLException ex) {
    JOptionPane.showMessageDialog(this, "数据库操作失败，请检查本地连接和表结构");
}
```

从 MainFrame 启动。PatientPanel、DoctorPanel、RegistrationPanel 当前只提供表单与预览事件。逐个替换 pending 调用并绑定 ActionListener，耗时读写可用 SwingWorker，表格及提示更新在 Swing 事件线程执行。
