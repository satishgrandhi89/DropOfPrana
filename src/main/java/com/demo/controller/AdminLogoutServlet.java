package com.demo.controller;
import javax.servlet.http.*;import java.io.*;
public final class AdminLogoutServlet extends BaseServlet {
    protected void post(HttpServletRequest r,HttpServletResponse s)throws IOException{r.getSession().invalidate();go(r,s,"admin-login");}
}
