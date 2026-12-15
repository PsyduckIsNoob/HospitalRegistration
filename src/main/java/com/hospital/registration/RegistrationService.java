package com.hospital.registration;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

/** M3 / R01、R02。取消的确认框由 M6 负责。 */
public final class RegistrationService {
    private final RegistrationDao dao;

    public RegistrationService(Connection connection) {
        dao = new RegistrationDao(connection);
    }

    public Registration register(int patientId, int doctorId, LocalDate visitDate) throws SQLException {
        // TODO M3 校验日期与关联资料，查询已有记录，拒绝重复或按原 ID 恢复。
        throw new UnsupportedOperationException("TODO M3 办理或恢复挂号");
    }

    public void cancel(int registrationId) throws SQLException {
        // TODO M3 校验记录、日期和状态，条件更新并核对影响行数。
        throw new UnsupportedOperationException("TODO M3 取消挂号");
    }
}
