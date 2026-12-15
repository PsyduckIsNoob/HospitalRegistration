package com.hospital.patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 连接由调用方管理，DAO 只关闭自己创建的语句和结果集。 */
final class PatientDao {
    private final Connection connection;

    PatientDao(Connection connection) {
        this.connection = connection;
    }

    Patient insert(String name, int age) throws SQLException {
        String sql = "INSERT INTO patient (name, age) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setInt(2, age);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("新增患者失败");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("未取得新增患者的 ID");
                }
                return new Patient(keys.getInt(1), name, age);
            }
        }
    }

    Optional<Patient> findById(int id) throws SQLException {
        String sql = "SELECT id, name, age FROM patient WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(readPatient(rs)) : Optional.empty();
            }
        }
    }

    List<Patient> search(String name) throws SQLException {
        // 按字面子串查找，% 和 _ 不作为通配符。空串匹配所有姓名。
        String sql = "SELECT id, name, age FROM patient WHERE LOCATE(?, name) > 0 ORDER BY id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                List<Patient> patients = new ArrayList<>();
                while (rs.next()) {
                    patients.add(readPatient(rs));
                }
                return patients;
            }
        }
    }

    int update(int id, String name, int age) throws SQLException {
        String sql = "UPDATE patient SET name = ?, age = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setInt(3, id);
            return ps.executeUpdate();
        }
    }

    boolean delete(int id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM patient WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private static Patient readPatient(ResultSet rs) throws SQLException {
        return new Patient(rs.getInt("id"), rs.getString("name"), rs.getInt("age"));
    }
}
