<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<form class="panel narrow" method="post" action="${ctx}/perfil"><h1>Mi perfil</h1>
<c:if test="${not empty error}"><p class="alert">${error}</p></c:if><c:if test="${not empty ok}"><p class="okbox">${ok}</p></c:if>
<label>Correo<input value="${u.correo}" disabled></label>
<label>Nombre completo<input name="nombre" value="${u.nombre}" required></label>
<label>Teléfono<input name="telefono" value="${u.telefono}"></label>
<label>Dirección<input name="direccion" value="${u.direccion}"></label>
<c:if test="${sessionScope.usuario.rol == 'CLIENTE'}"><label>Barrio<input name="barrio" value="${u.barrio}"></label><label>Municipio<input name="municipio" value="${u.municipio}"></label></c:if>
<label>Nueva contraseña (opcional)<input type="password" name="clave" minlength="6" placeholder="Déjala vacía para no cambiarla"></label>
<button class="btn">Guardar cambios</button></form>
<%@ include file="footer.jspf" %>
