<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,com.demo.util.*" %>
<%
String v=View.s(request.getAttribute("view"));
String base=request.getContextPath();
String csrf=View.h(session.getAttribute("csrf"));
boolean isAdmin=Boolean.TRUE.equals(session.getAttribute("admin"));
boolean isDonor=session.getAttribute("donorId")!=null;
boolean isUser=session.getAttribute("userId")!=null;
String flash=View.s(session.getAttribute("flash"));session.removeAttribute("flash");
Map<String,Object> record=(Map<String,Object>)request.getAttribute("record"); if(record==null)record=new LinkedHashMap<>();
Fields.Field[] fields=(Fields.Field[])request.getAttribute("fields");
String[] quotes={"A little of your time can mean a lifetime to someone else.","Be the reason someone gets another tomorrow.","Give hope. Give courage. Give blood.","Your kindness can become someone\u2019s second chance.","Every drop carries a promise of hope."};
%>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>DropOfPrana | Blood Donor Management</title><link rel="stylesheet" href="<%=request.getContextPath()%>/assets/styles.css">
</head>
<body>
<header class="header"><div class="wrap nav">
<a class="brand" href="<%=base%>/home"><span class="drop"></span><span>DropOf<span class="red">Prana</span><small>Blood donor network</small></span></a>
<nav id="nav-links">
<a class="<%=v.equals("home")?"current":""%>" href="<%=base%>/home">Home</a><a href="<%=base%>/search">Find blood</a><a href="<%=base%>/request">Request blood</a><a href="<%=base%>/track">Track request</a>
<% if(isAdmin||isUser){ %><a href="<%=base%>/<%=isAdmin?"admin":isDonor?"donor":"register"%>"><%=isAdmin||isDonor?"Dashboard":"Complete registration"%></a><form method="post" action="<%=base%>/<%=isAdmin?"admin-logout":"logout"%>"><input type="hidden" name="csrf" value="<%=csrf%>"><button class="btn outline small">Log out</button></form>
<% }else{ %><a href="<%=base%>/login">Login</a><a class="btn small" href="<%=base%>/register">Become a donor</a><% } %>
</nav></div></header>
<main>
<% if(!flash.isBlank()){ %><div class="wrap"><div class="flash" role="status"><%=View.h(flash)%></div></div><% } %>

