package com.hospital.doctor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

final class DoctorDao {
    private final Connection connection;

    DoctorDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection);
    }

    Doctor insert(String name, String department) throws SQLException {
        throw new UnsupportedOperationException("TODO M2 新增医生并读取生成的 ID");
    }

    List<Doctor> search(String name) throws SQLException {
        throw new UnsupportedOperationException("TODO M2 按姓名查询医生");
    }

    int update(int id, String name, String department) throws SQLException {
        throw new UnsupportedOperationException("TODO M2 按 ID 更新医生");
    }

    List<String> getDepartments() throws SQLException {
        throw new UnsupportedOperationException("TODO M2 科室去重并排序");
    }

    List<Doctor> findByDepartment(String department) throws SQLException {
        throw new UnsupportedOperationException("TODO M2 按科室筛选医生");
    }
}
