<%--
  Project: ProjectWebStorefront
  Purpose Details: Admin dashboard shown after logging in. Displays inventory statistics from DashboardServlet,
                   links to the four CRUD pages, the newest products, and the live PRODUCT table structure.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.0
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="Dashboard"/>
<c:set var="activeNav" value="dashboard"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="tl-page-head">
  <div class="container">
    <p class="tl-eyebrow mb-1">Store dashboard</p>
    <h1 class="fw-bold">Welcome back, <c:out value="${sessionScope.adminUser}"/></h1>
    <p>Manage the fishing gear in the Derby <code class="tl-code-light">product</code> table.</p>
  </div>
</section>

<div class="container pb-5">
  <c:if test="${not empty flash}"><div class="alert alert-success"><c:out value="${flash}"/></div></c:if>

  <%-- Inventory statistics --%>
  <div class="row g-3 mb-4">
    <div class="col-6 col-lg-3"><div class="tl-card tl-stat p-3 h-100">
      <div class="tl-stat-label">Products</div><div class="tl-stat-value">${productCount}</div>
      <div class="small text-secondary">rows in the product table</div>
    </div></div>
    <div class="col-6 col-lg-3"><div class="tl-card tl-stat p-3 h-100">
      <div class="tl-stat-label">Average price</div><div class="tl-stat-value"><c:out value="${averagePrice}"/></div>
      <div class="small text-secondary">across all products</div>
    </div></div>
    <div class="col-6 col-lg-3"><div class="tl-card tl-stat p-3 h-100">
      <div class="tl-stat-label">Lowest price</div>
      <div class="tl-stat-value"><c:out value="${empty cheapest ? '-' : cheapest.formattedPrice}"/></div>
      <div class="small text-secondary text-truncate"><c:out value="${cheapest.productName}"/></div>
    </div></div>
    <div class="col-6 col-lg-3"><div class="tl-card tl-stat p-3 h-100">
      <div class="tl-stat-label">Highest price</div>
      <div class="tl-stat-value"><c:out value="${empty priciest ? '-' : priciest.formattedPrice}"/></div>
      <div class="small text-secondary text-truncate"><c:out value="${priciest.productName}"/></div>
    </div></div>
  </div>

  <%-- The four CRUD pages --%>
  <h2 class="h5 fw-bold mb-3">Manage products</h2>
  <div class="row g-3 mb-4">
    <div class="col-sm-6 col-lg-3">
      <a class="tl-action" href="${ctx}/product_create">
        <span class="tl-verb tl-verb-create">Create</span>
        <span class="h5 fw-bold mt-1">Add a product</span>
        <span class="small text-secondary flex-grow-1">Fill in a form to INSERT a new row.</span>
        <span class="tl-action-link">product_create.jsp &rarr;</span>
      </a>
    </div>
    <div class="col-sm-6 col-lg-3">
      <a class="tl-action" href="${ctx}/product_read">
        <span class="tl-verb tl-verb-read">Read</span>
        <span class="h5 fw-bold mt-1">View &amp; search</span>
        <span class="small text-secondary flex-grow-1">List every product, or SELECT by ID or keyword.</span>
        <span class="tl-action-link">product_read.jsp &rarr;</span>
      </a>
    </div>
    <div class="col-sm-6 col-lg-3">
      <a class="tl-action" href="${ctx}/product_update">
        <span class="tl-verb tl-verb-update">Update</span>
        <span class="h5 fw-bold mt-1">Edit a product</span>
        <span class="small text-secondary flex-grow-1">Pick a product and UPDATE any of its details.</span>
        <span class="tl-action-link">product_update.jsp &rarr;</span>
      </a>
    </div>
    <div class="col-sm-6 col-lg-3">
      <a class="tl-action" href="${ctx}/product_delete">
        <span class="tl-verb tl-verb-delete">Delete</span>
        <span class="h5 fw-bold mt-1">Remove a product</span>
        <span class="small text-secondary flex-grow-1">Review a product, then DELETE it for good.</span>
        <span class="tl-action-link">product_delete.jsp &rarr;</span>
      </a>
    </div>
  </div>

  <div class="row g-4">
    <%-- Newest products --%>
    <div class="col-lg-7">
      <div class="tl-card p-4 h-100">
        <div class="d-flex justify-content-between align-items-center mb-3">
          <h2 class="h5 fw-bold mb-0">Newest products</h2>
          <a class="small" href="${ctx}/product_read">See all</a>
        </div>
        <div class="table-responsive">
          <table class="table align-middle mb-0">
            <thead><tr><th>ID</th><th>Name</th><th>Color</th><th class="text-end">Price</th></tr></thead>
            <tbody>
              <c:forEach var="product" items="${newest}">
                <tr>
                  <td class="text-secondary">#${product.productId}</td>
                  <td class="fw-semibold"><c:out value="${product.productName}"/></td>
                  <td><span class="tl-swatch me-1" style="background-color: ${product.swatchColor}"></span><c:out value="${product.productColor}"/></td>
                  <td class="text-end"><c:out value="${product.formattedPrice}"/></td>
                </tr>
              </c:forEach>
              <c:if test="${empty newest}"><tr><td colspan="4" class="text-center text-secondary py-4">No products yet.</td></tr></c:if>
            </tbody>
          </table>
        </div>
      </div>
    </div>
    <%-- Live table structure, read from Derby's metadata --%>
    <div class="col-lg-5">
      <div class="tl-card p-4 h-100">
        <h2 class="h5 fw-bold">Database</h2>
        <p class="small text-secondary mb-2">Embedded Apache Derby, folder:</p>
        <p class="tl-path mb-3"><c:out value="${dbFolder}"/></p>
        <p class="small text-secondary mb-2">Columns of the <code class="tl-code">product</code> table:</p>
        <ul class="list-unstyled mb-0 tl-columns">
          <c:forEach var="column" items="${columns}"><li><code><c:out value="${column}"/></code></li></c:forEach>
        </ul>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
