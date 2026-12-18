<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>${base == '/vendedor/reportes' ? 'Ventas de mi sucursal' : 'Reporte de ventas'}</h1>
<form class="filtros" method="get" action="${ctx}${base}">
  <label>Desde<input type="date" name="desde" value="${param.desde}"></label>
  <label>Hasta<input type="date" name="hasta" value="${param.hasta}"></label>
  <button class="btn">Filtrar</button>
  <c:if test="${not empty param.desde or not empty param.hasta}"><a href="${ctx}${base}">Quitar filtro</a></c:if>
</form>
<c:if test="${not empty error}"><p class="alert">${error}</p></c:if>

<c:if test="${empty error}">
  <h2>${base == '/vendedor/reportes' ? 'Ventas' : 'Ventas por sucursal'}</h2>
  <c:set var="granTotal" value="0"/><c:set var="granPedidos" value="0"/><c:set var="maxVenta" value="0"/>
  <c:forEach var="s" items="${porSucursal}">
    <c:set var="granTotal" value="${granTotal + s.total}"/><c:set var="granPedidos" value="${granPedidos + s.pedidos}"/>
    <c:if test="${s.total > maxVenta}"><c:set var="maxVenta" value="${s.total}"/></c:if>
  </c:forEach>
  <div class="tablewrap"><table>
    <tr><th>Sucursal</th><th>Pedidos</th><th>Total vendido</th><th>Participación</th></tr>
    <c:forEach var="s" items="${porSucursal}">
      <tr><td>${s.sucursal}</td><td>${s.pedidos}</td>
        <td><fmt:formatNumber value="${s.total}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td>
        <td><div class="bar"><span style="width:${granTotal > 0 ? s.total * 100 / granTotal : 0}%"></span></div>
          <small><fmt:formatNumber value="${granTotal > 0 ? s.total * 100 / granTotal : 0}" maxFractionDigits="0"/>%</small></td></tr>
    </c:forEach>
    <tr class="tot"><td>Total</td><td>${granPedidos}</td>
      <td colspan="2"><fmt:formatNumber value="${granTotal}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td></tr>
  </table></div>

  <h2>Productos más vendidos</h2>
  <c:if test="${empty topProductos}"><p>No hay ventas en este rango de fechas.</p></c:if>
  <c:if test="${not empty topProductos}">
    <div class="tablewrap"><table>
      <tr><th>#</th><th>Producto</th><th>Unidades</th><th>Valor vendido</th></tr>
      <c:forEach var="p" items="${topProductos}" varStatus="st">
        <tr><td>${st.count}</td><td>${p.nombre}</td><td>${p.unidades}</td>
          <td><fmt:formatNumber value="${p.valor}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td></tr>
      </c:forEach>
    </table></div>
  </c:if>
  <p class="muted">No se cuentan los pedidos CANCELADOS. Sin fechas, el reporte incluye todos los pedidos.</p>
</c:if>
<%@ include file="footer.jspf" %>
