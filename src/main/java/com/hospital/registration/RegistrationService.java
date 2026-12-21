package com.hospital.registration;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Objects;

/**
 * M3 / R01、R02。取消的确认框由 M6 负责。
 *
 * <p>连接归调用方所有：本类不关闭连接，也不提交或回滚事务。
 * 参数、格式、过去日期或对象不存在抛出 IllegalArgumentException；
 * 重复操作或状态冲突抛出 IllegalStateException；数据库异常原样抛出 SQLException。
 */
public final class RegistrationService {
    /** MySQL 唯一键冲突错误码。 */
    private static final int MYSQL_DUPLICATE_ENTRY = 1062;
    /** 挂号表中同一患者、医生、日期的有效记录被重复办理时的提示。 */
    private static final String DUPLICATE_MESSAGE = "该患者当日已预约该医生，请勿重复挂号";
    private static final String CANCELLED_MESSAGE = "该挂号已取消，请勿重复取消";
    private final RegistrationDao dao;

    public RegistrationService(Connection connection) {
        dao = new RegistrationDao(connection);
    }

    /**
     * R01 办理挂号：患者、医生须存在，日期为今天或之后。
     * 同一患者、医生、日期无记录则新增 ACTIVE；已有 ACTIVE 拒绝；已有 CANCELLED 按原 ID 恢复。
     */
    public Registration register(int patientId, int doctorId, LocalDate visitDate) throws SQLException {
        if (patientId <= 0) {
            throw new IllegalArgumentException("请选择有效的患者 ID");
        }
        if (doctorId <= 0) {
            throw new IllegalArgumentException("请选择有效的医生 ID");
        }
        if (visitDate == null) {
            throw new IllegalArgumentException("请选择就诊日期");
        }
        if (visitDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("就诊日期不能早于今天");
        }
        if (!dao.patientExists(patientId)) {
            throw new IllegalArgumentException("患者不存在或已被删除，请重新选择");
        }
        if (!dao.doctorExists(doctorId)) {
            throw new IllegalArgumentException("医生不存在或已被删除，请重新选择");
        }

        var existing = dao.find(patientId, doctorId, visitDate);
        if (existing.isPresent()) {
            return restoreOrReject(existing.get());
        }

        try {
            return dao.insert(patientId, doctorId, visitDate);
        } catch (SQLException ex) {
            if (ex.getErrorCode() != MYSQL_DUPLICATE_ENTRY) {
                throw ex;
            }
            // 并发下另一请求先写入同一组合：唯一键兜底后重查，仍按“拒绝或恢复”处理，
            // 不让原始 SQL 冲突直接抛给界面。
            Registration concurrent = dao.find(patientId, doctorId, visitDate).orElse(null);
            if (concurrent == null) {
                throw ex;
            }
            return restoreOrReject(concurrent);
        }
    }

    /**
     * R02 取消挂号：仅允许取消今天及之后的有效记录，状态改为 CANCELLED 并保留原行。
     */
    public void cancel(int registrationId) throws SQLException {
        if (registrationId <= 0) {
            throw new IllegalArgumentException("请选择有效的挂号 ID");
        }
        Registration registration = dao.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("挂号记录不存在或已被删除"));
        if (Registration.CANCELLED.equals(registration.status())) {
            throw new IllegalStateException(CANCELLED_MESSAGE);
        }
        if (!Registration.ACTIVE.equals(registration.status())) {
            throw new IllegalStateException("挂号状态异常，无法取消");
        }
        if (registration.visitDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("只能取消今天及之后的挂号");
        }
        if (dao.changeStatus(registrationId, Registration.ACTIVE, Registration.CANCELLED)) {
            return;
        }
        // 影响 0 行：读取后状态已被其他操作改变或记录被删除，重查后给出准确提示。
        Registration latest = dao.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("挂号记录不存在或已被删除"));
        if (Registration.CANCELLED.equals(latest.status())) {
            throw new IllegalStateException(CANCELLED_MESSAGE);
        }
        throw new IllegalStateException("挂号状态已发生变化，请刷新后重试");
    }

    /** 同一患者、医生、日期已有记录时：ACTIVE 拒绝重复；CANCELLED 按原 ID 恢复为 ACTIVE。 */
    private Registration restoreOrReject(Registration existing) throws SQLException {
        if (Registration.ACTIVE.equals(existing.status())) {
            throw new IllegalStateException(DUPLICATE_MESSAGE);
        }
        if (!Registration.CANCELLED.equals(existing.status())) {
            throw new IllegalStateException("挂号状态异常，请刷新后重试");
        }
        if (dao.changeStatus(existing.id(), Registration.CANCELLED, Registration.ACTIVE)) {
            // 记录不可变：返回同一 ID、状态为 ACTIVE 的新记录，不新增行。
            return new Registration(existing.id(), existing.patientId(), existing.doctorId(),
                    existing.visitDate(), Registration.ACTIVE);
        }
        // 恢复时影响 0 行：重查当前状态后再给出提示。
        Registration latest = dao.findById(existing.id())
                .orElseThrow(() -> new IllegalArgumentException("挂号记录不存在或已被删除"));
        if (Registration.ACTIVE.equals(latest.status())) {
            throw new IllegalStateException(DUPLICATE_MESSAGE);
        }
        throw new IllegalStateException("挂号状态已发生变化，请刷新后重试");
    }
}
