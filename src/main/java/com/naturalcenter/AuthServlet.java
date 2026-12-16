package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet({ "/login", "/registro", "/logout" })
public class AuthServlet extends HttpServlet {
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		if (req.getServletPath().equals("/logout")) {
			req.getSession().invalidate();
			res.sendRedirect("catalogo");
			return;
		}
		req.getRequestDispatcher("/WEB-INF/jsp/" + req.getServletPath().substring(1) + ".jsp").forward(req, res);
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		String correo = req.getParameter("correo"), clave = req.getParameter("clave");
		if (correo != null) correo = correo.trim();
		if (req.getServletPath().equals("/registro")) {
			try {
				registrar(req, correo, clave);
			} catch (IllegalArgumentException e) {
				req.setAttribute("error", e.getMessage());
				req.getRequestDispatcher("/WEB-INF/jsp/registro.jsp").forward(req, res);
				return;
			}
		}
		if (correo == null || clave == null) {
			res.sendRedirect(req.getServletPath().substring(1));
			return;
		}
		var l = Db.query("SELECT id,nombre,rol,direccion,sucursal_id FROM usuario WHERE correo=? AND clave_hash=? AND activo", correo, Db.hash(clave));
		if (l.isEmpty()) {
			req.setAttribute("error", "Correo o contraseña incorrectos, o la cuenta está desactivada.");
			req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, res);
			return;
		}
		req.getSession().setAttribute("usuario", l.get(0));
		Object rol = l.get(0).get("rol");
		res.sendRedirect("ADMIN".equals(rol) ? "admin" : "VENDEDOR".equals(rol) ? "vendedor/pedidos" : "catalogo");
	}

	/** Crea el usuario CLIENTE y su fila en cliente (barrio, municipio) en una sola transacción. */
	private void registrar(HttpServletRequest req, String correo, String clave) {
		String nombre = req.getParameter("nombre");
		if (nombre == null || nombre.isBlank() || correo == null || !correo.contains("@")) throw new IllegalArgumentException("Escribe tu nombre y un correo válido.");
		if (clave == null || clave.length() < 6) throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
		try (Connection c = Db.conn()) {
			c.setAutoCommit(false);
			try {
				int id = (Integer) Db.query(c, "INSERT INTO usuario(nombre,correo,clave_hash,rol,telefono,direccion) VALUES (?,?,?,'CLIENTE',?,?) RETURNING id",
						nombre.trim(), correo, Db.hash(clave), req.getParameter("telefono"), req.getParameter("direccion")).get(0).get("id");
				Db.update(c, "INSERT INTO cliente(usuario_id,barrio,municipio) VALUES (?,?,?)", id, req.getParameter("barrio"), req.getParameter("municipio"));
				c.commit();
			} catch (SQLException e) {
				c.rollback();
				throw e;
			}
		} catch (SQLException e) {
			if ("23505".equals(e.getSQLState())) throw new IllegalArgumentException("Ese correo ya está registrado.");
			throw new RuntimeException(e);
		}
	}
}
