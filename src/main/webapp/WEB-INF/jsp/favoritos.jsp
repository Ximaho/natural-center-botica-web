<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>Mis favoritos</h1>
<c:if test="${empty productos}">
  <p>Aún no has guardado productos. Toca el corazón ♡ de un producto del <a href="${ctx}/catalogo">catálogo</a> para verlo aquí.</p>
</c:if>
<div class="grid"><c:forEach var="p" items="${productos}"><%@ include file="tarjeta-producto.jspf" %></c:forEach></div>
<c:if test="${not empty productos}"><p class="muted">Si un producto se oculta del catálogo deja de verse aquí, y vuelve a aparecer cuando se reactive.</p></c:if>
<%@ include file="footer.jspf" %>
