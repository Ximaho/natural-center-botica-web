package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

/**
 * El vendedor CONSULTA las existencias de todas las sucursales (solo lectura). Modificar el stock es del
 * administrador (/admin). Por eso esta clase no tiene doPost: cualquier POST responde 405.
 */
@WebServlet("/vendedor/stock")
public class VendedorStockServlet extends HttpServlet {
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		var sucursales = Db.sucursales();
		Map<Integer, Map<Integer, Integer>> stock = new HashMap<>();
		for (var f : Db.query("SELECT producto_id, sucursal_id, stock FROM inventario"))
			stock.computeIfAbsent((Integer) f.get("producto_id"), k -> new HashMap<>()).put((Integer) f.get("sucursal_id"), (Integer) f.get("stock"));
		List<Map<String, Object>> filas = new ArrayList<>();
		for (var p : Db.query("SELECT id, nombre, presentacion FROM producto WHERE activo ORDER BY nombre")) {
			List<Integer> porSucursal = new ArrayList<>();
			for (var s : sucursales)
				porSucursal.add(stock.getOrDefault((Integer) p.get("id"), Map.of()).getOrDefault((Integer) s.get("id"), 0));
			p.put("stocks", porSucursal);
			filas.add(p);
		}
		req.setAttribute("sucursales", sucursales);
		req.setAttribute("miSucursal", AdminPedidosServlet.sucursalDe(req));
		req.setAttribute("productos", filas);
		req.getRequestDispatcher("/WEB-INF/jsp/vendedor-stock.jsp").forward(req, res);
	}
}
