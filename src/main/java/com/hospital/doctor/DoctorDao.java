package com.hospital.doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

final class DoctorDao {
    private final Connection connection;

    DoctorDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection);
    }

    Doctor insert(String name, String department) throws SQLException {
        String sql = "INSERT INTO doctor (name, department) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, department);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("新增医生失败");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("未取得新增医生的 ID");
                }
                return new Doctor(keys.getInt(1), name, department);
            }
        }
    }

    List<Doctor> search(String name) throws SQLException {
        // LOCATE 按字面查找子串，% 和 _ 没有通配含义，空串匹配所有姓名。
        return queryDoctors("SELECT id, name, department FROM doctor WHERE LOCATE(?, name) > 0 ORDER BY id",
                name);
    }

    int update(int id, String name, String department) throws SQLException {
        String sql = "UPDATE doctor SET name = ?, department = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, department);
            ps.setInt(3, id);
            return ps.executeUpdate();
        }
    }

    boolean exists(int id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT 1 FROM doctor WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    List<String> getDepartments() throws SQLException {
        String sql = "SELECT DISTINCT department FROM doctor ORDER BY department";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<String> departments = new ArrayList<>();
            while (rs.next()) {
                departments.add(rs.getString("department"));
            }
            return departments;
        }
    }

    List<Doctor> findByDepartment(String department) throws SQLException {
        return queryDoctors("SELECT id, name, department FROM doctor WHERE department = ? ORDER BY id",
                department);
    }

    private List<Doctor> queryDoctors(String sql, String value) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                List<Doctor> doctors = new ArrayList<>();
                while (rs.next()) {
                    doctors.add(new Doctor(rs.getInt("id"), rs.getString("name"), rs.getString("department")));
                }
                return doctors;
            }
        }
    }
}
