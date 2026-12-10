<%--
  Project: ProjectWebStorefront
  Purpose Details: READ page. Lists the rows of the PRODUCT table. The search form is sent with HTTP POST to
                   ProductReadServlet to find one product by product_id or several by keyword; each row has
                   Edit and Delete buttons that open the update and delete pages for that product.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.0
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="pageTitle" value="Read products"/>
<c:set var="activeNav" value="read"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="tl-page-head">
  <div class="container">
    <p class="tl-eyebrow mb-1">Admin &middot; Read</p>
    <h1 class="fw-bold">Product inventory</h1>
    <p>${totalCount} products in the <code class="tl-code-light">product</code> table.</p>
  </div>
</section>

<div class="container pb-5">
  <c:if test="${not empty flash}"><div class="alert alert-success" role="status"><c:out value="${flash}"/></div></c:if>

  <%-- Search form (HTTP POST). Fill in an ID to read one row, or a keyword to search several columns. --%>
  <div class="tl-card p-4 mb-4">
    <form action="${ctx}/product_read" method="post" class="row g-3 align-items-end">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <div class="col-sm-4 col-lg-2">
        <label class="form-label" for="productId">Product ID</label>
        <input class="form-control" id="productId" name="productId" type="number" min="1" placeholder="e.g. 3"
               value="${fn:escapeXml(searchId)}">
      </div>
      <div class="col-sm-8 col-lg-6">
        <label class="form-label" for="keyword">or keyword <span class="text-secondary small">(name, description, color or size)</span></label>
        <input class="form-control" id="keyword" name="keyword" type="text" maxlength="60" placeholder="e.g. rod, braid, Firetiger"
               value="${fn:escapeXml(keyword)}">
      </div>
      <div class="col-lg-4 d-flex gap-2">
        <button class="btn tl-btn-deep flex-grow-1" type="submit">Search</button>
        <a class="btn btn-outline-secondary" href="${ctx}/product_read">Show all</a>
        <a class="btn tl-btn-lure" href="${ctx}/product_create">+ New</a>
      </div>
    </form>
    <c:if test="${searched}"><p class="mt-3 mb-0 fw-semibold"><c:out value="${summary}"/></p></c:if>
  </div>

  <div class="tl-card p-0 overflow-hidden">
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0 tl-table">
        <thead>
          <tr>
            <th scope="col">ID<small>product_id</small></th>
            <th scope="col">Name<small>product_name</small></th>
            <th scope="col">Description<small>product_description</small></th>
            <th scope="col">Color<small>product_color</small></th>
            <th scope="col">Size<small>product_size</small></th>
            <th scope="col" class="text-end">Price<small>product_price</small></th>
            <th scope="col" class="text-end">Actions</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="product" items="${products}">
            <tr>
              <td class="text-secondary fw-semibold">#${product.productId}</td>
              <td class="fw-semibold"><c:out value="${product.productName}"/></td>
              <td class="small text-secondary tl-desc"><c:out value="${product.productDescription}"/></td>
              <td class="text-nowrap"><span class="tl-swatch me-1" style="background-color: ${product.swatchColor}"></span><c:out value="${product.productColor}"/></td>
              <td class="text-nowrap"><c:out value="${product.productSize}"/></td>
              <td class="text-end fw-semibold text-nowrap"><c:out value="${product.formattedPrice}"/></td>
              <td class="text-end text-nowrap">
                <%-- Each button is a tiny POST form that opens the update or delete step for this product. --%>
                <form action="${ctx}/product_update" method="post" class="d-inline">
                  <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                  <input type="hidden" name="action" value="load">
                  <input type="hidden" name="productId" value="${product.productId}">
                  <button class="btn btn-sm btn-outline-primary" type="submit">Edit</button>
                </form>
                <form action="${ctx}/product_delete" method="post" class="d-inline">
                  <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                  <input type="hidden" name="action" value="review">
                  <input type="hidden" name="productId" value="${product.productId}">
                  <button class="btn btn-sm btn-outline-danger" type="submit">Delete</button>
                </form>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty products}">
            <tr><td colspan="7" class="text-center text-secondary py-5">No products to show.</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
