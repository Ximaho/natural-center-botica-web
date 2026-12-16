<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>Descuentos</h1>
<c:if test="${not empty error}"><p class="alert">${error}</p></c:if>
<form class="panel" method="post" action="${ctx}/admin/descuentos"><h3>Nuevo descuento</h3><input type="hidden" name="accion" value="crear">
<label>Producto<select name="producto_id"><c:forEach var="p" items="${productos}"><option value="${p.id}">${p.nombre}</option></c:forEach></select></label>
<div class="row"><label>Porcentaje (1 a 90)<input type="number" name="porcentaje" min="1" max="90" step="0.5" required></label>
<label>Desde<input type="date" name="fecha_inicio" required></label><label>Hasta<input type="date" name="fecha_fin" required></label></div>
<button class="btn">Crear descuento</button></form>
<table><tr><th>Producto</th><th>%</th><th>Desde</th><th>Hasta</th><th>Estado</th><th></th></tr>
<c:forEach var="d" items="${descuentos}"><tr class="${d.activo ? '' : 'off'}"><td>${d.producto}</td><td><fmt:formatNumber value="${d.porcentaje}" maxFractionDigits="2"/>%</td><td>${d.fecha_inicio}</td><td>${d.fecha_fin}</td>
<td>${!d.activo ? 'Desactivado' : (d.vigente ? 'Vigente' : 'Fuera de fechas')}</td>
<td><form class="inline" method="post" action="${ctx}/admin/descuentos"><input type="hidden" name="id" value="${d.id}"><input type="hidden" name="accion" value="${d.activo ? 'desactivar' : 'activar'}">
<button class="link">${d.activo ? 'Desactivar' : 'Activar'}</button></form></td></tr></c:forEach></table>
<%@ include file="footer.jspf" %>
