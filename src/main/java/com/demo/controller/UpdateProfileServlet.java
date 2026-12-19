package com.demo.controller;
import com.demo.model.Donor;import com.demo.util.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;import java.util.*;
public final class UpdateProfileServlet extends BaseServlet {
    protected void post(HttpServletRequest r,HttpServletResponse s)throws IOException,SQLException{
        Donor d=donor(r);if(d==null){go(r,s,"login");return;}
        Map<String,Object> data=FormValidator.values(r,Fields.DONOR);
        if(!p(r,"password").isEmpty()){
            if(!Passwords.verify(p(r,"current_password"),d.getPasswordHash()))throw new IllegalArgumentException("Current password is incorrect.");
            data.put("password_hash",FormValidator.newPassword(r));
        }
        DONORS.update(d.getId(),new Donor(data));
        flash(r,"Your profile has been updated.");go(r,s,"donor");
    }
    protected String failurePage(HttpServletRequest r){return "profile";}
}
