package com.hospital.registration;

import com.hospital.common.DemoDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import static com.hospital.common.DemoDatabase.check;

/**
 * A03 自测：办理、重复校验、取消、恢复、过去日期与无效关联资料。
 * 仅在联调测试库运行，使用样例患者 3（周宁）、医生 1（沈知行）和运行当天；
 * 所有写入都在同一事务中执行并在结束时回滚，样例数据保持不变。
 */
public final class RegistrationA03 {
    private static final int PATIENT_ID = 3;
    private static final int DOCTOR_ID = 1;

    public static void main(String[] args) throws Exception {
        try (var connection = DemoDatabase.open()) {
            connection.setAutoCommit(false);
            var dao = new RegistrationDao(connection);
            var service = new RegistrationService(connection);
            LocalDate today = LocalDate.now();
            LocalDate yesterday = today.minusDays(1);
            int baseline = countByPair(connection);
            try {
                check(dao.find(PATIENT_ID, DOCTOR_ID, today).isEmpty(),
                        "初始条件不满足：患者 3 与医生 1 当日应尚未挂号");

                // 1. 首次办理：新增一条 ACTIVE 记录，返回数据库生成的自增 ID。
                var first = service.register(PATIENT_ID, DOCTOR_ID, today);
                check(first.id() > 0, "首次挂号未返回自增 ID");
                check(first.patientId() == PATIENT_ID && first.doctorId() == DOCTOR_ID
                        && today.equals(first.visitDate()) && Registration.ACTIVE.equals(first.status()),
                        "首次挂号返回字段与办理内容不一致：" + first);
                check(dao.findById(first.id()).map(first::equals).orElse(false),
                        "首次挂号未正确写入数据库：" + first);
                check(countByPair(connection) == baseline + 1, "首次挂号后记录数不为 1");
                System.out.println("首次办理成功：" + first);

                // 2. 重复办理：同患者、同医生、同日再次办理被拒绝，原记录保持不变。
                expectReject("重复挂号", IllegalStateException.class, "重复挂号",
                        () -> service.register(PATIENT_ID, DOCTOR_ID, today));
                check(dao.findById(first.id()).map(first::equals).orElse(false), "重复挂号后原记录被修改");
                check(countByPair(connection) == baseline + 1, "重复挂号后记录数发生变化");
                System.out.println("重复挂号被拒绝，原记录保持不变：" + first);

                // 3. 取消：状态改为 CANCELLED，记录保留。
                service.cancel(first.id());
                var cancelled = dao.findById(first.id()).orElseThrow();
                check(Registration.CANCELLED.equals(cancelled.status()), "取消后数据库状态不是 CANCELLED");
                check(cancelled.id() == first.id(), "取消后挂号 ID 改变");
                check(countByPair(connection) == baseline + 1, "取消后记录行数发生变化");
                System.out.println("取消成功，记录保留：" + cancelled);

                // 4. 重复取消：拒绝且状态仍为 CANCELLED。
                expectReject("重复取消", IllegalStateException.class, "已取消",
                        () -> service.cancel(first.id()));
                check(Registration.CANCELLED.equals(dao.findById(first.id()).orElseThrow().status()),
                        "重复取消后状态发生变化");
                System.out.println("重复取消被拒绝，状态保持 CANCELLED");

                // 5. 取消后重新办理：恢复原记录，ID 不变、状态为 ACTIVE、不新增行。
                var restored = service.register(PATIENT_ID, DOCTOR_ID, today);
                check(restored.equals(first), "恢复后应保留原 ID 及 ACTIVE 状态，实际：" + restored);
                check(countByPair(connection) == baseline + 1, "恢复挂号不应新增记录");
                System.out.println("取消后重新办理恢复原记录：" + restored);

                // 6. 再取消并恢复一轮，确认组合唯一键下该组合始终只有一行。
                service.cancel(first.id());
                check(service.register(PATIENT_ID, DOCTOR_ID, today).equals(first), "第二轮恢复后记录不一致");
                check(countByPair(connection) == baseline + 1, "第二轮恢复后记录数不为 1");

                // 7. 同一患者同一天换医生可以另行办理：组合唯一键是患者 + 医生 + 日期。
                var otherDoctor = service.register(PATIENT_ID, 2, today);
                check(otherDoctor.id() != first.id() && Registration.ACTIVE.equals(otherDoctor.status()),
                        "同日不同医生应生成另一条有效记录");
                check(dao.findById(otherDoctor.id()).isPresent(), "同日不同医生挂号未写入");
                System.out.println("同日不同医生可另行办理：" + otherDoctor);

                // 8. 过去日期办理：拒绝且不写入记录。
                expectReject("过去日期办理", IllegalArgumentException.class, "早于今天",
                        () -> service.register(PATIENT_ID, DOCTOR_ID, yesterday));
                check(dao.find(PATIENT_ID, DOCTOR_ID, yesterday).isEmpty(), "过去日期不应写入记录");
                System.out.println("过去日期办理被拒绝：" + yesterday);

                // 9. 无效参数与不存在的患者/医生：拒绝且不写入。
                expectReject("患者 ID 为 0", IllegalArgumentException.class, "患者",
                        () -> service.register(0, DOCTOR_ID, today));
                expectReject("医生 ID 为 0", IllegalArgumentException.class, "医生",
                        () -> service.register(PATIENT_ID, 0, today));
                expectReject("日期为空", IllegalArgumentException.class, "就诊日期",
                        () -> service.register(PATIENT_ID, DOCTOR_ID, null));
                expectReject("患者不存在", IllegalArgumentException.class, "患者不存在",
                        () -> service.register(999_999, DOCTOR_ID, today));
                expectReject("医生不存在", IllegalArgumentException.class, "医生不存在",
                        () -> service.register(PATIENT_ID, 999_999, today));
                check(countByPair(connection) == baseline + 1, "非法办理请求改变了挂号记录");
                System.out.println("无效参数、过去日期与不存在的患者/医生均被拒绝且未写入");

                // 10. 过去日期的有效记录：取消被拒绝且状态保持 ACTIVE。
                var past = dao.insert(PATIENT_ID, DOCTOR_ID, yesterday);
                expectReject("取消过去日期的有效挂号", IllegalArgumentException.class, "只能取消今天及之后",
                        () -> service.cancel(past.id()));
                check(Registration.ACTIVE.equals(dao.findById(past.id()).orElseThrow().status()),
                        "过去日期的有效挂号被错误取消");
                System.out.println("过去日期的有效挂号不允许取消，状态保持 ACTIVE：" + past);

                // 11. 取消不存在的挂号与无效挂号 ID：拒绝。
                expectReject("取消不存在的挂号", IllegalArgumentException.class, "不存在",
                        () -> service.cancel(Integer.MAX_VALUE));
                expectReject("挂号 ID 为 0", IllegalArgumentException.class, "挂号 ID",
                        () -> service.cancel(0));
                System.out.println("不存在的挂号与无效挂号 ID 均被拒绝");
            } finally {
                connection.rollback();
            }
            check(dao.find(PATIENT_ID, DOCTOR_ID, today).isEmpty(), "回滚后当日测试记录未清理");
            check(countByPair(connection) == baseline, "回滚后测试挂号未全部清理");
            System.out.println("已回滚，患者 3 与医生 1 的挂号记录恢复为测试前数量：" + baseline);
            System.out.println("A03 全部检查通过");
        }
    }

    @FunctionalInterface
    private interface SqlAction {
        void run() throws SQLException;
    }

    private static void expectReject(String scene, Class<? extends RuntimeException> type,
                                     String expectedMessagePart, SqlAction action) throws SQLException {
        try {
            action.run();
        } catch (RuntimeException ex) {
            if (!type.isInstance(ex)) {
                throw new AssertionError(scene + " 应抛出 " + type.getSimpleName()
                        + "，实际为 " + ex.getClass().getSimpleName() + "：" + ex.getMessage(), ex);
            }
            check(ex.getMessage() != null && ex.getMessage().contains(expectedMessagePart),
                    scene + " 的提示应包含“" + expectedMessagePart + "”，实际：" + ex.getMessage());
            System.out.println(scene + " 被拒绝 → " + type.getSimpleName() + "：" + ex.getMessage());
            return;
        }
        throw new AssertionError(scene + " 应被拒绝，但操作成功");
    }

    private static int countByPair(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) FROM registration WHERE patient_id = ? AND doctor_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, PATIENT_ID);
            ps.setInt(2, DOCTOR_ID);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
