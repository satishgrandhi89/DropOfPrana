package com.demo.dao;
import com.demo.model.Admin;
import com.demo.util.DBConnection;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/** The demo administrator is configured in the Tomcat environment, not a MySQL table. */
public final class AdminDAO {
    public Admin authenticate(String username,String password){
        String expected=System.getenv("ADMIN_PASSWORD");
        if(expected==null||expected.length()<10||!username.equals(DBConnection.env("ADMIN_USERNAME","admin")))return null;
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),password.getBytes(StandardCharsets.UTF_8))?new Admin(username):null;
    }
}
