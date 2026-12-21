package com.hospital.doctor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/** M2 / D01。连接归调用方所有。 */
public final class DoctorService {
    private static final Pattern EDGE_SPACES = Pattern.compile("(?U)^\\s+|\\s+$");
    private final DoctorDao dao;

    public DoctorService(Connection connection) {
        dao = new DoctorDao(connection);
    }

    public Doctor add(String name, String department) throws SQLException {
        return dao.insert(required(name, "医生姓名"), required(department, "科室"));
    }

    public List<Doctor> search(String name) throws SQLException {
        return dao.search(trimSpaces(name));
    }

    public void update(int id, String name, String department) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("请选择有效的医生 ID");
        }
        int rows = dao.update(id, required(name, "医生姓名"), required(department, "科室"));
        // 驱动只统计发生变化的行时，同值保存也会返回 0。
        if (rows == 0 && !dao.exists(id)) {
            throw new IllegalArgumentException("医生不存在或已被删除");
        }
    }

    public List<String> getDepartments() throws SQLException {
        return dao.getDepartments();
    }

    public List<Doctor> findByDepartment(String department) throws SQLException {
        return dao.findByDepartment(required(department, "科室"));
    }

    private static String trimSpaces(String text) {
        return text == null ? "" : EDGE_SPACES.matcher(text).replaceAll("");
    }

    private static String required(String text, String field) {
        String value = trimSpaces(text);
        if (value.isEmpty() || value.codePointCount(0, value.length()) > 30) {
            throw new IllegalArgumentException(field + "须为 1–30 个字符");
        }
        return value;
    }
}
