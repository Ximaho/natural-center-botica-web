package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** El vendedor actualiza las existencias de SU sucursal (la sucursal sale de la sesión, no del formulario). */
@WebServlet("/vendedor/stock")
public class VendedorStockServlet extends HttpServlet {
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		Integer suc = AdminPedidosServlet.sucursalDe(req);
		req.setAttribute("sucursal", Db.query("SELECT nombre FROM sucursal WHERE id=?", suc).get(0).get("nombre"));
		req.setAttribute("productos", Db.query("SELECT p.id, p.nombre, p.presentacion, COALESCE(i.stock,0) stock FROM producto p LEFT JOIN inventario i ON i.producto_id=p.id AND i.sucursal_id=? WHERE p.activo ORDER BY p.nombre", suc));
		req.getRequestDispatcher("/WEB-INF/jsp/vendedor-stock.jsp").forward(req, res);
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		Integer suc = AdminPedidosServlet.sucursalDe(req), id = Db.toInt(req.getParameter("id")), n = Db.toInt(req.getParameter("cantidad"));
		if (id != null && n != null && n >= 0)
			Db.update("INSERT INTO inventario(producto_id,sucursal_id,stock) VALUES (?,?,?) ON CONFLICT (producto_id,sucursal_id) DO UPDATE SET stock=EXCLUDED.stock", id, suc, n);
		res.sendRedirect("stock");
	}
}
