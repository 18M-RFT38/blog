package com.blog.util;

import com.mysql.cj.jdbc.MysqlDataSource;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DBUtil {
    private static final Properties DEFAULTS = loadDefaults();
    private static final String URL = config("blog.db.url", "BLOG_DB_URL");
    private static final String USERNAME = config("blog.db.user", "BLOG_DB_USER");
    private static final String PASSWORD = config("blog.db.password", "BLOG_DB_PASSWORD");
    private static volatile DataSource dataSource;

    private static String config(String property, String environment) {
        String value = System.getProperty(property);
        if (value == null) value = System.getenv(environment);
        if (value == null) {
            try {
                value = (String) new InitialContext().lookup("java:comp/env/" + property);
            } catch (NamingException ignored) {
                // Tomcat 未配置应用级数据库参数时，使用默认配置。
            }
        }
        return value == null ? DEFAULTS.getProperty(property) : value;
    }

    private static Properties loadDefaults() {
        Properties defaults = new Properties();
        try (InputStream input = DBUtil.class.getResourceAsStream("/db.properties")) {
            if (input == null) throw new IOException("db.properties 不存在");
            defaults.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("无法读取数据库配置", e);
        }
        return defaults;
    }

    private static DataSource getDataSource() {
        if (dataSource == null) {
            synchronized (DBUtil.class) {
                if (dataSource == null) {
                    MysqlDataSource source = new MysqlDataSource();
                    source.setUrl(URL);
                    source.setUser(USERNAME);
                    source.setPassword(PASSWORD);
                    dataSource = source;
                }
            }
        }
        return dataSource;
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    public static void close(Connection connection, PreparedStatement statement, ResultSet resultSet) {
        if (resultSet != null) try { resultSet.close(); } catch (SQLException e) { e.printStackTrace(); }
        if (statement != null) try { statement.close(); } catch (SQLException e) { e.printStackTrace(); }
        if (connection != null) try { connection.close(); } catch (SQLException e) { e.printStackTrace(); }
    }
}
