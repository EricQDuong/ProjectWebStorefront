<%--
  Project: ProjectWebStorefront
  Purpose Details: UPDATE page. Step 1 POSTs the chosen product_id (action=load) to ProductUpdateServlet to fill
                   the form; step 2 POSTs the edited fields (action=save), which update that row of the
                   PRODUCT table.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.0
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="pageTitle" value="Update product"/>
<c:set var="activeNav" value="update"/>
<c:set var="editing" value="${not empty form and not empty form.values.productId}"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="tl-page-head">
  <div class="container">
    <p class="tl-eyebrow mb-1">Admin &middot; Update</p>
    <h1 class="fw-bold">Edit a product</h1>
    <p>Pick a product, change any of its details, and save. The <code class="tl-code-light">product_id</code> stays the same.</p>
  </div>
</section>

<div class="container pb-5">
  <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}"/></div></c:if>

  <%-- Step 1: choose the product (HTTP POST, action=load) --%>
  <div class="tl-card p-4 mb-4">
    <div class="d-flex align-items-center gap-2 mb-3"><span class="tl-step">1</span><h2 class="h5 fw-bold mb-0">Choose a product</h2></div>
    <form action="${ctx}/product_update" method="post" class="row g-2 align-items-end">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="load">
      <div class="col-md">
        <label class="form-label visually-hidden" for="pickProduct">Product</label>
        <select class="form-select" id="pickProduct" name="productId" required>
          <option value="">Select a product...</option>
          <c:forEach var="product" items="${products}">
            <option value="${product.productId}" ${form.values.productId eq product.productId.toString() ? 'selected' : ''}>
              #${product.productId} - <c:out value="${product.productName}"/> (<c:out value="${product.formattedPrice}"/>)
            </option>
          </c:forEach>
        </select>
      </div>
      <div class="col-md-auto"><button class="btn tl-btn-deep px-4" type="submit">Load product</button></div>
    </form>
  </div>

  <%-- Step 2: edit and save (HTTP POST, action=save) --%>
  <c:choose>
    <c:when test="${editing}">
      <div class="tl-card p-4">
        <div class="d-flex align-items-center gap-2 mb-3">
          <span class="tl-step">2</span>
          <h2 class="h5 fw-bold mb-0">Editing product #<c:out value="${form.values.productId}"/></h2>
        </div>
        <form action="${ctx}/product_update" method="post" class="row g-3">
          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
          <input type="hidden" name="action" value="save">
          <input type="hidden" name="productId" value="${fn:escapeXml(form.values.productId)}">
          <%@ include file="/WEB-INF/jspf/product_fields.jspf" %>
          <div class="col-12 d-flex flex-wrap gap-2 pt-2">
            <button class="btn tl-btn-lure px-4" type="submit">Save changes</button>
            <a class="btn btn-outline-secondary" href="${ctx}/product_update">Cancel</a>
          </div>
        </form>
      </div>
    </c:when>
    <c:otherwise>
      <div class="tl-card p-4 text-secondary">
        <div class="d-flex align-items-center gap-2"><span class="tl-step tl-step-muted">2</span>
          <span>Load a product above and its details will appear here, ready to edit.</span></div>
      </div>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
