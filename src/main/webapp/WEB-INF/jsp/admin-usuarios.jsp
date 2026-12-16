<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>Usuarios</h1>
<c:if test="${not empty error}"><p class="alert">${error}</p></c:if>
<form class="panel" method="post" action="${ctx}/admin/usuarios"><h3>Crear administrador o vendedor</h3><input type="hidden" name="accion" value="crear">
<div class="row"><label>Nombre<input name="nombre" required></label><label>Correo<input type="email" name="correo" required></label></div>
<div class="row"><label>Contraseña<input type="password" name="clave" minlength="6" required></label>
<label>Rol<select name="rol"><option value="VENDEDOR">Vendedor</option><option value="ADMIN">Administrador</option></select></label>
<label>Sucursal (solo vendedor)<select name="sucursal_id"><c:forEach var="s" items="${sucursales}"><option value="${s.id}">${s.nombre}</option></c:forEach></select></label></div>
<button class="btn">Crear usuario</button></form>
<table><tr><th>#</th><th>Nombre</th><th>Correo</th><th>Rol</th><th>Sucursal</th><th>Estado</th><th></th></tr>
<c:forEach var="x" items="${usuarios}"><tr class="${x.activo ? '' : 'off'}"><td>${x.id}</td><td>${x.nombre}</td><td>${x.correo}</td><td>${x.rol}</td><td>${x.sucursal}</td><td>${x.activo ? 'Activo' : 'Inactivo'}</td>
<td><form class="inline" method="post" action="${ctx}/admin/usuarios"><input type="hidden" name="id" value="${x.id}"><input type="hidden" name="accion" value="${x.activo ? 'desactivar' : 'activar'}">
<button class="link">${x.activo ? 'Desactivar' : 'Activar'}</button></form></td></tr></c:forEach></table>
<%@ include file="footer.jspf" %>
