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
Map<String,Object>d=(Map<String,Object>)request.getAttribute("profile");List<Map<String,Object>> requests=(List<Map<String,Object>>)request.getAttribute("requests");List<Map<String,Object>> donations=(List<Map<String,Object>>)request.getAttribute("donations");
%>
<section class="wrap page-pad"><div class="dashboard-heading"><div><span class="eyebrow">DONOR DASHBOARD</span><h1>Welcome, <%=View.h(d.get("full_name"))%>.</h1><p>Thank you for being part of the DropOfPrana community. Your age: <%=View.h(View.age(d.get("dob")))%> years.</p></div><a class="btn outline" href="<%=base%>/profile">Edit profile</a></div>
<div class="dashboard-grid"><div class="card stat"><span class="blood-badge"><%=View.h(d.get("blood_group"))%></span><span>Blood group</span></div><div class="card stat"><strong><%=View.yes(d.get("available"))?"Available":"Unavailable"%></strong><span>Donation availability</span></div><div class="card stat"><strong><%=View.yes(d.get("active"))?"Active":"Inactive"%></strong><span>Account status</span></div><div class="card stat"><strong><%=donations.stream().filter(x->"Completed".equals(View.s(x.get("status")))).count()%></strong><span>Completed donations</span></div></div>
<div class="donor-quote"><span>&#8220;</span><strong><%=quotes[4]%></strong></div>
<h2 class="results-title">In-website notifications</h2><div class="card"><strong><%=requests.size()%> matching open request(s) near you</strong><p class="fine">Requests are matched using your listed blood group, city/district and emergency preference. Clinical matching and eligibility are determined by qualified medical staff.</p></div>
<h2 class="results-title">Matching requests</h2><% if(requests.isEmpty()){ %><div class="empty">No matching open requests right now.</div><% }else{ %><div class="cards three"><% for(Map<String,Object>x:requests){ %><article class="card result"><span class="blood-badge"><%=View.h(x.get("blood_group"))%></span><span class="priority <%=View.s(x.get("urgency")).equals("Emergency")?"urgent":""%>"><%=View.h(x.get("urgency"))%></span><h3><%=View.h(x.get("hospital"))%></h3><p><%=View.h(x.get("city"))%> &#183; <%=View.h(x.get("units"))%> unit(s)</p><p>Needed by <%=View.h(x.get("needed_date"))%></p><% if(x.get("response")!=null){%><p>Response: <strong><%=View.h(x.get("response"))%></strong></p><% }if(x.get("shared_contact")!=null){%><p>Consented contact: <%=View.h(x.get("shared_contact"))%></p><% }%><form class="actions" action="<%=base%>/respond" method="post"><input type="hidden" name="csrf" value="<%=csrf%>"><input type="hidden" name="id" value="<%=View.h(x.get("id"))%>"><button class="btn small" name="response" value="Accepted" <%=View.yes(d.get("available"))?"":"disabled"%>>Accept</button><button class="btn outline small" name="response" value="Declined" <%=View.yes(d.get("available"))?"":"disabled"%>>Decline</button></form></article><% } %></div><% } %>
<h2 class="results-title">Donation history</h2><% if(donations.isEmpty()){ %><div class="empty">No donation records yet.</div><% }else{ %><div class="table-wrap"><table><thead><tr><th>Date</th><th>Location</th><th>Units</th><th>Status</th><th>Record</th></tr></thead><tbody><% for(Map<String,Object>x:donations){%><tr><td><%=View.h(x.get("donation_date"))%></td><td><%=View.h(x.get("location"))%></td><td><%=View.h(x.get("units"))%></td><td><%=View.h(x.get("status"))%></td><td><% if("Completed".equals(View.s(x.get("status")))){%><a class="text-link" href="<%=base%>/certificate?id=<%=View.h(x.get("id"))%>">Print record</a><% }%></td></tr><% }%></tbody></table></div><% }%>
<h2 class="results-title">Donor guidance and support</h2><div class="card"><p>Consult a qualified healthcare professional for eligibility, compatibility, safe donation procedures and any medical questions. Update your consent and availability via your profile. For account help, contact the project administrator.</p></div></section>
</main>
<footer><div class="wrap footer-grid"><div><a class="brand" href="<%=base%>/home"><span class="drop"></span> DropOfPrana</a><p>Connecting compassion with community.</p></div><div><a href="<%=base%>/search">Find blood</a><a href="<%=base%>/register">Become a donor</a><a href="<%=base%>/admin-login">Admin login</a></div></div><div class="wrap footer-bottom">Student project prototype &#183; For demonstration using fictional data only. Not an emergency or clinical service.</div></footer>
</body></html>

