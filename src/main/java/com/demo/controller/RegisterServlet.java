package com.demo.controller;
import com.demo.model.Donor;import com.demo.util.*;import javax.servlet.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;import java.util.*;

/** Both GET and POST require a logged-in, active account; no admin approval. */
public final class RegisterServlet extends BaseServlet {
    private Donor registrationAccount(HttpServletRequest r,HttpServletResponse s)throws SQLException,IOException{
        if(admin(r)){go(r,s,"admin");return null;}
        Donor d=account(r);
        if(d==null){flash(r,"Please log in or create an account before registering as a donor.");go(r,s,"login");return null;}
        if(d.isRegistered()){setAccountSession(r,d);go(r,s,"donor");return null;}
        return d;
    }
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException,SQLException{
        Donor d=registrationAccount(r,s);if(d==null)return;
        Map<String,Object> record=new LinkedHashMap<>(d.toMap());
        record.put("available",true);
        r.setAttribute("fields",Fields.DONOR_REGISTRATION);r.setAttribute("record",record);view(r,s,"register");
    }
    protected void post(HttpServletRequest r,HttpServletResponse s)throws IOException,SQLException{
        Donor d=registrationAccount(r,s);if(d==null)return;
        Map<String,Object> data=FormValidator.values(r,Fields.DONOR_REGISTRATION);
        if(DONORS.completeRegistration(d.getId(),data)!=1){
            Donor current=account(r);
            if(current!=null&&current.isRegistered()){setAccountSession(r,current);go(r,s,"donor");return;}
            throw new IllegalArgumentException("Unable to complete registration. Please sign in again.");
        }
        r.getSession().setAttribute("donorId",d.getId());
        flash(r,"Donor registration successful. Your profile is active immediately and available donors appear in search.");go(r,s,"donor");
    }
    protected String failurePage(HttpServletRequest r){return "register";}
}
