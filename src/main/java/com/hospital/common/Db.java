package com.hospital.common;

import java.sql.Connection;
import java.sql.SQLException;

/** M5。调用方使用 try-with-resources 关闭返回的连接。 */
public final class Db {
    private Db() {
    }

    public static Connection open() throws SQLException {
        throw new UnsupportedOperationException("TODO M5 读取 db.properties 并建立 JDBC 连接");
    }
}
