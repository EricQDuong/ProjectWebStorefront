<%--
  Project: ProjectWebStorefront
  Purpose Details: Simulated checkout page. The shopper enters contact details, picks standard shipping,
                   express shipping or store pickup, and (when shipping) an address. The form is sent with
                   HTTP POST to CheckoutServlet, which re-checks everything and works out the final total. No
                   payment details are asked for or taken.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.0
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="pageTitle" value="Checkout"/>
<c:set var="activeNav" value="cart"/>
<c:set var="navMode" value="public"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="tl-page-head">
  <div class="container">
    <p class="tl-eyebrow mb-1">Checkout</p>
    <h1 class="fw-bold">Almost on the water</h1>
    <p>Tell us who the order is for and how you'd like to get it.</p>
  </div>
</section>

<div class="container pb-5">
  <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}"/></div></c:if>

  <form action="${ctx}/checkout" method="post" id="checkoutForm">
    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
    <div class="row g-4">
      <div class="col-lg-7 d-flex flex-column gap-4">

        <div class="tl-card p-4">
          <h2 class="h5 fw-bold mb-3"><span class="tl-step me-2">1</span>Contact</h2>
          <div class="row g-3">
            <div class="col-md-6">
              <label class="form-label" for="fullName">Full name</label>
              <input class="form-control ${not empty form.errors.fullName ? 'is-invalid' : ''}" id="fullName" name="fullName"
                     maxlength="60" required autocomplete="name" value="${fn:escapeXml(form.values.fullName)}">
              <div class="invalid-feedback"><c:out value="${form.errors.fullName}"/></div>
            </div>
            <div class="col-md-6">
              <label class="form-label" for="email">Email</label>
              <input class="form-control ${not empty form.errors.email ? 'is-invalid' : ''}" id="email" name="email" type="email"
                     maxlength="100" required autocomplete="email" value="${fn:escapeXml(form.values.email)}">
              <div class="invalid-feedback"><c:out value="${form.errors.email}"/></div>
            </div>
          </div>
        </div>

        <div class="tl-card p-4">
          <h2 class="h5 fw-bold mb-3"><span class="tl-step me-2">2</span>Delivery</h2>
          <c:if test="${not empty form.errors.shippingMethod}"><div class="text-danger small mb-2"><c:out value="${form.errors.shippingMethod}"/></div></c:if>
          <div class="d-flex flex-column gap-2">
            <c:forEach var="method" items="${methods}">
              <c:set var="methodTotals" value="${totalsByMethod[method]}"/>
              <label class="tl-option">
                <input class="form-check-input mt-0" type="radio" name="shippingMethod" value="${method}"
                       data-shipping="${methodTotals.shippingLabel}" data-total="${methodTotals.formattedTotal}"
                       ${form.values.shippingMethod eq method.name() ? 'checked' : ''}>
                <span class="flex-grow-1">
                  <span class="fw-semibold d-block"><c:out value="${method.label}"/></span>
                  <span class="small text-secondary"><c:out value="${method.detail}"/></span>
                </span>
                <span class="fw-semibold"><c:out value="${methodTotals.shippingLabel}"/></span>
              </label>
            </c:forEach>
          </div>
        </div>

        <div class="tl-card p-4" id="addressCard">
          <h2 class="h5 fw-bold mb-1"><span class="tl-step me-2">3</span>Shipping address</h2>
          <p class="small text-secondary mb-3" id="pickupNote">Not needed for store pickup.</p>
          <div class="row g-3">
            <div class="col-12">
              <label class="form-label" for="street">Street address</label>
              <input class="form-control tl-address ${not empty form.errors.street ? 'is-invalid' : ''}" id="street" name="street"
                     maxlength="100" autocomplete="street-address" value="${fn:escapeXml(form.values.street)}">
              <div class="invalid-feedback"><c:out value="${form.errors.street}"/></div>
            </div>
            <div class="col-md-5">
              <label class="form-label" for="city">City</label>
              <input class="form-control tl-address ${not empty form.errors.city ? 'is-invalid' : ''}" id="city" name="city"
                     maxlength="50" autocomplete="address-level2" value="${fn:escapeXml(form.values.city)}">
              <div class="invalid-feedback"><c:out value="${form.errors.city}"/></div>
            </div>
            <div class="col-md-3">
              <label class="form-label" for="state">State</label>
              <select class="form-select tl-address ${not empty form.errors.state ? 'is-invalid' : ''}" id="state" name="state" autocomplete="address-level1">
                <c:forEach var="code" items="${states}">
                  <option ${form.values.state eq code ? 'selected' : ''}>${code}</option>
                </c:forEach>
              </select>
              <div class="invalid-feedback"><c:out value="${form.errors.state}"/></div>
            </div>
            <div class="col-md-4">
              <label class="form-label" for="zip">ZIP code</label>
              <input class="form-control tl-address ${not empty form.errors.zip ? 'is-invalid' : ''}" id="zip" name="zip"
                     maxlength="10" inputmode="numeric" autocomplete="postal-code" value="${fn:escapeXml(form.values.zip)}">
              <div class="invalid-feedback"><c:out value="${form.errors.zip}"/></div>
            </div>
          </div>
        </div>

        <div class="tl-card p-4">
          <h2 class="h5 fw-bold mb-2"><span class="tl-step me-2">4</span>Payment</h2>
          <div class="tl-demo-note">
            <strong>Simulated checkout.</strong> This is a class demo store, so no card details are needed and
            nothing is charged. Placing the order shows your confirmation and total.
          </div>
        </div>
      </div>

      <div class="col-lg-5">
        <div class="tl-card p-4 tl-summary">
          <h2 class="h5 fw-bold mb-3">Order summary</h2>
          <ul class="list-unstyled mb-3">
            <c:forEach var="line" items="${lines}">
              <li class="d-flex align-items-center gap-3 py-2 border-bottom">
                <img class="tl-mini-thumb" src="${ctx}/${line.product.imageUrl}" alt="" width="64" height="48">
                <span class="flex-grow-1 small"><span class="fw-semibold d-block"><c:out value="${line.product.productName}"/></span>
                  Qty ${line.quantity} &times; <c:out value="${line.product.formattedPrice}"/></span>
                <span class="fw-semibold small"><c:out value="${line.formattedLineTotal}"/></span>
              </li>
            </c:forEach>
          </ul>
          <dl class="tl-totals mb-3">
            <div><dt>Subtotal</dt><dd><c:out value="${totals.formattedSubtotal}"/></dd></div>
            <div><dt>Shipping</dt><dd id="summaryShipping"><c:out value="${totals.shippingLabel}"/></dd></div>
            <div><dt>Estimated tax (6%)</dt><dd><c:out value="${totals.formattedTax}"/></dd></div>
            <div class="tl-total"><dt>Total</dt><dd id="summaryTotal"><c:out value="${totals.formattedTotal}"/></dd></div>
          </dl>
          <button class="btn btn-lg tl-btn-lure w-100" type="submit">Place order &middot; <span id="buttonTotal"><c:out value="${totals.formattedTotal}"/></span></button>
          <a class="btn btn-link w-100 mt-2 text-secondary" href="${ctx}/cart">&larr; Back to cart</a>
        </div>
      </div>
    </div>
  </form>
</div>

<script>
  // Keep the summary in step with the delivery choice (the server recalculates everything when the order is placed),
  // and only require an address when the order is shipped.
  (function () {
    var radios = document.querySelectorAll('input[name="shippingMethod"]');
    var addressFields = document.querySelectorAll('.tl-address');
    function refresh() {
      var picked = document.querySelector('input[name="shippingMethod"]:checked');
      if (!picked) { return; }
      document.getElementById('summaryShipping').textContent = picked.dataset.shipping;
      document.getElementById('summaryTotal').textContent = picked.dataset.total;
      document.getElementById('buttonTotal').textContent = picked.dataset.total;
      var pickup = picked.value === 'PICKUP';
      document.getElementById('addressCard').classList.toggle('tl-muted', pickup);
      document.getElementById('pickupNote').classList.toggle('fw-semibold', pickup);
      addressFields.forEach(function (field) { field.required = !pickup; });
    }
    radios.forEach(function (radio) { radio.addEventListener('change', refresh); });
    refresh();
  })();
</script>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
