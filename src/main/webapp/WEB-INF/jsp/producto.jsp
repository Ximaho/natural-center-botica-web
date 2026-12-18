<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<a href="${ctx}/catalogo">← Volver al catálogo</a>
<section class="detalle">
  <div class="img big"><%@ include file="imagen.jspf" %></div>
  <div><small><c:out value="${p.categoria}" /></small>
    <h1><c:out value="${p.nombre}" /></h1>
    <p><c:out value="${p.descripcion}" /></p>
    <p class="muted">Presentación: <c:out value="${p.presentacion}" /></p>
    <p class="price big">
      <fmt:formatNumber value="${p.precio_final}" type="currency" currencySymbol="$" maxFractionDigits="0" />
      <c:if test="${p.descuento_pct > 0}"><s>
          <fmt:formatNumber value="${p.precio}" type="currency" currencySymbol="$" maxFractionDigits="0" />
        </s> <span class="badge s">-${p.descuento_pct}%</span></c:if>
    </p>
    <h3>Existencias por sucursal</h3>
    <ul>
      <c:forEach var="e" items="${existencias}">
        <li><c:out value="${e.nombre}" />: <b class="${e.stock > 0 ? 'ok' : 'no'}">${e.stock > 0 ? e.stock : 'Agotado'}${e.stock > 0 ? ' unidades' : ''}</b></li>
      </c:forEach>
    </ul>
    <div class="acciones">
      <c:if test="${p.stock > 0 and (empty sessionScope.usuario or sessionScope.usuario.rol == 'CLIENTE')}">
        <form method="post" action="${ctx}/carrito"><input type="hidden" name="accion" value="agregar"><input
            type="hidden" name="id" value="${p.id}">
          <input class="qty" type="number" name="cantidad" value="1" min="1" max="${p.stock}" aria-label="Cantidad"><button class="btn">Agregar al carrito</button>
        </form>
      </c:if>
      <c:choose>
        <c:when test="${sessionScope.usuario.rol == 'CLIENTE'}">
          <form method="post" action="${ctx}/favoritos">
            <input type="hidden" name="accion" value="alternar"><input type="hidden" name="id" value="${p.id}">
            <input type="hidden" name="volver" value="<c:out value='${volver}'/>">
            <button class="btn ghost ${esFavorito ? 'on' : ''}" aria-pressed="${esFavorito}">${esFavorito ? '♥ Quitar de favoritos' : '♡ Guardar en favoritos'}</button>
          </form>
        </c:when>
        <c:when test="${empty sessionScope.usuario}"><a href="${ctx}/login">♡ Inicia sesión para guardar en favoritos</a></c:when>
      </c:choose>
    </div>
  </div>
</section>
<%@ include file="footer.jspf" %>
