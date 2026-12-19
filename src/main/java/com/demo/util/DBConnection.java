package com.demo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a new MySQL connection for each DAO operation. */
public final class DBConnection {
    private DBConnection() {}
    public static String env(String key,String fallback) {
        String value=System.getenv(key);
        return value==null||value.isBlank()?fallback:value;
    }
    public static Connection getConnection() throws SQLException {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch(ClassNotFoundException ex) { throw new SQLException("MySQL Connector/J is missing",ex); }
        return DriverManager.getConnection(
            env("DB_URL","jdbc:mysql://localhost:3306/blood_donor_management"),
            env("DB_USER","blood_app"),env("DB_PASSWORD",""));
    }
}
