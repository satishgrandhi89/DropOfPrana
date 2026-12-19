package com.demo.controller;
import com.demo.dao.RecordDAO;import com.demo.util.View;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;import java.util.*;
public final class ReportServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws IOException,SQLException{
        if(!admin(r)){go(r,s,"admin-login");return;}
        String table=table(r);RecordDAO<?> records=dao(table);
        List<Map<String,Object>> rows=maps(records.report());
        s.setContentType("text/csv; charset=UTF-8");s.setHeader("Content-Disposition","attachment; filename="+table+".csv");
        PrintWriter w=s.getWriter();w.println(records.reportColumns());
        for(Map<String,Object> row:rows){
            List<String> line=new ArrayList<>();
            for(Object o:row.values()){String v=View.s(o);if(v.matches("^[=+@-].*"))v="'"+v;line.add("\""+v.replace("\"","\"\"")+"\"");}
            w.println(String.join(",",line));
        }
    }
}
