package com.hospital.common;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** M5。调用方使用 try-with-resources 关闭返回的连接。 */
public final class Db {
    private Db() {
    }

    public static Connection open() throws SQLException {
        Properties props = new Properties();
        Path file = Path.of("db.properties");
        try {
            if (Files.exists(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    props.load(in);
                }
            } else {
                try (InputStream in = Db.class.getClassLoader().getResourceAsStream("db.properties")) {
                    if (in != null) {
                        props.load(in);
                    }
                }
            }
        } catch (IOException e) {
            throw new SQLException("读取 db.properties 失败：" + e.getMessage(), e);
        }
        return open(props);
    }

    public static Connection open(Properties props) throws SQLException {
        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");

        if (url == null || url.isBlank()) {
            throw new SQLException("缺少数据库配置：db.url，请检查项目根目录的 db.properties");
        }
        if (username == null || username.isBlank()) {
            throw new SQLException("缺少数据库配置：db.username，请检查项目根目录的 db.properties");
        }

        try {
            return DriverManager.getConnection(url.trim(), username.trim(), password == null ? "" : password);
        } catch (SQLException e) {
            throw new SQLException("数据库连接失败：" + e.getMessage(), e);
        }
    }
}
