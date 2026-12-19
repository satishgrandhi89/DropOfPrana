package com.demo.controller;
import com.demo.model.Admin;import javax.servlet.*;import javax.servlet.http.*;import java.io.*;
public final class AdminLoginServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException{view(r,s,"admin-login");}
    protected void post(HttpServletRequest r,HttpServletResponse s)throws IOException{
        Admin a=ADMINS.authenticate(p(r,"username"),p(r,"password"));
        if(a==null){flash(r,"Invalid credentials or administrator password not configured.");go(r,s,"admin-login");return;}
        r.changeSessionId();r.getSession().removeAttribute("donorId");r.getSession().removeAttribute("userId");r.getSession().setAttribute("admin",true);r.getSession().setAttribute("adminProfile",a.username());go(r,s,"admin");
    }
    protected String failurePage(HttpServletRequest r){return "admin-login";}
}
