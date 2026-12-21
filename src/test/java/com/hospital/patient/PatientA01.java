package com.hospital.patient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/** 从工程根目录运行。仅在专用测试库建表，测试数据在结束时回滚。 */
public final class PatientA01 {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("M1_DB_PORT", "3306"));
        String user = System.getenv().getOrDefault("M1_DB_USER", "root");
        String password = System.getenv("M1_DB_PASSWORD");
        if (password == null) {
            throw new IllegalArgumentException("请设置自测环境变量 M1_DB_PASSWORD");
        }
        String url = "jdbc:mysql://127.0.0.1:" + port
                + "/hospital_m1_a01?createDatabaseIfNotExist=true&useAffectedRows=true";
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            prepareTables(connection);
            connection.setAutoCommit(false);
            try {
                runCases(connection);
            } finally {
                connection.rollback();
            }
            check(new PatientService(connection).search(null).isEmpty(), "回滚后仍有患者数据");
            System.out.println("A01 通过，测试数据已回滚。");
        }
    }

    private static void prepareTables(Connection connection) throws Exception {
        String patientSql = Files.readString(Path.of("sql", "patient.sql"));
        try (PreparedStatement ps = connection.prepareStatement(patientSql)) {
            ps.execute();
        }
        // 只模拟 M3 的外键和状态，不能用于业务库初始化。
        String fixture = """
                CREATE TABLE IF NOT EXISTS registration (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    patient_id INT NOT NULL,
                    status ENUM('ACTIVE','CANCELLED') NOT NULL,
                    FOREIGN KEY (patient_id) REFERENCES patient(id) ON DELETE RESTRICT
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """;
        try (PreparedStatement ps = connection.prepareStatement(fixture)) {
            ps.execute();
        }
    }

    private static void runCases(Connection connection) throws SQLException {
        PatientService service = new PatientService(connection);
        check(service.search("").isEmpty(), "请使用空的 hospital_m1_a01 专用测试库");

        Patient first = service.add("　林小禾 ", " 0 ");
        Patient second = service.add("林小禾", "150");
        check(first.id() != second.id() && first.id() > 0, "同名患者 ID 应不同");
        System.out.printf("同名患者 ID：%d、%d%n", first.id(), second.id());
        check(first.name().equals("林小禾") && first.age() == 0 && second.age() == 150, "姓名或年龄");
        check(service.search(" 小禾 ").equals(List.of(first, second)), "按姓名查询或排序");
        check(service.search("%").isEmpty() && service.search("_").isEmpty(), "通配符应按字面匹配");
        System.out.println("通过  新增、同名查询、ID 区分、年龄边界 0 和 150");

        service.update(first.id(), "陈晓", "26");
        service.update(first.id(), "陈晓", "26");
        Patient edited = new Patient(first.id(), "陈晓", 26);
        check(service.findById(first.id()).orElseThrow().equals(edited), "修改后回查");
        check(service.search("林小禾").equals(List.of(second)), "同名患者不应被修改");
        check(!service.delete(first.id(), false) && service.findById(first.id()).isPresent(), "取消删除");
        check(service.delete(first.id(), true) && service.findById(first.id()).isEmpty(), "确认删除");
        expectInvalid(() -> service.update(first.id(), "陈晓", "26"));
        expectInvalid(() -> service.delete(first.id(), true));
        System.out.println("通过  按 ID 修改、同值保存、取消与确认删除、拒绝操作已删除患者");

        String maxName = "𠮷".repeat(30);
        Patient boundary = service.add(maxName, "18");
        check(service.findById(boundary.id()).orElseThrow().equals(boundary), "30 个扩展汉字");
        for (String name : new String[]{null, "", " \t　", maxName + "华"}) {
            expectInvalid(() -> service.add(name, "20"));
            expectInvalid(() -> service.update(second.id(), name, "20"));
        }
        for (String age : new String[]{null, "", " ", "abc", "1.5", "-1", "151", "2147483648"}) {
            expectInvalid(() -> service.add("陈晓", age));
            expectInvalid(() -> service.update(second.id(), "陈晓", age));
        }
        check(service.search(null).equals(List.of(second, boundary)), "非法输入不应改变数据库");
        System.out.println("通过  姓名 30 字符、空值与超长、年龄空值与非整数及越界、非法写入回查");

        Patient special = service.add("欧'阳%_宁", "32");
        for (String key : List.of("'", "%", "_", "阳%_")) {
            check(service.search(key).equals(List.of(special)), "字面搜索失败：" + key);
        }
        for (int id : new int[]{0, -1}) {
            expectInvalid(() -> service.findById(id));
            expectInvalid(() -> service.update(id, "陈晓", "22"));
            expectInvalid(() -> service.delete(id, true));
        }
        check(service.search("　 ").equals(List.of(second, boundary, special)), "空白查询或无效 ID 检查失败");
        System.out.println("通过  单引号、百分号、下划线按字面搜索，非正 ID 被拒绝");

        // 绕过 Service 确认 patient.sql 的两条 CHECK 在当前 MySQL 上实际生效。
        checkConstraint(connection, "   ", 20, "chk_patient_name");
        checkConstraint(connection, "陈晓", 151, "chk_patient_age");
        System.out.println("通过  数据库拒绝纯空格姓名和越界年龄");
        checkHistory(connection, service, second, "ACTIVE");
        checkHistory(connection, service, boundary, "CANCELLED");
    }

    private static void checkConstraint(Connection connection, String name, int age,
                                        String constraint) throws SQLException {
        try (var ps = connection.prepareStatement("INSERT INTO patient (name, age) VALUES (?, ?)")) {
            ps.setString(1, name);
            ps.setInt(2, age);
            ps.executeUpdate();
            throw new AssertionError("数据库未执行约束 " + constraint);
        } catch (SQLException ex) {
            if (ex.getErrorCode() != 3819 || !ex.getMessage().contains(constraint)) {
                throw ex;
            }
        }
    }

    private static void checkHistory(Connection connection, PatientService service,
                                     Patient patient, String status) throws SQLException {
        String sql = "INSERT INTO registration (patient_id, status) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, patient.id());
            ps.setString(2, status);
            ps.executeUpdate();
        }
        try {
            service.delete(patient.id(), true);
            throw new AssertionError("有挂号历史却允许删除");
        } catch (IllegalStateException ex) {
            check(ex.getMessage().contains("挂号历史"), "应给出挂号历史提示");
        }
        check(service.findById(patient.id()).orElseThrow().equals(patient), "删除被拒后原档案应保留");
        System.out.println("通过  " + status + " 挂号历史阻止删除，档案仍在");
    }

    @FunctionalInterface
    private interface Action {
        void run() throws SQLException;
    }

    private static void expectInvalid(Action action) throws SQLException {
        try {
            action.run();
            throw new AssertionError("应当拒绝该操作");
        } catch (IllegalArgumentException expected) {
            check(!expected.getMessage().isBlank(), "缺少错误提示");
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
