package com.hospital.registration;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * 挂号表 registration 的数据访问对象。
 * 连接由调用方管理，DAO 只关闭自己创建的语句和结果集；所有 SQL 均用 PreparedStatement 绑定参数。
 */
final class RegistrationDao {
    private static final String COLUMNS = "id, patient_id, doctor_id, visit_date, status";
    private final Connection connection;

    RegistrationDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "数据库连接不能为空");
    }

    Optional<Registration> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM registration WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(readRegistration(rs)) : Optional.empty();
            }
        }
    }

    Optional<Registration> find(int patientId, int doctorId, LocalDate visitDate) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM registration "
                + "WHERE patient_id = ? AND doctor_id = ? AND visit_date = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setDate(3, Date.valueOf(visitDate));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(readRegistration(rs)) : Optional.empty();
            }
        }
    }

    /**
     * 新增一条 ACTIVE 挂号并返回带自增 ID 的完整记录。
     * 若违反组合唯一键，MySQL 会抛出错误码 1062 的 SQLException（此处不吞掉），
     * 由 RegistrationService 重新查询后按已有记录处理。
     */
    Registration insert(int patientId, int doctorId, LocalDate visitDate) throws SQLException {
        String sql = "INSERT INTO registration (patient_id, doctor_id, visit_date, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setDate(3, Date.valueOf(visitDate));
            ps.setString(4, Registration.ACTIVE);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("新增挂号失败");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("未取得新增挂号的 ID");
                }
                return new Registration(keys.getInt(1), patientId, doctorId, visitDate, Registration.ACTIVE);
            }
        }
    }

    /**
     * 按原状态更新状态：只有当前状态仍为 expectedStatus 时才更新。
     * 返回是否恰好更新了一行；false 表示记录不存在或状态已被其他操作改变。
     */
    boolean changeStatus(int id, String expectedStatus, String newStatus) throws SQLException {
        String sql = "UPDATE registration SET status = ? WHERE id = ? AND status = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, id);
            ps.setString(3, expectedStatus);
            return ps.executeUpdate() == 1;
        }
    }

    boolean patientExists(int patientId) throws SQLException {
        return exists("SELECT 1 FROM patient WHERE id = ?", patientId);
    }

    boolean doctorExists(int doctorId) throws SQLException {
        return exists("SELECT 1 FROM doctor WHERE id = ?", doctorId);
    }

    private boolean exists(String sql, int id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static Registration readRegistration(ResultSet rs) throws SQLException {
        return new Registration(
                rs.getInt("id"),
                rs.getInt("patient_id"),
                rs.getInt("doctor_id"),
                rs.getObject("visit_date", LocalDate.class),
                rs.getString("status"));
    }
}
