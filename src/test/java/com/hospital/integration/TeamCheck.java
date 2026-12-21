package com.hospital.integration;

import com.hospital.common.CsvA07;
import com.hospital.common.CsvExporter;
import com.hospital.common.DatabaseA05;
import com.hospital.common.DemoDatabase;
import com.hospital.doctor.DoctorA02;
import com.hospital.patient.PatientService;
import com.hospital.query.QueryA04;
import com.hospital.query.RegistrationQueryService;
import com.hospital.query.StatisticsA07;
import com.hospital.registration.Registration;
import com.hospital.registration.RegistrationA03;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.hospital.common.DemoDatabase.check;

/** M1 组长联调。使用刚导入 sample.sql 的测试库，无需启动 Swing 窗口。 */
public final class TeamCheck {
    public static void main(String[] args) throws Exception {
        QueryA04.main(args);
        StatisticsA07.main(args);
        DoctorA02.main(args);
        RegistrationA03.main(args);
        DatabaseA05.main(args);
        CsvA07.main(args);
        try (Connection connection = DemoDatabase.open()) {
            LocalDate day = DemoDatabase.sampleStart(connection);
            connection.setAutoCommit(false);
            try {
                checkPatientHistory(connection, day);
            } finally {
                connection.rollback();
            }
            checkReport(connection, day);
        }
        System.out.println("组长联调通过。A06 和 A07 的界面操作需另行验收。");
    }

    private static void checkPatientHistory(Connection connection, LocalDate day) throws SQLException {
        var patients = new PatientService(connection);
        var query = new RegistrationQueryService(connection);
        var first = patients.findById(1).orElseThrow();
        var second = patients.findById(2).orElseThrow();
        check(first.name().equals(second.name()), "请使用同名患者样例");
        patients.update(first.id(), "联调甲", Integer.toString(first.age()));
        var rows = query.search(day, null);
        check(rows.size() == 2 && rows.get(0).id() == 2 && rows.get(0).patientName().equals(second.name())
                && rows.get(1).id() == 1 && rows.get(1).patientName().equals("联调甲"),
                "改名后挂号查询没有按患者 ID 关联");

        // 1 号患者只有这一条挂号。在事务内切换样例状态，隔离验证已取消历史的外键保护。
        checkProtected(patients, first.id());
        try (var ps = connection.prepareStatement(
                "UPDATE registration SET status = ? WHERE id = ? AND patient_id = ? AND status = ?")) {
            ps.setString(1, Registration.CANCELLED);
            ps.setInt(2, 1);
            ps.setInt(3, first.id());
            ps.setString(4, Registration.ACTIVE);
            check(ps.executeUpdate() == 1, "1 号挂号样例不符");
        }
        checkProtected(patients, first.id());
        var summary = query.statistics(day, day).get(0);
        check(summary.activeCount() == 0 && summary.cancelledCount() == 2, "状态变动后统计未更新");
        System.out.println("同名患者按 ID 关联正确，完整挂号表在两种状态下均阻止删除，状态变动后统计为 0、2");
    }

    private static void checkProtected(PatientService patients, int id) throws SQLException {
        try {
            patients.delete(id, true);
            throw new AssertionError("有历史的患者被删除");
        } catch (IllegalStateException expected) {
            check(expected.getMessage().contains("挂号历史"), "删除提示错误");
        }
        check(patients.findById(id).orElseThrow().name().equals("联调甲"), "删除被拒后档案变化");
    }

    private static void checkReport(Connection connection, LocalDate day) throws Exception {
        var query = new RegistrationQueryService(connection);
        check(query.search(day, Registration.ACTIVE).get(0).patientName().equals("林小禾"),
                "回滚后患者和挂号未恢复");
        var rows = new ArrayList<String[]>();
        rows.add(new String[]{"就诊日期", "有效", "已取消", "合计"});
        for (var row : query.statistics(day, day.plusDays(2))) {
            rows.add(new String[]{row.visitDate() == null ? "合计" : row.visitDate().toString(),
                    Long.toString(row.activeCount()), Long.toString(row.cancelledCount()),
                    Long.toString(row.totalCount())});
        }
        Path file = Path.of("target", "team-a07.csv");
        Files.createDirectories(file.getParent());
        CsvExporter.write(file, rows);
        check(Files.readAllLines(file).equals(List.of("就诊日期,有效,已取消,合计",
                day + ",1,1,2", day.plusDays(1) + ",0,0,0", day.plusDays(2) + ",1,0,1",
                "合计,2,1,3")), "统计结果和 CSV 不一致");
        System.out.println("回滚后样例恢复，UTF-8 CSV 五行核对通过：" + file);
    }
}
