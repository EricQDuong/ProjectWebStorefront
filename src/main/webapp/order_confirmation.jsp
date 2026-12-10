<%--
  Project: ProjectWebStorefront
  Purpose Details: Order confirmation after the simulated checkout: order number, delivery estimate, the items
                   bought and the final total. Shown by OrderConfirmationServlet from the receipt kept in the
                   shopper's session.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.0
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="Order confirmed"/>
<c:set var="activeNav" value="cart"/>
<c:set var="navMode" value="public"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="container py-5">
  <div class="row justify-content-center">
    <div class="col-lg-9">
      <div class="tl-card p-4 p-md-5">
        <div class="d-flex align-items-center gap-3 mb-4">
          <span class="tl-check" aria-hidden="true">
            <svg width="30" height="30" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><path d="M20 6 9 17l-5-5"/></svg>
          </span>
          <div>
            <p class="tl-eyebrow tl-eyebrow-dark mb-0">Order confirmed</p>
            <h1 class="h3 fw-bold mb-0">Thanks, <c:out value="${order.firstName}"/>! Tight lines.</h1>
          </div>
        </div>

        <div class="row g-3 mb-4">
          <div class="col-sm-6 col-xl-3"><div class="tl-meta"><span>Order number</span><strong><c:out value="${order.orderNumber}"/></strong></div></div>
          <div class="col-sm-6 col-xl-3"><div class="tl-meta"><span>Placed</span><strong><c:out value="${order.formattedPlacedAt}"/></strong></div></div>
          <div class="col-sm-6 col-xl-3"><div class="tl-meta"><span><c:out value="${order.shippingMethod.label}"/></span><strong><c:out value="${order.deliveryEstimate}"/></strong></div></div>
          <div class="col-sm-6 col-xl-3"><div class="tl-meta"><span>Total</span><strong><c:out value="${order.totals.formattedTotal}"/></strong></div></div>
        </div>

        <div class="row g-4">
          <div class="col-md-7">
            <h2 class="h6 fw-bold text-uppercase text-secondary">Items (${order.itemCount})</h2>
            <ul class="list-unstyled mb-0">
              <c:forEach var="line" items="${order.lines}">
                <li class="d-flex align-items-center gap-3 py-2 border-bottom">
                  <img class="tl-mini-thumb" src="${ctx}/${line.product.imageUrl}" alt="" width="64" height="48">
                  <span class="flex-grow-1 small"><span class="fw-semibold d-block"><c:out value="${line.product.productName}"/></span>
                    Qty ${line.quantity} &times; <c:out value="${line.product.formattedPrice}"/></span>
                  <span class="fw-semibold small"><c:out value="${line.formattedLineTotal}"/></span>
                </li>
              </c:forEach>
            </ul>
          </div>
          <div class="col-md-5">
            <h2 class="h6 fw-bold text-uppercase text-secondary">Payment summary</h2>
            <dl class="tl-totals mb-4">
              <div><dt>Subtotal</dt><dd><c:out value="${order.totals.formattedSubtotal}"/></dd></div>
              <div><dt>Shipping</dt><dd><c:out value="${order.totals.shippingLabel}"/></dd></div>
              <div><dt>Estimated tax (6%)</dt><dd><c:out value="${order.totals.formattedTax}"/></dd></div>
              <div class="tl-total"><dt>Total</dt><dd><c:out value="${order.totals.formattedTotal}"/></dd></div>
            </dl>
            <h2 class="h6 fw-bold text-uppercase text-secondary">${order.pickup ? 'Pickup' : 'Ship to'}</h2>
            <p class="small mb-0">
              <c:out value="${order.fullName}"/><br>
              <c:choose>
                <c:when test="${order.pickup}">Tight Lines Tackle Co. store counter</c:when>
                <c:otherwise><c:out value="${order.street}"/><br><%-- one c:out, because trim-directive-whitespaces would drop a lone space between two tags --%><c:out value="${order.city}, ${order.state} ${order.zip}"/></c:otherwise>
              </c:choose><br>
              <span class="text-secondary"><c:out value="${order.email}"/></span>
            </p>
          </div>
        </div>

        <div class="tl-demo-note mt-4">This was a simulated checkout for a class demo store: no payment was taken and nothing will ship.</div>
        <div class="d-flex flex-wrap gap-2 mt-4">
          <a class="btn tl-btn-lure" href="${ctx}/shop">Keep shopping</a>
          <a class="btn btn-outline-secondary" href="${ctx}/">Back to home</a>
        </div>
      </div>
    </div>
  </div>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
