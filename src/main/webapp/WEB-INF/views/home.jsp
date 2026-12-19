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


<section class="hero"><div class="wrap hero-grid">
<div class="hero-copy"><span class="eyebrow"><span class="dot"></span> A community built on kindness</span>
<h1>Give blood.<br><span class="red">Give hope.</span><br>Save lives.</h1><p>Connect with voluntary blood donors and find help in your area. One act of generosity can make a meaningful difference.</p>
<div class="actions"><% if(isAdmin){ %><a class="btn" href="<%=base%>/admin">Admin dashboard</a><% }else if(isDonor){ %><a class="btn" href="<%=base%>/donor">My dashboard</a><% }else{ %><a class="btn" href="<%=base%>/register">Become a donor</a><% } %><a class="btn outline" href="<%=base%>/search">Find blood</a></div>
<div class="hero-note">Find donors by blood group and location &#183; Track blood requests</div></div>
<div class="hero-visual"><div class="halo"></div><div class="big-drop"><span>+</span></div><div class="floating-quote"><span class="quote-mark">&#8220;</span><strong>A little of your time can mean a lifetime to someone else.</strong><small>Be someone&#8217;s hope today.</small></div><div class="mini-stamp"><span class="drop"></span> Every drop matters</div></div>
</div></section>
<section class="wrap blood-groups"><div><span class="eyebrow">FIND YOUR MATCH</span><h2>Search by blood group</h2></div><div class="group-list"><% for(String g:View.GROUPS){ %><a href="<%=base%>/search?blood_group=<%=java.net.URLEncoder.encode(g,"UTF-8")%>"><%=g%></a><% } %></div></section>
<section class="section soft"><div class="wrap"><div class="section-heading"><span class="eyebrow">HOW WE HELP</span><h2>Giving and receiving, made simple.</h2><p>Choose the option that fits your needs.</p></div>
<div class="cards three"><article class="card"><span class="card-icon">&#9825;</span><% if(isAdmin){%><h3>Manage donors</h3><p>View, add, update and manage donor accounts.</p><a class="text-link" href="<%=base%>/admin?table=donors">Manage donors</a><% }else if(isDonor){%><h3>Manage your profile</h3><p>Update your details and donation availability.</p><a class="text-link" href="<%=base%>/profile">Edit profile</a><% }else{%><h3>Join as a donor</h3><p>Create an account, log in and complete donor registration. Manage availability and respond to matching requests.</p><a class="text-link" href="<%=base%>/register">Register as donor</a><% } %></article><article class="card"><span class="card-icon">&#8981;</span><h3>Find blood</h3><p>Search available donor listings by blood group and location.</p><a class="text-link" href="<%=base%>/search">Search now</a></article><article class="card"><span class="card-icon">&#10010;</span><h3>Post a request</h3><p>Share your requirement, hospital location and contact preference. No seeker account needed.</p><a class="text-link" href="<%=base%>/request">Request blood</a></article></div></div></section>
<section class="section soft" id="recent-requests">
    <div class="wrap">
        <div class="section-heading">
            <h2>Recent blood requests</h2>
            <p>Blood requests submitted within the last seven days. No login required.</p>
        </div>
        <%
        List<Map<String,Object>> publicRequests=(List<Map<String,Object>>)request.getAttribute("publicRequests");
        if(Boolean.TRUE.equals(request.getAttribute("publicRequestsUnavailable"))){
        %>
        <div class="empty">Blood requests are temporarily unavailable. Please try again later.</div>
        <% }else if(publicRequests==null||publicRequests.isEmpty()){ %>
        <div class="empty">No recent blood requests available.</div>
        <% }else{ %>
        <div class="cards three">
            <% for(Map<String,Object> req:publicRequests){ %>
            <article class="card result public-request">
                <span class="blood-badge"><%=View.h(req.get("blood_group"))%></span>
                <span class="priority <%=View.s(req.get("urgency")).equals("Emergency")?"urgent":""%>"><%=View.h(req.get("urgency"))%></span>
                <h3><%=View.h(req.get("hospital"))%></h3>
                <p><strong>Location:</strong> <%=View.h(req.get("city"))%></p>
                <p><strong>Units needed:</strong> <%=View.h(req.get("units"))%></p>
                <p><strong>Required by:</strong> <%=View.h(req.get("needed_date"))%></p>
                <p><strong>Status:</strong> <%=View.h(req.get("status"))%></p>
                <% if(req.get("public_mobile")!=null){ %>
                    <a class="request-contact" href="tel:<%=View.h(View.s(req.get("public_mobile")).replaceAll("[^0-9+]",""))%>">Call <%=View.h(req.get("public_mobile"))%></a>
                    <small class="fine">Shared with the requester's public contact consent.</small>
                <% }else{ %>
                    <p class="fine">Mobile number not shared publicly.</p>
                <% } %>
                <% if("Open".equals(View.s(req.get("status")))){ %><a class="btn outline small" href="<%=base%>/<%=isDonor?"donor":"login"%>">Donor dashboard</a><% } %>
            </article>
            <% } %>
        </div>
        <% } %>
    </div>
</section>
<section class="wrap quote-section"><div class="quote-banner"><span class="quote-mark">&#8220;</span><blockquote><%=quotes[1]%></blockquote><p>Give when you can. Your willingness to help matters.</p></div></section>
</main>
<footer><div class="wrap footer-grid"><div><a class="brand" href="<%=base%>/home"><span class="drop"></span> DropOfPrana</a><p>Connecting compassion with community.</p></div><div><a href="<%=base%>/search">Find blood</a><a href="<%=base%>/register">Become a donor</a><a href="<%=base%>/admin-login">Admin login</a></div></div><div class="wrap footer-bottom">Student project prototype &#183; For demonstration using fictional data only. Not an emergency or clinical service.</div></footer>
</body></html>

