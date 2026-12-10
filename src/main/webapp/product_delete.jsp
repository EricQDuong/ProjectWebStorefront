<%--
  Project: ProjectWebStorefront
  Purpose Details: DELETE page. Step 1 POSTs the chosen product_id (action=review) to ProductDeleteServlet to
                   show the product; step 2 POSTs action=delete to confirm, which removes that row from the
                   PRODUCT table.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.0
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="Delete product"/>
<c:set var="activeNav" value="delete"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="tl-page-head">
  <div class="container">
    <p class="tl-eyebrow mb-1">Admin &middot; Delete</p>
    <h1 class="fw-bold">Remove a product</h1>
    <p>Choose a product, check its details, then confirm. Deleting can't be undone.</p>
  </div>
</section>

<div class="container pb-5">
  <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}"/></div></c:if>

  <%-- Step 1: choose the product (HTTP POST, action=review) --%>
  <div class="tl-card p-4 mb-4">
    <div class="d-flex align-items-center gap-2 mb-3"><span class="tl-step">1</span><h2 class="h5 fw-bold mb-0">Choose a product</h2></div>
    <form action="${ctx}/product_delete" method="post" class="row g-2 align-items-end">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="review">
      <div class="col-md">
        <label class="form-label visually-hidden" for="pickProduct">Product</label>
        <select class="form-select" id="pickProduct" name="productId" required>
          <option value="">Select a product...</option>
          <c:forEach var="option" items="${products}">
            <option value="${option.productId}" ${product.productId eq option.productId ? 'selected' : ''}>
              #${option.productId} - <c:out value="${option.productName}"/> (<c:out value="${option.formattedPrice}"/>)
            </option>
          </c:forEach>
        </select>
      </div>
      <div class="col-md-auto"><button class="btn tl-btn-deep px-4" type="submit">Review product</button></div>
    </form>
  </div>

  <%-- Step 2: confirm (HTTP POST, action=delete) --%>
  <c:choose>
    <c:when test="${not empty product}">
      <div class="tl-danger-zone p-4">
        <div class="d-flex align-items-center gap-2 mb-3">
          <span class="tl-step tl-step-danger">2</span>
          <h2 class="h5 fw-bold mb-0">Delete product #${product.productId}?</h2>
        </div>
        <dl class="row mb-4">
          <dt class="col-sm-3">Name</dt><dd class="col-sm-9"><c:out value="${product.productName}"/></dd>
          <dt class="col-sm-3">Description</dt><dd class="col-sm-9"><c:out value="${product.productDescription}"/></dd>
          <dt class="col-sm-3">Color</dt><dd class="col-sm-9"><span class="tl-swatch me-1" style="background-color: ${product.swatchColor}"></span><c:out value="${product.productColor}"/></dd>
          <dt class="col-sm-3">Size</dt><dd class="col-sm-9"><c:out value="${product.productSize}"/></dd>
          <dt class="col-sm-3">Price</dt><dd class="col-sm-9"><c:out value="${product.formattedPrice}"/></dd>
        </dl>
        <form action="${ctx}/product_delete" method="post" class="d-flex flex-wrap gap-2">
          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
          <input type="hidden" name="action" value="delete">
          <input type="hidden" name="productId" value="${product.productId}">
          <button class="btn btn-danger px-4" type="submit">Yes, delete this product</button>
          <a class="btn btn-outline-secondary" href="${ctx}/product_delete">Cancel</a>
        </form>
      </div>
    </c:when>
    <c:otherwise>
      <div class="tl-card p-4 text-secondary">
        <div class="d-flex align-items-center gap-2"><span class="tl-step tl-step-muted">2</span>
          <span>Review a product above to see its details and confirm the delete.</span></div>
      </div>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
