<%--
  Project: ProjectWebStorefront
  Purpose Details: Public home page of the Tight Lines Tackle Co. fishing gear store (the welcome page in
                   web.xml). Introduces the store; each of the three department cards opens that department's
                   page (Rods & Reels, Line & Lures, Tackle & Accessories).
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.1
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="Fishing gear for every cast"/>
<c:set var="activeNav" value="home"/>
<c:set var="navMode" value="public"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="tl-hero">
  <div class="container py-5">
    <div class="row align-items-center g-5 py-lg-4">
      <div class="col-lg-7">
        <p class="tl-eyebrow">Freshwater &middot; Saltwater &middot; Ice</p>
        <h1 class="display-4 fw-bold lh-1 mb-3">Gear up. Cast out. <span class="tl-accent">Tight lines.</span></h1>
        <p class="lead mb-4">Rods, reels, line and tackle picked by anglers who fish before work and after dinner.</p>
        <div class="d-flex flex-wrap gap-3">
          <a class="btn btn-lg tl-btn-lure px-4" href="${ctx}/shop">Shop the gear</a>
          <c:choose>
            <c:when test="${isAdmin}"><a class="btn btn-lg btn-outline-light px-4" href="${ctx}/dashboard">Open the dashboard</a></c:when>
            <c:otherwise><a class="btn btn-lg btn-outline-light px-4" href="${ctx}/login">Store admin login</a></c:otherwise>
          </c:choose>
        </div>
      </div>
      <div class="col-lg-5 text-center">
        <%-- Original bobber illustration drawn with SVG shapes. --%>
        <svg class="tl-bobber" viewBox="0 0 240 200" role="img" aria-label="A red and white fishing bobber floating on the water">
          <line x1="120" y1="0" x2="120" y2="62" stroke="#e2e8f0" stroke-width="2"/>
          <rect x="114" y="52" width="12" height="18" rx="4" fill="#f8fafc"/>
          <circle cx="120" cy="104" r="38" fill="#f8fafc"/>
          <path d="M82 104 A38 38 0 0 1 158 104 Z" fill="#ef4444"/>
          <rect x="82" y="101" width="76" height="6" fill="#0b2a3c" opacity=".18"/>
          <rect x="113" y="138" width="14" height="20" rx="5" fill="#f8fafc"/>
          <path d="M10 166 q27 -16 55 0 t55 0 t55 0 t55 0" fill="none" stroke="#5eead4" stroke-width="5" stroke-linecap="round"/>
          <path d="M38 186 q27 -14 55 0 t55 0 t55 0" fill="none" stroke="#99f6e4" stroke-width="4" stroke-linecap="round" opacity=".7"/>
        </svg>
      </div>
    </div>
  </div>
  <svg class="tl-wave" viewBox="0 0 1440 70" preserveAspectRatio="none" aria-hidden="true">
    <path d="M0,35 C240,70 480,0 720,35 C960,70 1200,0 1440,35 L1440,70 L0,70 Z" fill="#f4f7f9"/>
  </svg>
</section>

<section class="container py-5">
  <div class="text-center mb-4">
    <p class="tl-eyebrow tl-eyebrow-dark mb-1">Shop by department</p>
    <h2 class="fw-bold">Everything between the dock and the fish</h2>
  </div>
  <%-- Each whole card is a link to its department page. --%>
  <div class="row g-4">
    <div class="col-md-4">
      <a class="tl-category-card" href="${ctx}/rods-and-reels">
        <img class="tl-category-img" src="${ctx}/product-art/combo/red.svg" alt="" width="400" height="300">
        <div class="p-4">
          <h3 class="h5 fw-bold">Rods &amp; reels</h3>
          <p class="text-secondary">Spinning, baitcasting and ultralight setups matched for bass, trout and walleye.</p>
          <span class="tl-category-cta">Shop rods &amp; reels <span aria-hidden="true">&rarr;</span></span>
        </div>
      </a>
    </div>
    <div class="col-md-4">
      <a class="tl-category-card" href="${ctx}/line-and-lures">
        <img class="tl-category-img" src="${ctx}/product-art/lure/firetiger.svg" alt="" width="400" height="300">
        <div class="p-4">
          <h3 class="h5 fw-bold">Line &amp; lures</h3>
          <p class="text-secondary">Braid, fluorocarbon, crankbaits and soft plastics in the colors fish bite.</p>
          <span class="tl-category-cta">Shop line &amp; lures <span aria-hidden="true">&rarr;</span></span>
        </div>
      </a>
    </div>
    <div class="col-md-4">
      <a class="tl-category-card" href="${ctx}/tackle-and-accessories">
        <img class="tl-category-img" src="${ctx}/product-art/tacklebox/sand.svg" alt="" width="400" height="300">
        <div class="p-4">
          <h3 class="h5 fw-bold">Tackle &amp; accessories</h3>
          <p class="text-secondary">Tackle boxes, landing nets, polarized glasses and rain gear for long days out.</p>
          <span class="tl-category-cta">Shop tackle &amp; accessories <span aria-hidden="true">&rarr;</span></span>
        </div>
      </a>
    </div>
  </div>
</section>

<section class="container pb-5">
  <div class="tl-card p-4 d-flex flex-wrap gap-3 align-items-center justify-content-between">
    <div class="d-flex align-items-center gap-3">
      <span class="tl-icon flex-shrink-0">
        <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M2 6h11v10H2z"/><path d="M13 9h4l4 4v3h-8"/><circle cx="6" cy="18" r="2"/><circle cx="17" cy="18" r="2"/></svg>
      </span>
      <div>
        <h2 class="h5 fw-bold mb-1">Free shipping on orders of $75 or more</h2>
        <p class="mb-0 text-secondary">Or pick free store pickup at checkout and grab your gear on the way to the lake.</p>
      </div>
    </div>
    <a class="btn tl-btn-deep px-4" href="${ctx}/shop">Browse all gear</a>
  </div>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
