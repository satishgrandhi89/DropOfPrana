package com.demo.controller;
import com.demo.model.Donor;import com.demo.util.*;import javax.servlet.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;import java.util.*;

/** Public account creation only. The donor form requires a separate authenticated request. */
public final class SignupServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException,SQLException{
        if(admin(r)){go(r,s,"admin");return;}
        Donor d=account(r);if(d!=null){go(r,s,d.isRegistered()?"donor":"register");return;}
        view(r,s,"signup");
    }
    protected void post(HttpServletRequest r,HttpServletResponse s)throws IOException,SQLException{
        if(admin(r)){go(r,s,"admin");return;}
        Donor d=account(r);if(d!=null){go(r,s,d.isRegistered()?"donor":"register");return;}
        Map<String,Object> data=FormValidator.values(r,Fields.ACCOUNT);
        data.put("password_hash",FormValidator.newPassword(r));
        DONORS.createAccount(new Donor(data));
        flash(r,"Account created. Log in to complete your donor registration.");go(r,s,"login");
    }
    protected String failurePage(HttpServletRequest r){return "signup";}
}
