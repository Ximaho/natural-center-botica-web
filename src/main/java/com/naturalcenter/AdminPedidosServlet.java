package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

/**
 * HU-21: ver pedidos y cambiar su estado. El ADMIN ve todos (/admin/pedidos); el VENDEDOR solo los de su
 * sucursal (/vendedor/pedidos). Ambos pueden despacharlos (LISTO / ENTREGADO) y cancelarlos; cancelar devuelve
 * el stock a la sucursal.
 */
@WebServlet({ "/admin/pedidos", "/vendedor/pedidos" })
public class AdminPedidosServlet extends HttpServlet {
	static final List<String> ESTADOS = List.of("PENDIENTE", "LISTO", "ENTREGADO", "CANCELADO");

	/** Sucursal del vendedor en sesión; null si es administrador (ve todas). */
	@SuppressWarnings("unchecked")
	static Integer sucursalDe(HttpServletRequest req) {
		Map<String, Object> u = (Map<String, Object>) req.getSession().getAttribute("usuario");
		return "VENDEDOR".equals(u.get("rol")) ? (Integer) u.get("sucursal_id") : null;
	}

	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		Integer suc = sucursalDe(req);
		req.setAttribute("pedidos", Db.query("SELECT p.*, u.nombre cliente, s.nombre sucursal FROM pedido p JOIN usuario u ON u.id=p.usuario_id JOIN sucursal s ON s.id=p.sucursal_id WHERE (?::int IS NULL OR p.sucursal_id=?) ORDER BY p.id DESC", suc, suc));
		req.setAttribute("estados", ESTADOS);
		req.setAttribute("base", req.getServletPath());
		req.getRequestDispatcher("/WEB-INF/jsp/admin-pedidos.jsp").forward(req, res);
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		Integer id = Db.toInt(req.getParameter("id"));
		String estado = req.getParameter("estado");
		if (id != null && ESTADOS.contains(estado)) cambiar(id, estado, sucursalDe(req));
		res.sendRedirect("pedidos");
	}

	private void cambiar(int id, String estado, Integer sucursalPermitida) {
		try (Connection c = Db.conn()) {
			c.setAutoCommit(false);
			try {
				var p = Db.query(c, "SELECT estado, sucursal_id FROM pedido WHERE id=? FOR UPDATE", id);
				if (p.isEmpty() || estado.equals(p.get(0).get("estado")) || "CANCELADO".equals(p.get(0).get("estado"))
						|| (sucursalPermitida != null && !sucursalPermitida.equals(p.get(0).get("sucursal_id")))) {
					c.rollback();
					return;
				}
				if (estado.equals("CANCELADO"))
					Db.update(c, "UPDATE inventario i SET stock = i.stock + d.cantidad FROM detalle_pedido d WHERE d.pedido_id=? AND i.producto_id=d.producto_id AND i.sucursal_id=?", id, p.get(0).get("sucursal_id"));
				Db.update(c, "UPDATE pedido SET estado=? WHERE id=?", estado, id);
				c.commit();
			} catch (SQLException | RuntimeException e) {
				c.rollback();
				throw e;
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}
}
