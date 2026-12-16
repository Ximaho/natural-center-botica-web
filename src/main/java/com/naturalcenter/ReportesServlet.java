package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** HU-25: ventas por sucursal y productos más vendidos, con rango de fechas opcional. Los pedidos CANCELADOS no cuentan. */
@WebServlet("/admin/reportes")
public class ReportesServlet extends HttpServlet {
	static final String FILTRO = "(?::date IS NULL OR p.fecha::date >= ?::date) AND (?::date IS NULL OR p.fecha::date <= ?::date)";

	static String f(String s) { return (s == null || s.isBlank()) ? null : s.trim(); }

	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		String d = f(req.getParameter("desde")), h = f(req.getParameter("hasta"));
		try {
			req.setAttribute("porSucursal", Db.query("SELECT s.nombre sucursal, COUNT(p.id) pedidos, COALESCE(SUM(p.total),0) total FROM sucursal s LEFT JOIN pedido p ON p.sucursal_id=s.id AND p.estado<>'CANCELADO' AND " + FILTRO + " GROUP BY s.id, s.nombre ORDER BY total DESC", d, d, h, h));
			req.setAttribute("topProductos", Db.query("SELECT pr.nombre, SUM(dp.cantidad) unidades, SUM(dp.cantidad*dp.precio_unitario) valor FROM detalle_pedido dp JOIN pedido p ON p.id=dp.pedido_id JOIN producto pr ON pr.id=dp.producto_id WHERE p.estado<>'CANCELADO' AND " + FILTRO + " GROUP BY pr.id, pr.nombre ORDER BY unidades DESC, pr.nombre LIMIT 5", d, d, h, h));
		} catch (RuntimeException e) {
			req.setAttribute("error", "Rango de fechas no válido.");
		}
		req.getRequestDispatcher("/WEB-INF/jsp/reportes.jsp").forward(req, res);
	}
}
