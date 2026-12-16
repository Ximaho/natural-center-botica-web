package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/** Perfil: nombre, teléfono, dirección, contraseña (opcional) y, si es cliente, barrio y municipio. */
@WebServlet("/perfil")
public class PerfilServlet extends HttpServlet {
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setAttribute("u", Db.query("SELECT u.id,u.nombre,u.correo,u.telefono,u.direccion,c.barrio,c.municipio FROM usuario u LEFT JOIN cliente c ON c.usuario_id=u.id WHERE u.id=?", PedidoServlet.uid(req)).get(0));
		req.getRequestDispatcher("/WEB-INF/jsp/perfil.jsp").forward(req, res);
	}

	@SuppressWarnings("unchecked")
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		String nombre = req.getParameter("nombre"), clave = req.getParameter("clave");
		boolean cambiaClave = clave != null && !clave.isBlank();
		if (nombre == null || nombre.isBlank()) req.setAttribute("error", "El nombre es obligatorio.");
		else if (cambiaClave && clave.length() < 6) req.setAttribute("error", "La contraseña debe tener al menos 6 caracteres.");
		else {
			int id = PedidoServlet.uid(req);
			Db.update("UPDATE usuario SET nombre=?, telefono=?, direccion=? WHERE id=?", nombre.trim(), req.getParameter("telefono"), req.getParameter("direccion"), id);
			if (cambiaClave) Db.update("UPDATE usuario SET clave_hash=? WHERE id=?", Db.hash(clave), id);
			if ("CLIENTE".equals(((Map<String, Object>) req.getSession().getAttribute("usuario")).get("rol")))
				Db.update("INSERT INTO cliente(usuario_id,barrio,municipio) VALUES (?,?,?) ON CONFLICT (usuario_id) DO UPDATE SET barrio=EXCLUDED.barrio, municipio=EXCLUDED.municipio", id, req.getParameter("barrio"), req.getParameter("municipio"));
			req.getSession().setAttribute("usuario", Db.query("SELECT id,nombre,rol,direccion,sucursal_id FROM usuario WHERE id=?", id).get(0));
			req.setAttribute("ok", "Datos actualizados.");
		}
		doGet(req, res);
	}
}
