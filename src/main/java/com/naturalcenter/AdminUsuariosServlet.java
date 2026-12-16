package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** El administrador crea administradores y vendedores, y activa o desactiva usuarios (nada se borra). */
@WebServlet("/admin/usuarios")
public class AdminUsuariosServlet extends HttpServlet {
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setAttribute("usuarios", Db.query("SELECT u.id,u.nombre,u.correo,u.rol,u.activo,s.nombre sucursal FROM usuario u LEFT JOIN sucursal s ON s.id=u.sucursal_id ORDER BY u.id"));
		req.setAttribute("sucursales", Db.sucursales());
		req.getRequestDispatcher("/WEB-INF/jsp/admin-usuarios.jsp").forward(req, res);
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		String a = req.getParameter("accion");
		try {
			if ("crear".equals(a)) crear(req);
			else cambiarEstado(req, "activar".equals(a));
		} catch (IllegalArgumentException e) {
			req.setAttribute("error", e.getMessage());
			doGet(req, res);
			return;
		}
		res.sendRedirect("usuarios");
	}

	private void crear(HttpServletRequest req) {
		String nombre = req.getParameter("nombre"), correo = req.getParameter("correo"), clave = req.getParameter("clave"), rol = req.getParameter("rol");
		if (nombre == null || nombre.isBlank() || correo == null || !correo.contains("@")) throw new IllegalArgumentException("Escribe un nombre y un correo válido.");
		if (clave == null || clave.length() < 6) throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
		if (!"ADMIN".equals(rol) && !"VENDEDOR".equals(rol)) throw new IllegalArgumentException("Rol no válido.");
		Integer suc = "VENDEDOR".equals(rol) ? Db.toInt(req.getParameter("sucursal_id")) : null;
		if ("VENDEDOR".equals(rol) && suc == null) throw new IllegalArgumentException("El vendedor necesita una sucursal.");
		try {
			Db.update("INSERT INTO usuario(nombre,correo,clave_hash,rol,sucursal_id) VALUES (?,?,?,?,?)", nombre.trim(), correo.trim(), Db.hash(clave), rol, suc);
		} catch (RuntimeException e) {
			if (e.getCause() instanceof SQLException se && "23505".equals(se.getSQLState())) throw new IllegalArgumentException("Ese correo ya está registrado.");
			throw e;
		}
	}

	private void cambiarEstado(HttpServletRequest req, boolean activar) {
		Integer id = Db.toInt(req.getParameter("id"));
		if (id == null) return;
		if (!activar && id == PedidoServlet.uid(req)) throw new IllegalArgumentException("No puedes desactivar tu propia cuenta.");
		Db.update("UPDATE usuario SET activo=? WHERE id=?", activar, id);
	}
}
