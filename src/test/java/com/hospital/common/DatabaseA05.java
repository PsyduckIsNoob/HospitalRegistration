package com.hospital.common;

import static com.hospital.common.DemoDatabase.check;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import com.hospital.patient.Patient;
import com.hospital.patient.PatientService;

public final class DatabaseA05 {
    public static void main(String[] args) throws Exception {
        // 1. 验证连接和三张表样例数据
        Properties badProps = new Properties();
        try (Connection connection = DemoDatabase.open()) {
            check(connection.isValid(3), "连接不可用");
            // 复用已核验的测试实例，避免误连另一端口上的本机服务。
            badProps.setProperty("db.url", connection.getMetaData().getURL());
            badProps.setProperty("db.username", "hospital_a05_invalid_user");
            checkTableCount(connection, "patient", 3);
            checkTableCount(connection, "doctor", 3);
            checkTableCount(connection, "registration", 3);
            DemoDatabase.sampleStart(connection);
            System.out.println("A05 建表及样例检查通过（三张表各有3条样例）。");
        }

        // 2. 业务写入，关闭连接后重连回查，再清理测试记录
        String testName = "M5自测" + (System.currentTimeMillis() % 10000);
        int generatedId;
        try (Connection connection = DemoDatabase.open()) {
            PatientService patientService = new PatientService(connection);
            Patient created = patientService.add(testName, "20");
            generatedId = created.id();
            check(generatedId > 0, "新增患者应生成有效 ID");
            System.out.println("业务写入成功：患者 ID=" + generatedId + "，姓名=" + testName);
        }

        try (Connection reopened = DemoDatabase.open()) {
            PatientService patientService = new PatientService(reopened);
            Patient found = patientService.findById(generatedId)
                    .orElseThrow(() -> new AssertionError("重连后按 ID 未查到测试患者"));
            check(testName.equals(found.name()), "重连回查姓名不一致");
            System.out.println("关闭并重连后回查成功：" + found);

            boolean deleted = patientService.delete(generatedId, true);
            check(deleted, "清理测试记录失败");
            check(patientService.findById(generatedId).isEmpty(), "清理后记录仍存在");
            System.out.println("测试记录已清理，ID=" + generatedId);
        }

        // 3. 错误配置连接：抛出明确异常，且不显示密码
        String fakePassword = "WrongPass_Secret_M5";
        badProps.setProperty("db.password", fakePassword);

        try (Connection ignored = Db.open(badProps)) {
            throw new AssertionError("错误密码不应连接成功");
        } catch (SQLException ex) {
            String message = String.valueOf(ex.getMessage());
            check(message.contains("数据库连接失败"), "异常提示不明确：" + message);
            check(!message.contains(fakePassword), "异常信息不能包含密码");
            System.out.println("错误配置检查通过，提示：" + message);
        }

        System.out.println("A05 全部检查通过。");
    }

    private static void checkTableCount(Connection connection, String table, int expected) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM " + table);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            int count = rs.getInt(1);
            check(count >= expected, table + " 样例数量不足，期望至少 " + expected + "，实际 " + count);
        }
    }
}
