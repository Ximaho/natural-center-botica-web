<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>Existencias de mi sucursal</h1><p class="muted">${sucursal}</p>
<table><tr><th>Producto</th><th>Presentación</th><th>Stock</th></tr>
<c:forEach var="p" items="${productos}"><tr><td>${p.nombre}</td><td>${p.presentacion}</td>
<td><form class="inline" method="post" action="${ctx}/vendedor/stock"><input type="hidden" name="id" value="${p.id}">
<input class="qty" type="number" min="0" name="cantidad" value="${p.stock}"><button class="btn">Guardar</button></form></td></tr></c:forEach></table>
<%@ include file="footer.jspf" %>
