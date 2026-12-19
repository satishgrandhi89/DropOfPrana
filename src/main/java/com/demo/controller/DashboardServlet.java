package com.demo.controller;
import com.demo.model.Donor;import javax.servlet.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;
public final class DashboardServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException,SQLException{
        Donor d=donor(r);
        if(d==null){r.getSession().removeAttribute("donorId");go(r,s,account(r)!=null?"register":"login");return;}
        r.setAttribute("profile",map(d));r.setAttribute("requests",maps(REQUESTS.matching(d)));r.setAttribute("donations",maps(DONATIONS.forDonor(d.getId())));view(r,s,"donor");
    }
}
