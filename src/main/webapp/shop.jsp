<%--
  Project: ProjectWebStorefront
  Purpose Details: Public "All gear" page. ShopServlet puts the products (all of them, or the search matches)
                   in the request, and this page shows each one as a picture card with an Add to cart button.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.1
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="pageTitle" value="All fishing gear"/>
<c:set var="activeNav" value="shop"/>
<c:set var="navMode" value="public"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="tl-page-head">
  <div class="container">
    <p class="tl-eyebrow mb-1">The tackle shop</p>
    <h1 class="fw-bold">All fishing gear</h1>
    <p>${totalCount} items in stock. Free shipping on orders of $75 or more.</p>
  </div>
</section>

<div class="container pb-5">
  <div class="tl-card p-3 mb-4 d-flex flex-column gap-3">
    <%@ include file="/WEB-INF/jspf/category_chips.jspf" %>
    <%-- Searching only reads data, so this form uses GET and the search ends up in the address bar. --%>
    <form action="${ctx}/shop" method="get" class="row g-2 align-items-center" role="search">
      <div class="col-md">
        <label class="visually-hidden" for="q">Search gear</label>
        <input class="form-control form-control-lg" id="q" name="q" type="search" maxlength="60"
               placeholder="Search by name, color or size - try &quot;rod&quot;, &quot;red&quot; or &quot;Large&quot;" value="${fn:escapeXml(q)}">
      </div>
      <div class="col-md-auto d-flex gap-2">
        <button class="btn btn-lg tl-btn-deep px-4" type="submit">Search</button>
        <c:if test="${not empty q}"><a class="btn btn-lg btn-outline-secondary" href="${ctx}/shop">Clear</a></c:if>
      </div>
    </form>
  </div>

  <c:if test="${not empty q}">
    <p class="text-secondary">${fn:length(products)} result${fn:length(products) == 1 ? '' : 's'} for
      &ldquo;<c:out value="${q}"/>&rdquo;</p>
  </c:if>

  <%@ include file="/WEB-INF/jspf/product_grid.jspf" %>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
