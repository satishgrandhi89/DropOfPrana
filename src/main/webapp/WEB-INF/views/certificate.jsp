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

<% Map<String,Object>c=(Map<String,Object>)request.getAttribute("certificate");Map<String,Object>d=(Map<String,Object>)request.getAttribute("profile");%><section class="wrap page-pad narrow"><% if(c==null){%><div class="empty">No completed donation record exists.</div><% }else{%><article class="certificate card"><span class="drop large"></span><span class="eyebrow">DROPOFPRANA &#183; DONATION RECORD</span><h1>Thank you.</h1><p>Presented to</p><h2><%=View.h(d.get("full_name"))%></h2><p>In appreciation of your recorded donation at <%=View.h(c.get("location"))%> on <%=View.h(c.get("donation_date"))%>.</p><p>&#8220;<%=quotes[3]%>&#8221;</p><p class="fine">Demo record, not an official medical certificate.</p><p class="print-instructions fine">To print or save as PDF, use your browser's Print command (Ctrl+P or Command+P).</p></article><% }%></section>
</main>
<footer><div class="wrap footer-grid"><div><a class="brand" href="<%=base%>/home"><span class="drop"></span> DropOfPrana</a><p>Connecting compassion with community.</p></div><div><a href="<%=base%>/search">Find blood</a><a href="<%=base%>/register">Become a donor</a><a href="<%=base%>/admin-login">Admin login</a></div></div><div class="wrap footer-bottom">Student project prototype &#183; For demonstration using fictional data only. Not an emergency or clinical service.</div></footer>
</body></html>

