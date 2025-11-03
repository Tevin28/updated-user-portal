package com.example.dao;

import org.apache.commons.dbcp2.BasicDataSource;

import javax.servlet.ServletContext;
import java.sql.Connection;
import java.sql.SQLException;

public class DBConnection {

    private static BasicDataSource dataSource;

    private final String url;
    private final String user;
    private final String pass;

    public DBConnection(String url, String user, String pass) {
        this.url = url;
        this.user = user;
        this.pass = pass;
        initPool();
    }

    public Connection getConnection() throws SQLException {
        if (dataSource == null) initPool();
        return dataSource.getConnection();
    }

    public static DBConnection fromContext(ServletContext ctx) {
        String url = System.getenv("JDBC_URL");
        String user = System.getenv("JDBC_USER");
        String pass = System.getenv("JDBC_PASS");

        if (url == null || user == null || pass == null) {
            // fallback 
            url = ctx.getInitParameter("JDBC_URL");
            user = ctx.getInitParameter("JDBC_USER");
            pass = ctx.getInitParameter("JDBC_PASS");
        }

        return new DBConnection(url, user, pass);
    }

    private void initPool() {
        if (dataSource != null) return;

        dataSource = new BasicDataSource();
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setUrl(url);
        dataSource.setUsername(user);
        dataSource.setPassword(pass);

        // Pool settings
        dataSource.setMinIdle(2);
        dataSource.setMaxIdle(5);
        dataSource.setMaxTotal(10);
        dataSource.setMaxWaitMillis(30_000);
    }

    public static void close() throws SQLException {
        if (dataSource != null) dataSource.close();
    }
}
