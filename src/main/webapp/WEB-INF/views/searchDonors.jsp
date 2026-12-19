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
List<Map<String,Object>> donors=(List<Map<String,Object>>)request.getAttribute("donors");
%>
<section class="wrap page-pad"><div class="page-heading"><span class="eyebrow">BLOOD DIRECTORY</span><h1>Find blood near you.</h1><p>Search available donors by blood group and location. Donor details are self-reported. Confirm suitability with qualified medical staff.</p></div>
<form class="filter card" action="<%=base%>/search" method="get"><label class="field"><span>Blood group</span><select name="blood_group"><option value="">All groups</option><% for(String g:View.GROUPS){%><option <%=View.selected(g,request.getParameter("blood_group"))%>><%=g%></option><% }%></select></label><label class="field grow"><span>City, district, state or PIN code</span><input name="location" value="<%=View.h(request.getParameter("location"))%>" placeholder="Search location"></label><button class="btn">Search</button><a class="btn outline" href="<%=base%>/search">Clear</a></form>
<h2 class="results-title">Available donors <span class="count"><%=donors.size()%></span></h2>
<% if(donors.isEmpty()){ %><div class="empty">No matching donors found. Try a wider location or post a blood request.</div><% }else{ %><div class="cards three"><% for(Map<String,Object>d:donors){ %><article class="card result"><span class="blood-badge"><%=View.h(d.get("blood_group"))%></span><h3>Donor #<%=View.h(d.get("id"))%></h3><p><%=View.h(d.get("city"))%>, <%=View.h(d.get("district"))%>, <%=View.h(d.get("state"))%> <%=View.h(d.get("pin"))%></p><span class="good">Available</span><% if(View.yes(d.get("emergency"))){%><div class="fine">Open to emergency requests</div><% }%><a class="btn outline" href="<%=base%>/request">Post request</a></article><% } %></div><% } %>
</section>
</main>
<footer><div class="wrap footer-grid"><div><a class="brand" href="<%=base%>/home"><span class="drop"></span> DropOfPrana</a><p>Connecting compassion with community.</p></div><div><a href="<%=base%>/search">Find blood</a><a href="<%=base%>/register">Become a donor</a><a href="<%=base%>/admin-login">Admin login</a></div></div><div class="wrap footer-bottom">Student project prototype &#183; For demonstration using fictional data only. Not an emergency or clinical service.</div></footer>
</body></html>

