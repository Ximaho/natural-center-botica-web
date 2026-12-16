package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/** HU-17/18/19: CRUD de productos y stock por sucursal (solo ADMIN). "Eliminar" = ocultar (activo=false). */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setAttribute("productos", Db.query(Db.PROD + "ORDER BY p.id"));
		req.setAttribute("categorias", Db.query("SELECT * FROM categoria WHERE activo ORDER BY id"));
		req.setAttribute("sucursales", Db.sucursales());
		Integer ed = Db.toInt(req.getParameter("editar"));
		if (ed != null) {
			var l = Db.query("SELECT * FROM producto WHERE id=?", ed);
			if (!l.isEmpty()) req.setAttribute("ed", l.get(0));
			Map<Integer, Object> st = new HashMap<>();
			for (var r : Db.query("SELECT sucursal_id, stock FROM inventario WHERE producto_id=?", ed)) st.put((Integer) r.get("sucursal_id"), r.get("stock"));
			req.setAttribute("stocks", st);
		}
		req.getRequestDispatcher("/WEB-INF/jsp/admin.jsp").forward(req, res);
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		String a = req.getParameter("accion");
		Integer id = Db.toInt(req.getParameter("id"));
		if ("ocultar".equals(a)) Db.update("UPDATE producto SET activo=false WHERE id=?", id);
		else if ("activar".equals(a)) Db.update("UPDATE producto SET activo=true WHERE id=?", id);
		else if ("guardar".equals(a)) {
			try {
				guardar(req, id);
			} catch (IllegalArgumentException e) {
				req.setAttribute("error", e.getMessage());
				doGet(req, res);
				return;
			} catch (SQLException e) {
				throw new ServletException(e);
			}
		}
		res.sendRedirect("admin");
	}

	/** Valida el formulario y guarda producto + stock en UNA transacción. */
	private void guardar(HttpServletRequest req, Integer id) throws SQLException {
		String nombre = req.getParameter("nombre");
		if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
		BigDecimal precio;
		try {
			precio = new BigDecimal(req.getParameter("precio"));
		} catch (Exception e) {
			throw new IllegalArgumentException("El precio debe ser un número.");
		}
		if (precio.signum() < 0) throw new IllegalArgumentException("El precio no puede ser negativo.");
		Integer cat = Db.toInt(req.getParameter("categoria_id"));
		if (cat == null) throw new IllegalArgumentException("Selecciona una categoría.");
		Object[] f = { nombre.trim(), req.getParameter("descripcion"), req.getParameter("presentacion"), precio, req.getParameter("imagen_url"), cat };
		try (Connection c = Db.conn()) {
			c.setAutoCommit(false);
			try {
				int pid;
				if (id == null) {
					pid = (Integer) Db.query(c, "INSERT INTO producto(nombre,descripcion,presentacion,precio,imagen_url,categoria_id) VALUES (?,?,?,?,?,?) RETURNING id", f).get(0).get("id");
				} else {
					Object[] g = Arrays.copyOf(f, 7);
					g[6] = id;
					Db.update(c, "UPDATE producto SET nombre=?,descripcion=?,presentacion=?,precio=?,imagen_url=?,categoria_id=? WHERE id=?", g);
					pid = id;
				}
				for (var s : Db.sucursales()) {
					Integer n = Db.toInt(req.getParameter("stock_" + s.get("id")));
					if (n == null || n < 0) n = 0;
					Db.update(c, "INSERT INTO inventario(producto_id,sucursal_id,stock) VALUES (?,?,?) ON CONFLICT (producto_id,sucursal_id) DO UPDATE SET stock=EXCLUDED.stock", pid, s.get("id"), n);
				}
				c.commit();
			} catch (SQLException | RuntimeException e) {
				c.rollback();
				throw e;
			}
		}
	}
}
