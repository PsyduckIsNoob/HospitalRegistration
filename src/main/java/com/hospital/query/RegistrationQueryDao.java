package com.hospital.query;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

final class RegistrationQueryDao {
    private final Connection connection;

    RegistrationQueryDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection);
    }

    List<RegistrationView> search(LocalDate visitDate, String status) throws SQLException {
        throw new UnsupportedOperationException("TODO M4 三表联查，按就诊日期和挂号 ID 降序");
    }

    List<DailyStatistics> groupByDate(LocalDate startDate, LocalDate endDate) throws SQLException {
        throw new UnsupportedOperationException("TODO M4 按日期与状态聚合已有记录");
    }
}
