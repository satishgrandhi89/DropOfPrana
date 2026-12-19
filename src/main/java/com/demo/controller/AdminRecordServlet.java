package com.demo.controller;
import com.demo.dao.RecordDAO;import com.demo.util.*;import javax.servlet.*;import javax.servlet.http.*;import java.io.*;import java.sql.SQLException;import java.util.*;
public final class AdminRecordServlet extends BaseServlet {
    protected void get(HttpServletRequest r,HttpServletResponse s)throws IOException,ServletException,SQLException{
        if(!admin(r)){go(r,s,"admin-login");return;}
        String t=table(r),id=p(r,"id");r.setAttribute("table",t);RecordDAO<?> records=dao(t);
        boolean confirm=r.getServletPath().equals("/confirm-delete");
        Map<String,Object> rec=id.isEmpty()&&!confirm?new LinkedHashMap<>():map(records.findById(Long.parseLong(id)));
        if(rec==null){s.sendError(404);return;}
        r.setAttribute("record",rec);
        if(confirm){view(r,s,"confirm-delete");return;}
        r.setAttribute("fields",Fields.fields(t,true));
        if(t.equals("blood_requests")&&!id.isEmpty())r.setAttribute("responses",maps(RESPONSES.forRequest(Long.parseLong(id))));
        view(r,s,"edit");
    }
    protected void post(HttpServletRequest r,HttpServletResponse s)throws IOException,SQLException{
        if(!admin(r)){s.sendError(403);return;}
        String t=table(r),id=p(r,"id");RecordDAO<?> records=dao(t);
        if(r.getServletPath().equals("/admin-delete")){
            if(!p(r,"confirmed").equals("yes")){s.sendError(400,"Deletion must be confirmed");return;}
            records.delete(Long.parseLong(id));flash(r,"Record deleted.");
        }else if(r.getServletPath().equals("/admin-save")){
            Map<String,Object> data=FormValidator.values(r,Fields.fields(t,true));
            if(t.equals("donors")&&(id.isEmpty()||!p(r,"password").isEmpty()))data.put("password_hash",FormValidator.newPassword(r));
            if(t.equals("donations")&&DONORS.findById(((Number)data.get("donor_id")).longValue())==null)
                throw new IllegalArgumentException("Select a registered donor ID.");
            if(t.equals("blood_requests")){
                if(id.isEmpty()){
                    data.put("tracking_code",UUID.randomUUID().toString().replace("-",""));
                    data.put("public_contact_consent",false);
                }else{
                    var oldRequest=REQUESTS.findById(Long.parseLong(id));
                    if(oldRequest==null){s.sendError(404);return;}
                    // An administrator may withdraw consent, but may not turn it on or
                    // transfer an existing permission to a different mobile number.
                    if(p(r,"withdraw_public_contact").equals("1")||!Objects.equals(oldRequest.text("contact"),data.get("contact")))
                        data.put("public_contact_consent",false);
                }
            }
            records.saveFields(id,data);flash(r,"Record saved.");
        }else{s.sendError(405);return;}
        go(r,s,"admin?table="+t);
    }
    protected String failurePage(HttpServletRequest r){String t=p(r,"table");return Set.of("donors","blood_requests","donations").contains(t)?"admin?table="+t:"admin";}
}
