package com.hospital.patient;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/** P01 患者档案。调用方负责打开、关闭连接以及管理事务。 */
public final class PatientService {
    private static final Pattern EDGE_SPACES = Pattern.compile("(?U)^\\s+|\\s+$");
    private static final int MYSQL_ROW_IS_REFERENCED = 1451;
    private final PatientDao dao;

    public PatientService(Connection connection) {
        dao = new PatientDao(Objects.requireNonNull(connection, "数据库连接不能为空"));
    }

    public Patient add(String name, String age) throws SQLException {
        return dao.insert(validateName(name), parseAge(age));
    }

    public Optional<Patient> findById(int id) throws SQLException {
        validateId(id);
        return dao.findById(id);
    }

    /** 搜索结果包含挂号选择所需的 id 和 name，以及档案页所需的 age。 */
    public List<Patient> search(String name) throws SQLException {
        return dao.search(trimSpaces(name));
    }

    public void update(int id, String name, String age) throws SQLException {
        validateId(id);
        int rows = dao.update(id, validateName(name), parseAge(age));
        // 某些 JDBC 配置只统计实际改变的行。同值保存仍然成功。
        if (rows == 0 && dao.findById(id).isEmpty()) {
            throw new IllegalArgumentException("患者不存在或已被删除");
        }
    }

    /** 界面将确认框结果传入 confirmed。取消时返回 false，不访问数据库。 */
    public boolean delete(int id, boolean confirmed) throws SQLException {
        if (!confirmed) {
            return false;
        }
        validateId(id);
        try {
            if (!dao.delete(id)) {
                throw new IllegalArgumentException("患者不存在或已被删除");
            }
            return true;
        } catch (SQLException ex) {
            // registration.patient_id 的 RESTRICT 外键同时保护有效和已取消的记录。
            if (ex.getErrorCode() == MYSQL_ROW_IS_REFERENCED) {
                throw new IllegalStateException("该患者有挂号历史，不能删除", ex);
            }
            throw ex;
        }
    }

    private static String trimSpaces(String text) {
        return text == null ? "" : EDGE_SPACES.matcher(text).replaceAll("");
    }

    private static String validateName(String name) {
        String value = trimSpaces(name);
        if (value.isEmpty() || value.codePointCount(0, value.length()) > 30) {
            throw new IllegalArgumentException("患者姓名须为 1–30 个字符");
        }
        return value;
    }

    private static int parseAge(String age) {
        String value = trimSpaces(age);
        String message = "年龄须为 0–150 的整数";
        if (!value.matches("[0-9]+")) {
            throw new IllegalArgumentException(message);
        }
        try {
            int number = Integer.parseInt(value);
            if (number > 150) {
                throw new IllegalArgumentException(message);
            }
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(message, ex);
        }
    }

    private static void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("请选择有效的患者 ID");
        }
    }
}
