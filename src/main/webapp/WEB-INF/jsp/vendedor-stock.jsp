<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>Existencias por sucursal</h1>
<p class="muted">Solo consulta. Para cambiar el stock, pídelo al administrador.</p>
<div class="tablewrap"><table>
<tr><th>Producto</th><th>Presentación</th>
<c:forEach var="s" items="${sucursales}"><th>${s.nombre}<c:if test="${s.id == miSucursal}"><br><small>(mi sucursal)</small></c:if></th></c:forEach></tr>
<c:forEach var="p" items="${productos}"><tr><td>${p.nombre}</td><td>${p.presentacion}</td>
<c:forEach var="q" items="${p.stocks}"><td class="${q > 0 ? 'ok' : 'no'}">${q > 0 ? q : 'Agotado'}</td></c:forEach></tr></c:forEach>
</table></div>
<%@ include file="footer.jspf" %>
