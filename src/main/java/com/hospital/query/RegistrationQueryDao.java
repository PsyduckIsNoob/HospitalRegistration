package com.hospital.query;

import com.hospital.registration.Registration;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

final class RegistrationQueryDao {
    private final Connection connection;

    RegistrationQueryDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection);
    }

    List<RegistrationView> search(LocalDate visitDate, String status) throws SQLException {
        // 患者和医生都可能同名，按挂号记录中的两个外键关联。
        String sql = """
                SELECT r.id, p.name AS patient_name, d.department, d.name AS doctor_name,
                       r.visit_date, r.status
                FROM registration r
                JOIN patient p ON p.id = r.patient_id
                JOIN doctor d ON d.id = r.doctor_id
                WHERE 1 = 1
                """;
        if (visitDate != null) {
            sql += " AND r.visit_date = ?";
        }
        if (status != null) {
            sql += " AND r.status = ?";
        }
        sql += " ORDER BY r.visit_date DESC, r.id DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            int index = 1;
            if (visitDate != null) {
                ps.setObject(index++, visitDate);
            }
            if (status != null) {
                ps.setString(index, status);
            }
            List<RegistrationView> rows = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new RegistrationView(rs.getInt("id"), rs.getString("patient_name"),
                            rs.getString("department"), rs.getString("doctor_name"),
                            rs.getObject("visit_date", LocalDate.class), rs.getString("status")));
                }
            }
            return rows;
        }
    }

    List<DailyStatistics> groupByDate(LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = """
                SELECT visit_date,
                       COUNT(CASE WHEN status = ? THEN 1 END) AS active_count,
                       COUNT(CASE WHEN status = ? THEN 1 END) AS cancelled_count
                FROM registration
                WHERE visit_date BETWEEN ? AND ?
                GROUP BY visit_date
                ORDER BY visit_date
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, Registration.ACTIVE);
            ps.setString(2, Registration.CANCELLED);
            ps.setObject(3, startDate);
            ps.setObject(4, endDate);
            List<DailyStatistics> rows = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new DailyStatistics(rs.getObject("visit_date", LocalDate.class),
                            rs.getLong("active_count"), rs.getLong("cancelled_count")));
                }
            }
            return rows;
        }
    }
}
