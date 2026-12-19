package com.demo.controller;

import com.demo.dao.*;
import com.demo.model.*;
import com.demo.util.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.sql.SQLException;
import java.util.*;

public abstract class BaseServlet extends HttpServlet {
    protected static final DonorDAO DONORS=new DonorDAO();
    protected static final BloodRequestDAO REQUESTS=new BloodRequestDAO();
    protected static final DonationDAO DONATIONS=new DonationDAO();
    protected static final ResponseDAO RESPONSES=new ResponseDAO();
    protected static final AdminDAO ADMINS=new AdminDAO();
    protected static String p(HttpServletRequest request,String key){return FormValidator.param(request,key);}
    protected static void flash(HttpServletRequest r,String message){r.getSession().setAttribute("flash",message);}
    protected static void go(HttpServletRequest r,HttpServletResponse s,String path)throws IOException{s.sendRedirect(r.getContextPath()+"/"+path);}
    protected static boolean admin(HttpServletRequest r){return Boolean.TRUE.equals(r.getSession().getAttribute("admin"));}
    protected static Donor account(HttpServletRequest r)throws SQLException{
        if(admin(r))return null;
        Object id=r.getSession().getAttribute("userId");
        Donor account=id instanceof Long n?DONORS.findActiveAccount(n):null;
        if(account==null){r.getSession().removeAttribute("userId");r.getSession().removeAttribute("donorId");}
        return account;
    }
    protected static Donor donor(HttpServletRequest r)throws SQLException{
        Donor account=account(r);
        return account!=null&&account.isRegistered()?account:null;
    }
    protected static void setAccountSession(HttpServletRequest r,Donor d){
        r.getSession().setAttribute("userId",d.getId());
        if(d.isRegistered())r.getSession().setAttribute("donorId",d.getId());
        else r.getSession().removeAttribute("donorId");
    }
    protected static Map<String,Object> map(Entity e){return e==null?null:e.toMap();}
    protected static List<Map<String,Object>> maps(List<? extends Entity> entries){return entries.stream().map(Entity::toMap).toList();}
    protected static RecordDAO<?> dao(String table){
        return switch(table){case "blood_requests"->REQUESTS;case "donations"->DONATIONS;case "donors"->DONORS;default->throw new IllegalArgumentException("Unknown section");};
    }
    protected static String table(HttpServletRequest r){
        String t=p(r,"table");
        if(t.isEmpty())return "donors";
        if(!Set.of("donors","blood_requests","donations").contains(t))throw new IllegalArgumentException("Unknown section");
        return t;
    }
    protected static void view(HttpServletRequest r,HttpServletResponse s,String v)throws ServletException,IOException{
        String jsp=switch(v){
            case "home"->"home";case "signup"->"signup";case "register"->"register";case "login"->"login";case "admin-login"->"adminLogin";
            case "donor"->"dashboard";case "profile"->"profile";case "request"->"bloodRequest";case "search"->"searchDonors";
            case "track"->"trackRequest";case "certificate"->"certificate";case "edit"->"adminEdit";case "confirm-delete"->"confirmDelete";
            case "admin"->switch(table(r)){case "blood_requests"->"adminRequests";case "donations"->"adminDonations";default->p(r,"table").isEmpty()?"adminDashboard":"adminDonors";};
            default->"error";
        };
        r.setAttribute("view",v);
        r.getRequestDispatcher("/WEB-INF/views/"+jsp+".jsp").forward(r,s);
    }
    private static void init(HttpServletRequest r,HttpServletResponse s)throws UnsupportedEncodingException{
        r.setCharacterEncoding("UTF-8");s.setCharacterEncoding("UTF-8");
        s.setHeader("X-Content-Type-Options","nosniff");s.setHeader("X-Frame-Options","DENY");s.setHeader("Referrer-Policy","no-referrer");s.setHeader("Cache-Control","no-store");
        s.setHeader("Content-Security-Policy","default-src 'self'; script-src 'none'; style-src 'self'; img-src 'self'; form-action 'self'; base-uri 'self'; frame-ancestors 'none'");
        if(r.getSession().getAttribute("csrf")==null)r.getSession().setAttribute("csrf",UUID.randomUUID().toString());
    }
    @Override protected final void doGet(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException{init(r,s);execute(r,s,false);}
    @Override protected final void doPost(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException{
        init(r,s);
        if(!p(r,"csrf").equals(r.getSession().getAttribute("csrf"))){s.sendError(403,"Invalid form token");return;}
        execute(r,s,true);
    }
    private void execute(HttpServletRequest r,HttpServletResponse s,boolean post)throws ServletException,IOException{
        try{if(post)post(r,s);else get(r,s);}
        catch(IllegalArgumentException e){
            if(post){flash(r,e.getMessage()==null?"Check your form values.":e.getMessage());go(r,s,failurePage(r));}
            else s.sendError(400,"Invalid request");
        }
        catch(SQLException e){
            getServletContext().log("Database operation failed",e);
            if(post){flash(r,"Unable to save or retrieve data. Check duplicate usernames, related records and database settings.");go(r,s,failurePage(r));}
            else{r.setAttribute("error","Database unavailable. Check MySQL setup and configuration.");view(r,s,"error");}
        }
    }
    protected String failurePage(HttpServletRequest r){return "home";}
    protected void get(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException,SQLException{s.sendError(405);}
    protected void post(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException,SQLException{s.sendError(405);}
}
