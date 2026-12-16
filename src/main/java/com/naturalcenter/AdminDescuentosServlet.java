package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Descuentos con porcentaje y fechas de inicio y fin. El precio del catálogo usa el descuento vigente hoy (si hay varios, el mayor). */
@WebServlet("/admin/descuentos")
public class AdminDescuentosServlet extends HttpServlet {
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setAttribute("descuentos", Db.query("SELECT d.*, p.nombre producto, (d.activo AND CURRENT_DATE BETWEEN d.fecha_inicio AND d.fecha_fin) vigente FROM descuento d JOIN producto p ON p.id=d.producto_id ORDER BY d.id DESC"));
		req.setAttribute("productos", Db.query("SELECT id, nombre FROM producto WHERE activo ORDER BY nombre"));
		req.getRequestDispatcher("/WEB-INF/jsp/admin-descuentos.jsp").forward(req, res);
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		String a = req.getParameter("accion");
		try {
			if ("crear".equals(a)) crear(req);
			else {
				Integer id = Db.toInt(req.getParameter("id"));
				if (id != null) Db.update("UPDATE descuento SET activo=? WHERE id=?", "activar".equals(a), id);
			}
		} catch (IllegalArgumentException e) {
			req.setAttribute("error", e.getMessage());
			doGet(req, res);
			return;
		}
		res.sendRedirect("descuentos");
	}

	private void crear(HttpServletRequest req) {
		Integer prod = Db.toInt(req.getParameter("producto_id"));
		if (prod == null) throw new IllegalArgumentException("Selecciona un producto.");
		BigDecimal pct;
		LocalDate ini, fin;
		try {
			pct = new BigDecimal(req.getParameter("porcentaje"));
			ini = LocalDate.parse(req.getParameter("fecha_inicio"));
			fin = LocalDate.parse(req.getParameter("fecha_fin"));
		} catch (Exception e) {
			throw new IllegalArgumentException("Revisa el porcentaje y las fechas.");
		}
		if (pct.compareTo(BigDecimal.ZERO) <= 0 || pct.compareTo(BigDecimal.valueOf(90)) > 0) throw new IllegalArgumentException("El porcentaje debe estar entre 1 y 90.");
		if (fin.isBefore(ini)) throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial.");
		Db.update("INSERT INTO descuento(producto_id,porcentaje,fecha_inicio,fecha_fin) VALUES (?,?,?,?)", prod, pct, ini, fin);
	}
}
