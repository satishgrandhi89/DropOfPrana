package com.demo.controller;
import com.demo.model.Donor;import javax.servlet.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;
public final class CertificateServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws IOException,ServletException,SQLException{
        Donor d=donor(r);if(d==null){go(r,s,"login");return;}
        r.setAttribute("profile",map(d));r.setAttribute("certificate",map(DONATIONS.completedRecord(Long.parseLong(p(r,"id")),d.getId())));view(r,s,"certificate");
    }
}
