<%--
  Project: ProjectWebStorefront
  Purpose Details: CREATE page. An admin fills in the product form, which is sent with HTTP POST to
                   ProductCreateServlet and saved as a new row in the PRODUCT table.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.0
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="Create product"/>
<c:set var="activeNav" value="create"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="tl-page-head">
  <div class="container">
    <p class="tl-eyebrow mb-1">Admin &middot; Create</p>
    <h1 class="fw-bold">Add a product</h1>
    <p>Fill in every column. Derby assigns the <code class="tl-code-light">product_id</code> automatically.</p>
  </div>
</section>

<div class="container pb-5">
  <div class="row g-4">
    <div class="col-lg-8">
      <div class="tl-card p-4">
        <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}"/></div></c:if>
        <form action="${ctx}/product_create" method="post" class="row g-3">
          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
          <%@ include file="/WEB-INF/jspf/product_fields.jspf" %>
          <div class="col-12 d-flex flex-wrap gap-2 pt-2">
            <button class="btn tl-btn-lure px-4" type="submit">Create product</button>
            <a class="btn btn-outline-secondary" href="${ctx}/product_read">Cancel</a>
          </div>
        </form>
      </div>
    </div>
    <div class="col-lg-4">
      <div class="tl-card p-4">
        <h2 class="h6 fw-bold">What happens when you save</h2>
        <ol class="small text-secondary ps-3 mb-0">
          <li>The form is sent with <strong>HTTP POST</strong> to <code>ProductCreateServlet</code>.</li>
          <li>Each field is checked against the column limits (name 60, description 255, color 30, size 30 characters).</li>
          <li><code>ProductsDAO.insert()</code> runs <code>INSERT INTO product ...</code> with a PreparedStatement.</li>
          <li>You land on the product list with the new ID.</li>
        </ol>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
