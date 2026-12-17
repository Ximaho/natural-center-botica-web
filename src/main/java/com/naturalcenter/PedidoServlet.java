package com.naturalcenter;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/pedido")
public class PedidoServlet extends HttpServlet {
	@SuppressWarnings("unchecked")
	static int uid(HttpServletRequest r) {
		return (Integer) ((Map<String, Object>) r.getSession().getAttribute("usuario")).get("id");
	}

	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setAttribute("pedidos", Db.query(
				"SELECT p.*, s.nombre sucursal FROM pedido p JOIN sucursal s ON s.id=p.sucursal_id WHERE p.usuario_id=? ORDER BY p.id DESC",
				uid(req)));
		req.getRequestDispatcher("/WEB-INF/jsp/pedidos.jsp").forward(req, res);
	}

	/**
	 * Confirma el pedido en UNA transacción: valida y descuenta existencias de la
	 * sucursal elegida.
	 */
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		if ("cancelar".equals(req.getParameter("accion"))) {
			cancelar(req, res);
			return;
		}
		if (!CarritoServlet.puedeComprar(req.getSession())) {
			res.sendRedirect("catalogo");
			return;
		}
		var cart = CarritoServlet.cart(req.getSession());
		Integer suc = Db.toInt(req.getParameter("sucursal"));
		String tipo = "DOMICILIO".equals(req.getParameter("tipo")) ? "DOMICILIO" : "RECOGER";
		if (cart.isEmpty() || suc == null) {
			res.sendRedirect("carrito");
			return;
		}
		String dir = req.getParameter("direccion");
		if ("DOMICILIO".equals(tipo) && (dir == null || dir.isBlank())) {
			fallo(req, res, "Escribe la dirección de entrega para el domicilio.");
			return;
		}
		if ("RECOGER".equals(tipo))
			dir = null;
		try (Connection c = Db.conn()) {
			c.setAutoCommit(false);
			try {
				BigDecimal total = BigDecimal.ZERO;
				Map<Integer, BigDecimal> precios = new LinkedHashMap<>();
				Map<Integer, Object> pcts = new LinkedHashMap<>();
				for (var e : cart.entrySet()) {
					var fila = Db.query(c, Db.PROD + "WHERE p.id=? AND p.activo", e.getKey());
					if (fila.isEmpty())
						throw new IllegalStateException("Un producto del carrito ya no está disponible. Quítalo e intenta de nuevo.");
					BigDecimal pf = (BigDecimal) fila.get(0).get("precio_final");
					precios.put(e.getKey(), pf);
					pcts.put(e.getKey(), fila.get(0).get("descuento_pct"));
					total = total.add(pf.multiply(BigDecimal.valueOf(e.getValue())));
					if (Db.update(c,
							"UPDATE inventario SET stock=stock-? WHERE producto_id=? AND sucursal_id=? AND stock>=?",
							e.getValue(), e.getKey(), suc, e.getValue()) == 0)
						throw new IllegalStateException(
								"No hay existencias suficientes en la sucursal elegida para uno de los productos.");
				}
				int pid = (Integer) Db.query(c,
						"INSERT INTO pedido(usuario_id,sucursal_id,tipo_entrega,direccion_entrega,total) VALUES (?,?,?,?,?) RETURNING id",
						uid(req), suc, tipo, dir, total).get(0).get("id");
				for (var e : cart.entrySet())
					Db.update(c,
							"INSERT INTO detalle_pedido(pedido_id,producto_id,cantidad,precio_unitario,porcentaje_descuento) VALUES (?,?,?,?,?)",
							pid, e.getKey(), e.getValue(), precios.get(e.getKey()), pcts.get(e.getKey()));
				c.commit();
				cart.clear();
				res.sendRedirect("pedido?ok=" + pid);
			} catch (IllegalStateException ex) {
				c.rollback();
				fallo(req, res, ex.getMessage());
			} catch (Exception ex) {
				c.rollback();
				throw new ServletException(ex);
			}
		} catch (SQLException e) {
			throw new ServletException(e);
		}
	}

	private void cancelar(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        	Integer id = Db.toInt(req.getParameter("id"));
        	boolean ok = false;
        	if (id != null) {
            	try (Connection c = Db.conn()) {
                	c.setAutoCommit(false);
                	try {
                    	var p = Db.query(c, "SELECT sucursal_id, estado FROM pedido WHERE id=? AND usuario_id=? FOR UPDATE", id, uid(req));
                    	if (!p.isEmpty() && "PENDIENTE".equals(p.get(0).get("estado"))) {
                        	Db.update(c, "UPDATE inventario i SET stock = i.stock + d.cantidad FROM detalle_pedido d WHERE d.pedido_id=? AND i.producto_id=d.producto_id AND i.sucursal_id=?", id, p.get(0).get("sucursal_id"));
                        	Db.update(c, "UPDATE pedido SET estado='CANCELADO' WHERE id=?", id);
                        	c.commit();
                        	ok = true;
                    	} else {
                        	c.rollback();
                    	}
                	} catch (SQLException | RuntimeException e) {
                    	c.rollback();
                    	throw e;
                	}
            	} catch (SQLException e) {
                	throw new ServletException(e);
            	}
        	}
        	res.sendRedirect(ok ? "pedido?cancelado=" + id : "pedido?error=cancelar");
    	}

	/** Guarda el mensaje en la sesión y vuelve al carrito, que lo muestra. */
	private static void fallo(HttpServletRequest req, HttpServletResponse res, String msg) throws IOException {
		req.getSession().setAttribute("errorCarrito", msg);
		res.sendRedirect("carrito");
	}
}
