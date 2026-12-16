package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/** Carrito en sesión: Map<idProducto, cantidad>. */
@WebServlet("/carrito")
public class CarritoServlet extends HttpServlet {
	@SuppressWarnings("unchecked")
	static Map<Integer, Integer> cart(HttpSession s) {
		Map<Integer, Integer> c = (Map<Integer, Integer>) s.getAttribute("carrito");
		if (c == null)
			s.setAttribute("carrito", c = new LinkedHashMap<>());
		return c;
	}

	/** Solo los clientes (o visitantes que aún no inician sesión) usan el carrito; ADMIN y VENDEDOR no compran. */
	@SuppressWarnings("unchecked")
	static boolean puedeComprar(HttpSession s) {
		Map<String, Object> u = (Map<String, Object>) s.getAttribute("usuario");
		return u == null || "CLIENTE".equals(u.get("rol"));
	}

	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		if (!puedeComprar(req.getSession())) {
			res.sendRedirect("catalogo");
			return;
		}
		Object er = req.getSession().getAttribute("errorCarrito");
		if (er != null) {
			req.setAttribute("error", er);
			req.getSession().removeAttribute("errorCarrito");
		}
		List<Map<String, Object>> items = new ArrayList<>();
		List<String> retirados = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO;
		// Si un producto del carrito se ocultó (HU-16), se retira y se avisa: antes quedaba
		// invisible en el carrito pero hacía fallar la confirmación sin que se pudiera quitar.
		for (var e : new ArrayList<>(cart(req.getSession()).entrySet())) {
			var l = Db.query(Db.PROD + "WHERE p.id=? AND p.activo", e.getKey());
			if (l.isEmpty()) {
				cart(req.getSession()).remove(e.getKey());
				retirados.add(Db.query("SELECT nombre FROM producto WHERE id=?", e.getKey()).stream().findFirst().map(m -> (String) m.get("nombre")).orElse("#" + e.getKey()));
				continue;
			}
			Map<String, Object> it = l.get(0);
			BigDecimal sub = ((BigDecimal) it.get("precio_final")).multiply(BigDecimal.valueOf(e.getValue()));
			it.put("cantidad", e.getValue());
			it.put("subtotal", sub);
			items.add(it);
			total = total.add(sub);
		}
		if (!retirados.isEmpty() && req.getAttribute("error") == null)
			req.setAttribute("error", "Se quitó del carrito un producto que ya no está disponible: " + String.join(", ", retirados) + ".");
		req.setAttribute("items", items);
		req.setAttribute("total", total);
		req.setAttribute("sucursales", Db.sucursales());
		req.getRequestDispatcher("/WEB-INF/jsp/carrito.jsp").forward(req, res);
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
		if (!puedeComprar(req.getSession())) {
			res.sendRedirect("catalogo");
			return;
		}
		var c = cart(req.getSession());
		Integer id = Db.toInt(req.getParameter("id"));
		String a = req.getParameter("accion");
		if ("agregar".equals(a) && id != null) {
			Integer n = Db.toInt(req.getParameter("cantidad"));
			c.merge(id, (n == null || n < 1) ? 1 : n, Integer::sum);
		} else if ("quitar".equals(a))
			c.remove(id);
		else if ("vaciar".equals(a))
			c.clear();
		res.sendRedirect("carrito");
	}
}