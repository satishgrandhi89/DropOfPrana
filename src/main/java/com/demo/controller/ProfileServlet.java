package com.demo.controller;
import com.demo.model.Donor;import com.demo.util.Fields;import javax.servlet.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;
public final class ProfileServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException,SQLException{
        Donor d=donor(r);if(d==null){go(r,s,"login");return;}
        r.setAttribute("record",map(d));r.setAttribute("fields",Fields.DONOR);view(r,s,"profile");
    }
}
