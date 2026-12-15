package com.hospital.registration;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

final class RegistrationDao {
    private final Connection connection;

    RegistrationDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection);
    }

    Optional<Registration> findById(int id) throws SQLException {
        throw new UnsupportedOperationException("TODO M3 按挂号 ID 查询");
    }

    Optional<Registration> find(int patientId, int doctorId, LocalDate visitDate) throws SQLException {
        throw new UnsupportedOperationException("TODO M3 按组合唯一键查询");
    }

    Registration insert(int patientId, int doctorId, LocalDate visitDate) throws SQLException {
        throw new UnsupportedOperationException("TODO M3 新增挂号并处理唯一键冲突");
    }

    boolean changeStatus(int id, String expectedStatus, String newStatus) throws SQLException {
        throw new UnsupportedOperationException("TODO M3 按 ID 及原状态更新");
    }
}
