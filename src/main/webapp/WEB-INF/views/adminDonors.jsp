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
String table=View.s(request.getAttribute("table"));Map<String,Object>counts=(Map<String,Object>)request.getAttribute("counts");List<Map<String,Object>> rows=(List<Map<String,Object>>)request.getAttribute("rows");String[] columns=(String[])request.getAttribute("columns");
%>
<section class="wrap page-pad"><div class="page-heading"><span class="eyebrow">ADMINISTRATION</span><h1>Management dashboard</h1><p>Manage donor accounts, blood requests and donation records.</p></div><div class="dashboard-grid admin-grid"><% for(String t:List.of("donors","blood_requests","donations")){%><a class="card stat <%=t.equals(table)?"selected-card":""%>" href="<%=base%>/admin?table=<%=t%>"><strong><%=counts.get(t)%></strong><span><%=View.label(t)%></span></a><% }%></div><div class="admin-tools"><h2><%=View.label(table)%></h2><form class="inline-search" action="<%=base%>/admin" method="get"><input type="hidden" name="table" value="<%=table%>"><input name="q" placeholder="Search records" value="<%=View.h(request.getParameter("q"))%>"><button class="btn outline small">Search</button></form><a class="btn outline small" href="<%=base%>/csv?table=<%=table%>">Export CSV</a><a class="btn small" href="<%=base%>/edit?table=<%=table%>">Add record</a></div>
<% if(rows.isEmpty()){ %><div class="empty">No records found.</div><% } else { %><div class="table-wrap"><table><thead><tr><% for(String c:columns){%><th><%=View.label(c)%></th><% }%><th>Actions</th></tr></thead><tbody><% for(Map<String,Object>x:rows){%><tr><% for(String c:columns){Object value=x.get(c);if(value instanceof Boolean)value=View.yes(value)?"Yes":"No";%><td><%=View.h(value)%></td><% }%><td><div class="row-actions"><a href="<%=base%>/edit?table=<%=table%>&id=<%=View.h(x.get("id"))%>" class="text-link">Edit</a><a class="danger-link" href="<%=base%>/confirm-delete?table=<%=table%>&id=<%=View.h(x.get("id"))%>">Delete</a></div></td></tr><% }%></tbody></table></div><% } %></section>

</main>
<footer><div class="wrap footer-grid"><div><a class="brand" href="<%=base%>/home"><span class="drop"></span> DropOfPrana</a><p>Connecting compassion with community.</p></div><div><a href="<%=base%>/search">Find blood</a><a href="<%=base%>/register">Become a donor</a><a href="<%=base%>/admin-login">Admin login</a></div></div><div class="wrap footer-bottom">Student project prototype &#183; For demonstration using fictional data only. Not an emergency or clinical service.</div></footer>
</body></html>

