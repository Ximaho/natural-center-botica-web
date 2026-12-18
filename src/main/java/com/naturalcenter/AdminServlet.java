package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.regex.Pattern;

/**
 * HU-16/17/18/19: crear, editar, ocultar/reactivar productos y gestionar el stock de cada sucursal (solo ADMIN).
 * "Eliminar" = ocultar (activo=false): el historial de pedidos no se toca.
 */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
	static final BigDecimal PRECIO_MAX = new BigDecimal("99999999.99");
	static final int STOCK_MAX = 1_000_000;
	/** URL completa (http/https) o ruta relativa dentro de la aplicación, p. ej. img/productos/omega3.svg. */
	static final Pattern URL_IMAGEN = Pattern.compile("^(https?://\\S+|[A-Za-z0-9_./-]+)$");

	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		HttpSession ses = req.getSession();
		Object flash = ses.getAttribute("flashAdmin");
		if (flash != null) {
			req.setAttribute("ok", flash);
			ses.removeAttribute("flashAdmin");
		}
		req.setAttribute("productos", Db.query(Db.PROD + "ORDER BY p.id"));
		req.setAttribute("categorias", Db.query("SELECT * FROM categoria WHERE activo ORDER BY id"));
		req.setAttribute("sucursales", Db.sucursales());
		Map<Object, String> detalle = new HashMap<>();
		for (var r : Db.query("SELECT i.producto_id, s.ciudad, i.stock FROM inventario i JOIN sucursal s ON s.id=i.sucursal_id WHERE s.activo ORDER BY s.id"))
			detalle.merge(r.get("producto_id"), r.get("ciudad") + ": " + r.get("stock"), (a, b) -> a + " · " + b);
		req.setAttribute("stockDetalle", detalle);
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
		if ("ocultar".equals(a) || "activar".equals(a)) {
			boolean visible = "activar".equals(a);
			var l = id == null ? List.<Map<String, Object>>of() : Db.query("UPDATE producto SET activo=? WHERE id=? RETURNING nombre", visible, id);
			if (l.isEmpty()) {
				req.setAttribute("error", "El producto no existe.");
				doGet(req, res);
				return;
			}
			req.getSession().setAttribute("flashAdmin", "«" + l.get(0).get("nombre") + "» " + (visible ? "volvió a estar visible en el catálogo." : "quedó oculto del catálogo. Puedes reactivarlo cuando quieras."));
		} else if ("guardar".equals(a)) {
			try {
				String nombre = guardar(req, id);
				req.getSession().setAttribute("flashAdmin", "Producto «" + nombre + "» " + (id == null ? "creado." : "actualizado."));
			} catch (IllegalArgumentException e) {
				req.setAttribute("error", e.getMessage());
				conservarFormulario(req, id);
				doGet(req, res);
				return;
			} catch (SQLException e) {
				throw new ServletException(e);
			}
		}
		res.sendRedirect("admin");
	}

	/** Si el formulario no pasó la validación, se vuelve a mostrar con lo que el administrador había escrito. */
	private void conservarFormulario(HttpServletRequest req, Integer id) {
		Map<String, Object> ed = new LinkedHashMap<>();
		ed.put("id", id);
		for (String k : new String[] { "nombre", "descripcion", "presentacion", "precio", "imagen_url" }) ed.put(k, req.getParameter(k));
		ed.put("categoria_id", Db.toInt(req.getParameter("categoria_id")));
		req.setAttribute("ed", ed);
		Map<Integer, Object> st = new HashMap<>();
		for (var s : Db.sucursales()) st.put((Integer) s.get("id"), req.getParameter("stock_" + s.get("id")));
		req.setAttribute("stocks", st);
	}

	private static String texto(String s, int max, String campo) {
		String t = s == null ? "" : s.trim();
		if (t.length() > max) throw new IllegalArgumentException(campo + " admite máximo " + max + " caracteres.");
		return t;
	}

	/** Valida el formulario y guarda producto + stock de todas las sucursales en UNA transacción. Devuelve el nombre guardado. */
	private String guardar(HttpServletRequest req, Integer id) throws SQLException {
		String nombre = texto(req.getParameter("nombre"), 100, "El nombre");
		if (nombre.isEmpty()) throw new IllegalArgumentException("El nombre es obligatorio.");
		String descripcion = texto(req.getParameter("descripcion"), 2000, "La descripción");
		String presentacion = texto(req.getParameter("presentacion"), 60, "La presentación");
		BigDecimal precio;
		try {
			precio = new BigDecimal(req.getParameter("precio").trim());
		} catch (Exception e) {
			throw new IllegalArgumentException("El precio debe ser un número.");
		}
		if (precio.signum() < 0) throw new IllegalArgumentException("El precio no puede ser negativo.");
		if (precio.scale() > 2) throw new IllegalArgumentException("El precio admite máximo 2 decimales.");
		if (precio.compareTo(PRECIO_MAX) > 0) throw new IllegalArgumentException("El precio es demasiado grande.");
		String imagen = texto(req.getParameter("imagen_url"), 255, "La URL de la imagen");
		if (!imagen.isEmpty() && (imagen.contains("..") || !URL_IMAGEN.matcher(imagen).matches()))
			throw new IllegalArgumentException("La imagen debe ser una URL http(s) o una ruta como img/productos/archivo.svg.");
		Integer cat = Db.toInt(req.getParameter("categoria_id"));
		if (cat == null) throw new IllegalArgumentException("Selecciona una categoría.");
		if (Db.query("SELECT 1 FROM categoria WHERE id=? AND activo", cat).isEmpty()) throw new IllegalArgumentException("La categoría no existe.");

		Map<Object, Integer> stocks = new LinkedHashMap<>();
		for (var s : Db.sucursales()) {
			String raw = req.getParameter("stock_" + s.get("id"));
			Integer n = (raw == null || raw.isBlank()) ? Integer.valueOf(0) : Db.toInt(raw);
			if (n == null || n < 0 || n > STOCK_MAX)
				throw new IllegalArgumentException("El stock de " + s.get("ciudad") + " debe ser un número entero entre 0 y " + STOCK_MAX + ".");
			stocks.put(s.get("id"), n);
		}

		Object[] f = { nombre, descripcion, presentacion, precio, imagen.isEmpty() ? null : imagen, cat };
		try (Connection c = Db.conn()) {
			c.setAutoCommit(false);
			try {
				int pid;
				if (id == null) {
					pid = (Integer) Db.query(c, "INSERT INTO producto(nombre,descripcion,presentacion,precio,imagen_url,categoria_id) VALUES (?,?,?,?,?,?) RETURNING id", f).get(0).get("id");
				} else {
					Object[] g = Arrays.copyOf(f, 7);
					g[6] = id;
					if (Db.update(c, "UPDATE producto SET nombre=?,descripcion=?,presentacion=?,precio=?,imagen_url=?,categoria_id=? WHERE id=?", g) == 0)
						throw new IllegalArgumentException("El producto #" + id + " no existe.");
					pid = id;
				}
				for (var e : stocks.entrySet())
					Db.update(c, "INSERT INTO inventario(producto_id,sucursal_id,stock) VALUES (?,?,?) ON CONFLICT (producto_id,sucursal_id) DO UPDATE SET stock=EXCLUDED.stock", pid, e.getKey(), e.getValue());
				c.commit();
			} catch (SQLException | RuntimeException e) {
				c.rollback();
				throw e;
			}
		}
		return nombre;
	}
}
