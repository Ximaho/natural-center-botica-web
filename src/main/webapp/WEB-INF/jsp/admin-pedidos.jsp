<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>${base == '/vendedor/pedidos' ? 'Pedidos de mi sucursal' : 'Pedidos de clientes'}</h1>
<c:if test="${empty pedidos}"><p>Aún no hay pedidos.</p></c:if>
<c:if test="${not empty pedidos}"><table><tr><th>#</th><th>Fecha</th><th>Cliente</th><th>Sucursal</th><th>Entrega</th><th>Total</th><th>Estado</th></tr>
<c:forEach var="p" items="${pedidos}"><tr><td>${p.id}</td><td>${p.fecha.toString().substring(0,16)}</td><td>${p.cliente}</td><td>${p.sucursal}</td>
<td>${p.tipo_entrega}<c:if test="${p.tipo_entrega == 'DOMICILIO'}"><br><small>${p.direccion_entrega}</small></c:if></td>
<td><fmt:formatNumber value="${p.total}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td>
<td><form class="inline" method="post" action="${ctx}${base}"><input type="hidden" name="id" value="${p.id}">
<select name="estado" style="width:auto" ${p.estado == 'CANCELADO' ? 'disabled' : ''}><c:forEach var="e" items="${estados}"><option ${e == p.estado ? 'selected' : ''}>${e}</option></c:forEach></select>
<button class="btn" ${p.estado == 'CANCELADO' ? 'disabled' : ''}>Guardar</button></form></td></tr></c:forEach></table>
<p class="muted">Marca cada pedido como LISTO cuando esté alistado y ENTREGADO cuando se despache. Al marcarlo como CANCELADO, las unidades vuelven al inventario de su sucursal. Un pedido cancelado ya no se puede cambiar.</p></c:if>
<%@ include file="footer.jspf" %>
