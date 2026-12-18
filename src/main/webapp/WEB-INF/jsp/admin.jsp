<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>Administración de productos</h1>
<c:if test="${not empty ok}"><p class="okbox" role="status"><c:out value="${ok}" /></p></c:if>
<c:if test="${not empty error}"><p class="alert" role="alert"><c:out value="${error}" /></p></c:if>
<form class="panel" method="post" action="${ctx}/admin">
    <h3><c:choose><c:when test="${empty ed.id}">Nuevo producto</c:when><c:otherwise>Editar producto #${ed.id}</c:otherwise></c:choose></h3>
    <input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" value="${ed.id}">
    <label>Nombre<input name="nombre" value="<c:out value='${ed.nombre}'/>" maxlength="100" required></label>
    <label>Descripción<textarea name="descripcion" rows="2" maxlength="2000"><c:out value="${ed.descripcion}" /></textarea></label>
    <div class="row"><label>Presentación<input name="presentacion" value="<c:out value='${ed.presentacion}'/>" maxlength="60"></label>
        <label>Categoría<select name="categoria_id" required>
                <c:forEach var="k" items="${categorias}">
                    <option value="${k.id}" ${ed.categoria_id==k.id ? 'selected' : '' }><c:out value="${k.nombre}" /></option>
                </c:forEach>
            </select></label>
    </div>
    <div class="row"><label>Precio (COP)<input type="number" step="100" min="0" name="precio"
                value="<c:out value='${ed.precio}'/>" required></label>
    </div>
    <label>Imagen (URL o ruta, opcional)<input id="imagen_url" name="imagen_url" value="<c:out value='${ed.imagen_url}'/>"
            maxlength="255" placeholder="https://... o img/productos/archivo.svg"></label>
    <img id="vista" class="vista" alt="Vista previa de la imagen" hidden>
    <h4 class="sub">Stock por sucursal</h4>
    <div class="row">
        <c:forEach var="s" items="${sucursales}"><label>Stock <c:out value="${s.ciudad}" /><input type="number" min="0"
                    max="1000000" name="stock_${s.id}"
                    value="<c:out value='${empty stocks[s.id] ? 0 : stocks[s.id]}'/>"></label></c:forEach>
    </div>
    <div class="acciones">
        <button class="btn">${empty ed.id ? 'Crear producto' : 'Guardar cambios'}</button>
        <c:if test="${not empty ed}"><a href="${ctx}/admin">${empty ed.id ? 'Limpiar' : 'Cancelar'}</a></c:if>
    </div>
</form>
<table class="responsive">
    <thead>
        <tr>
            <th>#</th>
            <th>Producto</th>
            <th>Precio</th>
            <th>Desc.</th>
            <th>Stock por sucursal</th>
            <th>Estado</th>
            <th></th>
        </tr>
    </thead>
    <c:forEach var="p" items="${productos}">
        <tr class="${p.activo ? '' : 'off'}">
            <td data-label="#">${p.id}</td>
            <td data-label="Producto"><span class="thumb"><%@ include file="imagen.jspf" %></span> <c:out value="${p.nombre}" /></td>
            <td data-label="Precio">
                <fmt:formatNumber value="${p.precio}" type="currency" currencySymbol="$" maxFractionDigits="0" />
            </td>
            <td data-label="Desc.">${p.descuento_pct}%</td>
            <td data-label="Stock"><c:out value="${stockDetalle[p.id]}" default="Sin registro" /> <small>(total ${p.stock})</small></td>
            <td data-label="Estado">${p.activo ? 'Visible' : 'Oculto'}</td>
            <td class="acc"><a href="${ctx}/admin?editar=${p.id}">Editar</a>
                <form class="inline" method="post" action="${ctx}/admin"
                    <c:if test="${p.activo}">onsubmit="return confirm('¿Ocultar este producto del catálogo? Los pedidos anteriores no se afectan y puedes reactivarlo después.');"</c:if>>
                    <input type="hidden" name="id" value="${p.id}"><input type="hidden" name="accion"
                        value="${p.activo ? 'ocultar' : 'activar'}"><button class="link">${p.activo ? 'Eliminar' : 'Reactivar'}</button></form>
            </td>
        </tr>
    </c:forEach>
</table>
<script>
    (function () {
        var i = document.getElementById('imagen_url'), v = document.getElementById('vista'), ctx = '${ctx}';
        function act() {
            var u = i.value.trim();
            if (!u) { v.hidden = true; return; }
            v.hidden = false;
            v.src = /^https?:\/\//.test(u) ? u : ctx + (u.charAt(0) === '/' ? '' : '/') + u;
        }
        i.addEventListener('input', act);
        v.onerror = function () { v.hidden = true; };
        act();
    })();
</script>
<%@ include file="footer.jspf" %>
