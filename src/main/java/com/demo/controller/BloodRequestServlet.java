package com.demo.controller;
import com.demo.model.BloodRequest;import com.demo.util.*;import javax.servlet.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;import java.time.LocalDate;import java.util.*;
public final class BloodRequestServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException{r.setAttribute("fields",Fields.PUBLIC_REQUEST);view(r,s,"request");}
    protected void post(HttpServletRequest r,HttpServletResponse s)throws SQLException,IOException{
        Map<String,Object> data=FormValidator.values(r,Fields.PUBLIC_REQUEST);
        if(LocalDate.parse(View.s(data.get("needed_date"))).isBefore(LocalDate.now()))throw new IllegalArgumentException("Please choose today or a future required date.");
        String code=UUID.randomUUID().toString().replace("-","");data.put("tracking_code",code);REQUESTS.add(new BloodRequest(data));
        flash(r,"Your request is saved. Keep this private tracking code: "+code);go(r,s,"track?code="+code);
    }
    protected String failurePage(HttpServletRequest r){return "request";}
}
