package com.demo.controller;
import com.demo.dao.RecordDAO;import com.demo.util.View;import javax.servlet.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;import java.util.*;
public final class AdminDashboardServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException,SQLException{
        if(!admin(r)){go(r,s,"admin-login");return;}
        String t=table(r);RecordDAO<?> records=dao(t);r.setAttribute("table",t);
        String q=p(r,"q").toLowerCase(Locale.ROOT);
        List<Map<String,Object>> rows=maps(records.findAll());
        if(!q.isEmpty())rows=rows.stream().filter(row->row.values().stream().anyMatch(v->View.s(v).toLowerCase(Locale.ROOT).contains(q))).toList();
        r.setAttribute("rows",rows);r.setAttribute("columns",records.columns());
        Map<String,Object> counts=new LinkedHashMap<>();
        for(String tab:List.of("donors","blood_requests","donations"))counts.put(tab,dao(tab).count());
        r.setAttribute("counts",counts);view(r,s,"admin");
    }
}
