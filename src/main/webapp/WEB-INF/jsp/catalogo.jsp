<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>Catálogo de productos</h1>
<form class="filtros" method="get" action="${ctx}/catalogo">
  <input name="q" value="<c:out value='${param.q}'/>" placeholder="Buscar producto..." aria-label="Buscar producto">
  <select name="cat" aria-label="Categoría"><option value="">Todas las categorías</option>
    <c:forEach var="k" items="${categorias}"><option value="${k.id}" ${param.cat == k.id ? 'selected' : ''}>${k.icono} <c:out value="${k.nombre}"/></option></c:forEach></select>
  <button class="btn">Buscar</button></form>
<c:if test="${empty productos}"><p>No se encontraron productos.</p></c:if>
<div class="grid"><c:forEach var="p" items="${productos}"><%@ include file="tarjeta-producto.jspf" %></c:forEach></div>
<%@ include file="footer.jspf" %>
