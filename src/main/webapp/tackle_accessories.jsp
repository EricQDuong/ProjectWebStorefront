<%--
  Project: ProjectWebStorefront
  Purpose Details: Tackle & Accessories department page. CategoryServlet (/tackle-and-accessories) loads the
                   tackle boxes, nets, eyewear, apparel and other gear from the PRODUCT table; shoppers can add
                   them to their cart from here.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.0
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="pageTitle" value="Tackle & Accessories"/>
<c:set var="activeNav" value="tackle-and-accessories"/>
<c:set var="navMode" value="public"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="tl-dept-hero tl-dept-tackle">
  <div class="container">
    <div class="row align-items-center g-4">
      <div class="col-lg-7">
        <p class="tl-eyebrow mb-1">Department</p>
        <h1 class="display-5 fw-bold mb-2">Tackle &amp; Accessories</h1>
        <p class="lead mb-3">Tackle boxes, landing nets, polarized glasses and rain gear for long days on the water.
          Everything that keeps a trip organized, dry and comfortable.</p>
        <span class="tl-count-pill">${fn:length(products)} products</span>
      </div>
      <div class="col-lg-5 d-none d-lg-block">
        <img class="tl-dept-img" src="${ctx}/product-art/tacklebox/sand.svg" alt="" width="400" height="300">
      </div>
    </div>
  </div>
</section>

<div class="container pb-5">
  <div class="row g-3 mb-4">
    <div class="col-lg-8"><div class="tl-card p-3 h-100 d-flex align-items-center"><%@ include file="/WEB-INF/jspf/category_chips.jspf" %></div></div>
    <div class="col-lg-4">
      <div class="tl-tip h-100">
        <p class="mb-0"><strong>Angler's tip:</strong> polarized lenses cut surface glare, so you can see weed edges and cruising fish.</p>
      </div>
    </div>
  </div>
  <%@ include file="/WEB-INF/jspf/product_grid.jspf" %>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