<%
String table=View.s(request.getAttribute("table"));
boolean editing=v.equals("edit");
boolean profile=v.equals("profile");
boolean reg=v.equals("register");
boolean req=v.equals("request");
boolean create=record.get("id")==null;
boolean showPassword=profile||(editing&&table.equals("donors"));
String label=reg?"Become a donor":profile?"Edit your profile":req?"Request blood":(create?"Add ":"Edit ")+table.replace('_',' ');
String action=editing?"admin-save":profile?"update-profile":v;
%>
<section class="wrap page-pad"><div class="page-heading"><span class="eyebrow"><%=editing?"ADMINISTRATION":req?"BLOOD REQUEST": "DONOR COMMUNITY"%></span><h1><%=View.h(label)%></h1><p><%=req?"Submit a request without creating an account. Request details are public for seven days; your mobile number is public only if you opt in separately. Use fictional information in this demo.":reg?"You are logged in. Complete your donor profile to join the donor directory immediately. Use fictional information in this demo.":editing?"Manage records in the MySQL database.":"Keep your contact information and availability up to date."%></p></div>
<div class="form-layout"><form class="card form-card" method="post" action="<%=base%>/<%=action%>"><input type="hidden" name="csrf" value="<%=csrf%>"><% if(editing){ %><input type="hidden" name="table" value="<%=View.h(table)%>"><input type="hidden" name="id" value="<%=View.h(record.get("id"))%>"><% } %>
<div class="form-grid"><% if(reg){ %><div class="wide"><p><strong>Account:</strong> <%=View.h(record.get("username"))%> &middot; <%=View.h(record.get("email"))%> &middot; <%=View.h(record.get("mobile"))%></p><p class="fine">These account contact details are already saved. You can edit them in your profile after registration.</p></div><% } %><% for(Fields.Field f:fields){
Object val=record.get(f.name()); if(val==null&&f.type().equals("number")&&!f.required())val="";
if(val==null&&f.name().equals("active")&&create)val=true;
%>
<% if(f.type().equals("checkbox")){ %>
<label class="check wide"><input type="checkbox" name="<%=f.name()%>" value="1" <%=View.yes(val)?"checked":""%> <%=f.required()?"required":""%>><span><%=View.h(f.label())%><%=f.required()?" *":""%></span></label>
<% }else{ %><label class="field"><span><%=View.h(f.label())%><%=f.required()?" *":""%></span>
<% if(f.type().equals("select")){ %><select name="<%=f.name()%>" <%=f.required()?"required":""%>><option value="">Select</option><% for(String opt:f.options()){ %><option value="<%=View.h(opt)%>"<%=View.selected(opt,val)%>><%=View.h(opt)%></option><% } %></select>
<% }else{ %><input name="<%=f.name()%>" type="<%=f.type().equals("decimal")?"number":f.type()%>" value="<%=View.h(val)%>" <%=f.required()?"required":""%> <%=f.type().equals("decimal")?"step='0.1' min='0.1'":f.type().equals("number")?"min='0'":""%> <%=f.name().equals("pin")?"pattern='[0-9]{6}' maxlength='6' inputmode='numeric'":""%>><% } %>
<% if(f.name().equals("mobile")||f.name().equals("email")){ %><small>Must be unique to your donor account.</small><% } %><% if(f.name().equals("dob")){ %><small><%=val==null?"Age will be calculated on the server after saving.":"Age: "+View.h(View.age(val))+" years (saved birth date)"%></small><% } %></label><% } } %>
<% if(showPassword){if(profile){%><label class="field wide"><span>Current password (only for changing password)</span><input name="current_password" type="password" autocomplete="current-password"></label><% } %>
<label class="field"><span><%=reg||create&&!profile?"Password *":"New password (optional)"%></span><input type="password" name="password" minlength="8" maxlength="128" autocomplete="new-password" <%=reg||create&&!profile?"required":""%>></label>
<label class="field"><span>Confirm password</span><input type="password" name="confirm_password" minlength="8" maxlength="128" autocomplete="new-password" <%=reg||create&&!profile?"required":""%>></label><% } %>
<% if(editing&&table.equals("blood_requests")&&View.yes(record.get("public_contact_consent"))){%>
<label class="check wide"><input type="checkbox" name="withdraw_public_contact" value="1"><span>Withdraw the requester's public mobile-number consent</span></label>
<% } %>
</div><% if(reg||profile){ %><p class="fine">By accepting the demo terms you agree to use test data. Your medical eligibility and blood compatibility must be assessed by qualified medical staff. Contact details are not public.</p><% } %>
<div class="actions"><button class="btn" type="submit"><%=req?"Submit request":reg?"Register": "Save changes"%></button><a class="btn outline" href="<%=base%>/<%=editing?"admin?table="+table:profile?"donor":"home"%>">Cancel</a></div></form>
<aside class="side-quote"><span class="quote-mark">&#8220;</span><h2><%=quotes[reg?2:3]%></h2><p><%=req?"For urgent needs, contact the treating hospital directly. This is not an emergency dispatch service.": "Blood donation is an act of compassion. Thank you for being willing to help."%></p></aside></div><% if(editing&&request.getAttribute("responses")!=null){ List<Map<String,Object>> rs=(List<Map<String,Object>>)request.getAttribute("responses"); %><h2 class="results-title">Donor responses</h2><% if(rs.isEmpty()){ %><div class="empty">No donor responses yet.</div><% }else{ %><div class="table-wrap"><table><thead><tr><th>Donor</th><th>Response</th><th>Consented contact</th></tr></thead><tbody><% for(Map<String,Object>x:rs){ %><tr><td>#<%=View.h(x.get("donor_id"))%> &#183; <%=View.h(x.get("full_name"))%></td><td><%=View.h(x.get("response"))%></td><td><%=x.get("shared_contact")==null?"Not shared":View.h(x.get("shared_contact"))%></td></tr><% } %></tbody></table></div><% } } %></section>

</main>
<footer><div class="wrap footer-grid"><div><a class="brand" href="<%=base%>/home"><span class="drop"></span> DropOfPrana</a><p>Connecting compassion with community.</p></div><div><a href="<%=base%>/search">Find blood</a><a href="<%=base%>/register">Become a donor</a><a href="<%=base%>/admin-login">Admin login</a></div></div><div class="wrap footer-bottom">Student project prototype &#183; For demonstration using fictional data only. Not an emergency or clinical service.</div></footer>
</body></html>

