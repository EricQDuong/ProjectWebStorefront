<%--
  Project: ProjectWebStorefront
  Purpose Details: Friendly error page (mapped in web.xml) for missing pages (404), expired forms (403) and
                   server errors (500). When the Derby database is locked by another program it explains how
                   to free it instead of showing a stack trace.
  Course: CMPSC 221
  Author: Eric Duong
  Date Developed: 12/10/2026
  Last Date Changed: 12/10/2026
  Revision: 1.0
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%
    // Look through the error's causes for a database problem so the page can give specific advice.
    Throwable problem = (Throwable) request.getAttribute("jakarta.servlet.error.exception");
    core.DatabaseUnavailableException dbProblem = null;
    for (Throwable t = problem; t != null && dbProblem == null; t = (t.getCause() == t ? null : t.getCause())) {
        if (t instanceof core.DatabaseUnavailableException) {
            dbProblem = (core.DatabaseUnavailableException) t;
        }
    }
    pageContext.setAttribute("dbProblem", dbProblem);
%>
<c:set var="status" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:set var="pageTitle" value="Something went wrong"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="container py-5">
  <div class="row justify-content-center">
    <div class="col-lg-8">
      <div class="tl-card p-4 p-md-5">
        <c:choose>
          <c:when test="${not empty dbProblem}">
            <p class="tl-eyebrow tl-eyebrow-dark mb-1">Database unavailable</p>
            <h1 class="h3 fw-bold">The store can't reach its database right now</h1>
            <p class="text-secondary"><c:out value="${dbProblem.message}"/></p>
            <c:if test="${dbProblem.lockedByAnotherProgram}">
              <ol class="text-secondary">
                <li>In IntelliJ, open the <strong>Database</strong> tool window.</li>
                <li>Select the <strong>storefrontdb</strong> connection and click <strong>Disconnect</strong> (the red square).</li>
                <li>Come back and reload this page. Embedded Derby allows only one program to open the database at a time.</li>
              </ol>
            </c:if>
          </c:when>
          <c:when test="${status == 404}">
            <p class="tl-eyebrow tl-eyebrow-dark mb-1">404 &middot; Not found</p>
            <h1 class="h3 fw-bold">That page swam away</h1>
            <p class="text-secondary">We couldn't find <code><c:out value="${requestScope['jakarta.servlet.error.request_uri']}"/></code>.</p>
          </c:when>
          <c:when test="${status == 403}">
            <p class="tl-eyebrow tl-eyebrow-dark mb-1">403 &middot; Form expired</p>
            <h1 class="h3 fw-bold">That form can't be accepted</h1>
            <p class="text-secondary"><c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
          </c:when>
          <c:otherwise>
            <p class="tl-eyebrow tl-eyebrow-dark mb-1">Error <c:out value="${status}"/></p>
            <h1 class="h3 fw-bold">Something went wrong</h1>
            <p class="text-secondary">The server couldn't finish that request. The details are in the Tomcat log in IntelliJ.</p>
          </c:otherwise>
        </c:choose>
        <div class="d-flex flex-wrap gap-2 mt-4">
          <a class="btn tl-btn-lure" href="${ctx}/">Back to the store</a>
          <c:if test="${isAdmin}"><a class="btn btn-outline-secondary" href="${ctx}/dashboard">Dashboard</a></c:if>
        </div>
      </div>
    </div>
  </div>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
