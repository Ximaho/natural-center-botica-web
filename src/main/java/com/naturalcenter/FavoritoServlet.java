package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;

/** HU-29: productos favoritos del cliente. GET lista los favoritos; POST agrega, quita o alterna uno. */
@WebServlet("/favoritos")
public class FavoritoServlet extends HttpServlet {
	/** Solo se vuelve a páginas propias (relativas) para que el parámetro "volver" no sirva de redirección abierta. */
	static final Pattern VOLVER = Pattern.compile("^(catalogo|producto|favoritos)(\\?[A-Za-z0-9_=&%.+~*,;:@/!-]*)?$");

	static String volverSeguro(String v) {
		return v != null && VOLVER.matcher(v).matches() ? v : "favoritos";
	}

	@SuppressWarnings("unchecked")
	static boolean esCliente(HttpSession s) {
		Map<String, Object> u = (Map<String, Object>) s.getAttribute("usuario");
		return u != null && "CLIENTE".equals(u.get("rol"));
	}

	/** Ids de los productos que el usuario tiene como favoritos. */
	static Set<Integer> ids(int usuario) {
		Set<Integer> out = new HashSet<>();
		for (var r : Db.query("SELECT producto_id FROM favorito WHERE usuario_id=?", usuario))
			out.add((Integer) r.get("producto_id"));
		return out;
	}

	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		if (!esCliente(req.getSession())) {
			res.sendRedirect("catalogo");
			return;
		}
		int uid = PedidoServlet.uid(req);
		// Los productos ocultos (HU-16) no se muestran, pero el favorito se conserva por si se reactivan.
		var lista = Db.query(Db.PROD + "JOIN favorito f ON f.producto_id=p.id WHERE f.usuario_id=? AND p.activo ORDER BY f.fecha DESC, p.nombre", uid);
		Set<Integer> favs = new HashSet<>();
		for (var p : lista)
			favs.add((Integer) p.get("id"));
		req.setAttribute("productos", lista);
		req.setAttribute("favoritos", favs);
		req.setAttribute("volver", "favoritos");
		req.getRequestDispatcher("/WEB-INF/jsp/favoritos.jsp").forward(req, res);
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		if (!esCliente(req.getSession())) {
			res.sendRedirect("catalogo");
			return;
		}
		int uid = PedidoServlet.uid(req);
		Integer id = Db.toInt(req.getParameter("id"));
		String a = req.getParameter("accion");
		if (id != null) {
			if ("quitar".equals(a))
				quitar(uid, id);
			else if ("agregar".equals(a))
				agregar(uid, id);
			else if ("alternar".equals(a) && quitar(uid, id) == 0)
				agregar(uid, id);
		}
		res.sendRedirect(volverSeguro(req.getParameter("volver")));
	}

	/** Solo se guardan productos que existen y están activos; si ya era favorito, no hace nada. */
	private static void agregar(int uid, int producto) {
		Db.update("INSERT INTO favorito(usuario_id,producto_id) SELECT ?, id FROM producto WHERE id=? AND activo ON CONFLICT DO NOTHING", uid, producto);
	}

	private static int quitar(int uid, int producto) {
		return Db.update("DELETE FROM favorito WHERE usuario_id=? AND producto_id=?", uid, producto);
	}
}
