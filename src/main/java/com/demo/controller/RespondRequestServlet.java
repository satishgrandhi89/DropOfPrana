package com.demo.controller;
import com.demo.model.Donor;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;import java.util.Set;
public final class RespondRequestServlet extends BaseServlet {
    protected void post(HttpServletRequest r,HttpServletResponse s)throws IOException,SQLException{
        Donor d=donor(r);if(d==null){go(r,s,"login");return;}
        if(!d.isAvailable())throw new IllegalArgumentException("Your donor profile must be available before responding.");
        long id=Long.parseLong(p(r,"id"));String response=p(r,"response");
        if(!Set.of("Accepted","Declined").contains(response))throw new IllegalArgumentException("Invalid response.");
        if(!REQUESTS.canRespond(d,id))throw new IllegalArgumentException("This matching request is no longer available.");
        RESPONSES.save(d.getId(),id,response);flash(r,"Your response has been recorded.");go(r,s,"donor");
    }
    protected String failurePage(HttpServletRequest r){return "donor";}
}
