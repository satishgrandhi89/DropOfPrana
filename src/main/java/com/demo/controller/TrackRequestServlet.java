package com.demo.controller;
import javax.servlet.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;
public final class TrackRequestServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException,SQLException{
        if(!p(r,"code").isEmpty())r.setAttribute("tracked",map(REQUESTS.track(p(r,"code"))));view(r,s,"track");
    }
}
