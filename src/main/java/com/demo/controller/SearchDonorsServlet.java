package com.demo.controller;
import com.demo.util.View;import javax.servlet.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;import java.util.*;
public final class SearchDonorsServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException,SQLException{
        String group=p(r,"blood_group"),location=p(r,"location");
        if(!group.isBlank()&&!Arrays.asList(View.GROUPS).contains(group))throw new IllegalArgumentException("Invalid blood group");
        r.setAttribute("donors",maps(DONORS.search(group,location)));view(r,s,"search");
    }
}
