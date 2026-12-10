<%--
  Project: ProjectWebStorefront
  Purpose Details: Shopping cart page. Lists each item with its picture, current price and quantity (change it
                   or remove it with HTTP POST forms to CartServlet) and an order summary with subtotal,
                   shipping, estimated tax and total, plus the Check out button.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.0
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="Your cart"/>
<c:set var="activeNav" value="cart"/>
<c:set var="navMode" value="public"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="tl-page-head">
  <div class="container">
    <p class="tl-eyebrow mb-1">Checkout</p>
    <h1 class="fw-bold">Your cart</h1>
    <p>${cartCount} item${cartCount == 1 ? '' : 's'}</p>
  </div>
</section>

<div class="container pb-5">
  <c:if test="${not empty flash}"><div class="tl-toast mb-4" role="status"><c:out value="${flash}"/></div></c:if>
  <c:if test="${not empty notice}"><div class="alert alert-warning" role="status"><c:out value="${notice}"/></div></c:if>

  <c:choose>
    <c:when test="${empty lines}">
      <div class="tl-card p-5 text-center">
        <svg width="56" height="56" viewBox="0 0 24 24" fill="none" stroke="#0f766e" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="9" cy="20" r="1.5"/><circle cx="18" cy="20" r="1.5"/><path d="M2.5 3h3l2.4 11.2a2 2 0 0 0 2 1.6h7.7a2 2 0 0 0 2-1.5L21.5 7H6.3"/></svg>
        <h2 class="h4 fw-bold mt-3">Your cart is empty</h2>
        <p class="text-secondary">Find something for your next trip.</p>
        <div class="d-flex flex-wrap justify-content-center gap-2">
          <a class="btn tl-btn-lure" href="${ctx}/rods-and-reels">Rods &amp; Reels</a>
          <a class="btn tl-btn-lure" href="${ctx}/line-and-lures">Line &amp; Lures</a>
          <a class="btn tl-btn-lure" href="${ctx}/tackle-and-accessories">Tackle &amp; Accessories</a>
        </div>
      </div>
    </c:when>
    <c:otherwise>
      <div class="row g-4">
        <div class="col-lg-8">
          <div class="tl-card overflow-hidden">
            <c:forEach var="line" items="${lines}">
              <div class="tl-cart-line">
                <img class="tl-cart-thumb" src="${ctx}/${line.product.imageUrl}" alt="" width="120" height="90">
                <div class="flex-grow-1">
                  <div class="d-flex justify-content-between gap-3">
                    <div>
                      <h2 class="h6 fw-bold mb-1"><c:out value="${line.product.productName}"/></h2>
                      <div class="small text-secondary">
                        <span class="tl-swatch me-1" style="background-color: ${line.product.swatchColor}"></span><c:out value="${line.product.productColor}"/>
                        &middot; <c:out value="${line.product.productSize}"/> &middot; <c:out value="${line.product.formattedPrice}"/> each
                      </div>
                    </div>
                    <div class="fw-bold text-nowrap"><c:out value="${line.formattedLineTotal}"/></div>
                  </div>
                  <div class="d-flex flex-wrap align-items-center gap-2 mt-2">
                    <%-- Change the quantity (0 removes the item). --%>
                    <form action="${ctx}/cart" method="post" class="d-flex align-items-center gap-2">
                      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                      <input type="hidden" name="action" value="update">
                      <input type="hidden" name="productId" value="${line.product.productId}">
                      <label class="small text-secondary" for="qty-${line.product.productId}">Qty</label>
                      <input class="form-control form-control-sm tl-qty-input" id="qty-${line.product.productId}" name="quantity"
                             type="number" min="0" max="${maxPerItem}" value="${line.quantity}">
                      <button class="btn btn-sm btn-outline-secondary" type="submit">Update</button>
                    </form>
                    <form action="${ctx}/cart" method="post" class="m-0">
                      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                      <input type="hidden" name="action" value="remove">
                      <input type="hidden" name="productId" value="${line.product.productId}">
                      <button class="btn btn-sm btn-link text-danger text-decoration-none" type="submit">Remove</button>
                    </form>
                  </div>
                </div>
              </div>
            </c:forEach>
          </div>
          <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mt-3">
            <a class="btn btn-outline-secondary" href="${ctx}/shop">&larr; Keep shopping</a>
            <form action="${ctx}/cart" method="post" class="m-0">
              <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
              <input type="hidden" name="action" value="clear">
              <button class="btn btn-link text-secondary" type="submit">Empty cart</button>
            </form>
          </div>
        </div>

        <div class="col-lg-4">
          <div class="tl-card p-4 tl-summary">
            <h2 class="h5 fw-bold mb-3">Order summary</h2>
            <dl class="tl-totals mb-3">
              <div><dt>Subtotal</dt><dd><c:out value="${totals.formattedSubtotal}"/></dd></div>
              <div><dt>Standard shipping</dt><dd><c:out value="${totals.shippingLabel}"/></dd></div>
              <div><dt>Estimated tax (6%)</dt><dd><c:out value="${totals.formattedTax}"/></dd></div>
              <div class="tl-total"><dt>Total</dt><dd><c:out value="${totals.formattedTotal}"/></dd></div>
            </dl>
            <c:choose>
              <c:when test="${not empty totals.amountToFreeShipping}">
                <p class="tl-ship-note">Add <strong><c:out value="${totals.amountToFreeShipping}"/></strong> more to get free standard shipping.</p>
              </c:when>
              <c:otherwise>
                <p class="tl-ship-note tl-ship-free">You've earned free standard shipping.</p>
              </c:otherwise>
            </c:choose>
            <a class="btn btn-lg tl-btn-lure w-100" href="${ctx}/checkout">Check out</a>
            <p class="small text-secondary mt-3 mb-0">Express shipping and free store pickup are on the next page.</p>
          </div>
        </div>
      </div>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
