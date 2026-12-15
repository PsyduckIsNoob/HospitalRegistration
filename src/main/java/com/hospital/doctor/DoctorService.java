package com.hospital.doctor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** M2 / D01。连接归调用方所有。 */
public final class DoctorService {
    private final DoctorDao dao;

    public DoctorService(Connection connection) {
        dao = new DoctorDao(connection);
    }

    public Doctor add(String name, String department) throws SQLException {
        // TODO M2 去首尾空白，校验姓名、科室均为 1–30 字符。
        return dao.insert(name, department);
    }

    public List<Doctor> search(String name) throws SQLException {
        return dao.search(name);
    }

    public void update(int id, String name, String department) throws SQLException {
        // TODO M2 校验输入，区分同值保存与医生不存在。
        dao.update(id, name, department);
    }

    public List<String> getDepartments() throws SQLException {
        return dao.getDepartments();
    }

    public List<Doctor> findByDepartment(String department) throws SQLException {
        return dao.findByDepartment(department);
    }
}
