package com.demo.controller;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.sql.SQLException;
import java.util.List;

public final class HomeServlet extends BaseServlet {
    @Override
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException{
        try{
            r.setAttribute("publicRequests",maps(REQUESTS.getRecentRequests()));
        }catch(SQLException ex){
            getServletContext().log("Unable to load public requests",ex);
            r.setAttribute("publicRequests",List.of());
            r.setAttribute("publicRequestsUnavailable",true);
        }
        view(r,s,"home");
    }
}
