package com.demo.controller;
import com.demo.model.Donor;import com.demo.util.Passwords;import javax.servlet.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;
public final class LoginServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException,SQLException{
        if(admin(r)){go(r,s,"admin");return;}
        Donor d=account(r);if(d!=null){setAccountSession(r,d);go(r,s,d.isRegistered()?"donor":"register");return;}
        view(r,s,"login");
    }
    protected void post(HttpServletRequest r,HttpServletResponse s)throws SQLException,IOException{
        Donor d=DONORS.findByUsername(p(r,"username"));
        if(d==null||!Passwords.verify(p(r,"password"),d.getPasswordHash())){flash(r,"Invalid username or password.");go(r,s,"login");return;}
        r.changeSessionId();r.getSession().removeAttribute("admin");r.getSession().removeAttribute("adminProfile");setAccountSession(r,d);go(r,s,d.isRegistered()?"donor":"register");
    }
    protected String failurePage(HttpServletRequest r){return "login";}
}
