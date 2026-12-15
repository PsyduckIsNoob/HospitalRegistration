package com.hospital.common;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

/** 仅供自测使用，防止误写业务库。 */
public final class DemoDatabase {
    private DemoDatabase() {
    }

    public static Connection open() throws SQLException {
        Connection connection = Db.open();
        try {
            if (!"hospital_registration_test".equals(connection.getCatalog())) {
                throw new IllegalStateException("自测只能连接 hospital_registration_test");
            }
            return connection;
        } catch (SQLException | RuntimeException ex) {
            connection.close();
            throw ex;
        }
    }

    public static LocalDate sampleStart(Connection connection) throws SQLException {
        try (var ps = connection.prepareStatement("SELECT visit_date FROM registration WHERE id = ?")) {
            ps.setInt(1, 1);
            try (var rows = ps.executeQuery()) {
                if (!rows.next()) {
                    throw new AssertionError("请先在空联调库导入 sql/sample.sql");
                }
                return rows.getObject(1, LocalDate.class);
            }
        }
    }

    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
