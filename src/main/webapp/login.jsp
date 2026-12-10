<%--
  Project: ProjectWebStorefront
  Purpose Details: Admin web login page. The form POSTs the username and password to LoginServlet, which
                   checks them against the ADMIN_USER table and opens the dashboard on success.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.0
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="pageTitle" value="Admin login"/>
<c:set var="activeNav" value="login"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="tl-login py-5">
  <div class="container">
    <div class="row justify-content-center">
      <div class="col-md-8 col-lg-5">
        <div class="tl-card p-4 p-md-5">
          <p class="tl-eyebrow tl-eyebrow-dark mb-1">Store admin</p>
          <h1 class="h2 fw-bold">Sign in to manage gear</h1>
          <p class="text-secondary">Create, read, update and delete products in the inventory.</p>

          <c:if test="${param.loggedOut eq '1'}">
            <div class="alert alert-success" role="status">You're logged out. Tight lines!</div>
          </c:if>
          <c:if test="${not empty error}">
            <div class="alert alert-danger" role="alert"><c:out value="${error}"/></div>
          </c:if>

          <%-- The field names must match the request parameters LoginServlet reads. --%>
          <form action="${ctx}/login" method="post">
            <div class="mb-3">
              <label class="form-label" for="username">Username</label>
              <input class="form-control form-control-lg" id="username" name="username" autocomplete="username"
                     maxlength="30" required autofocus value="${fn:escapeXml(username)}">
            </div>
            <div class="mb-4">
              <label class="form-label" for="password">Password</label>
              <input class="form-control form-control-lg" id="password" name="password" type="password"
                     autocomplete="current-password" required>
            </div>
            <button class="btn btn-lg tl-btn-lure w-100" type="submit">Log in</button>
          </form>
          <p class="small text-secondary mt-4 mb-0">Course demo: the starter admin account is listed in README.md.</p>
        </div>
      </div>
    </div>
  </div>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
