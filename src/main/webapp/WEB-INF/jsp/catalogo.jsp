<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<c:choose>
<c:when test="${empty param.q and empty param.cat and (empty sessionScope.usuario or sessionScope.usuario.rol == 'CLIENTE')}">
<section class="hero">
  <div>
    <h1>Naturaleza para cuidar tu salud</h1>
    <p>Plantas medicinales, suplementos, homeopatía e infusiones. Recoge tu pedido en Andalucía o Bugalagrande, o pídelo a domicilio.</p>
    <a class="btn" href="#productos">Ver productos</a>
  </div>
  <figure class="hero-art">
    <img class="nc" src="${ctx}/img/logo-natural-center.jpg" alt="Casa Naturista Natural Center, el centro de tu salud" width="640" height="425">
    <img class="bo" src="${ctx}/img/logo-botica.jpg" alt="Botica, la esencia de la naturaleza: fórmulas magistrales a base de extracto de plantas medicinales" width="640" height="475">
  </figure>
</section>
<h2 class="titulo-sec" id="productos">Catálogo de productos</h2>
</c:when>
<c:otherwise><h1 id="productos">Catálogo de productos</h1></c:otherwise>
</c:choose>
<form class="filtros" method="get" action="${ctx}/catalogo">
  <input name="q" value="${param.q}" placeholder="Buscar producto...">
  <select name="cat"><option value="">Todas las categorías</option>
    <c:forEach var="k" items="${categorias}"><option value="${k.id}" ${param.cat == k.id ? 'selected' : ''}>${k.icono} ${k.nombre}</option></c:forEach></select>
  <button class="btn">Buscar</button></form>
<c:if test="${empty productos}"><p>No se encontraron productos.</p></c:if>
<div class="grid"><c:forEach var="p" items="${productos}"><article class="card">
  <c:if test="${p.descuento_pct > 0}"><span class="badge">-${p.descuento_pct}%</span></c:if>
  <a href="${ctx}/producto?id=${p.id}"><div class="img"><c:choose><c:when test="${not empty p.imagen_url}"><img src="${p.imagen_url}" alt="${p.nombre}"></c:when><c:otherwise>${p.icono}</c:otherwise></c:choose></div></a>
  <small>${p.categoria}</small><h3>${p.nombre}</h3><p class="muted">${p.presentacion}</p>
  <p class="price"><fmt:formatNumber value="${p.precio_final}" type="currency" currencySymbol="$" maxFractionDigits="0"/>
    <c:if test="${p.descuento_pct > 0}"><s><fmt:formatNumber value="${p.precio}" type="currency" currencySymbol="$" maxFractionDigits="0"/></s></c:if></p>
  <p class="${p.stock > 0 ? 'ok' : 'no'}">${p.stock > 0 ? 'Disponible' : 'Agotado'}</p>
  <c:if test="${p.stock > 0 and (empty sessionScope.usuario or sessionScope.usuario.rol == 'CLIENTE')}"><form method="post" action="${ctx}/carrito"><input type="hidden" name="accion" value="agregar"><input type="hidden" name="id" value="${p.id}">
    <input class="qty" type="number" name="cantidad" value="1" min="1" max="${p.stock}"><button class="btn">Agregar</button></form></c:if>
</article></c:forEach></div>
<%@ include file="footer.jspf" %>
