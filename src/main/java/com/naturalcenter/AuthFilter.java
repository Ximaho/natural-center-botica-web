package com.naturalcenter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/** UTF-8 + control de acceso por rol: /admin/* solo ADMIN, /vendedor/* solo VENDEDOR, /pedido, /perfil y /favoritos con sesión. */
@WebFilter("/*")
public class AuthFilter implements Filter {
	@SuppressWarnings("unchecked")
	public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain ch) throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) rq;
		HttpServletResponse res = (HttpServletResponse) rs;
		req.setCharacterEncoding("UTF-8");
		String path = req.getServletPath();
		Map<String, Object> u = (Map<String, Object>) req.getSession().getAttribute("usuario");
		Object rol = u == null ? null : u.get("rol");
		boolean admin = path.startsWith("/admin"), vend = path.startsWith("/vendedor");
		boolean privada = admin || vend || path.equals("/pedido") || path.equals("/perfil") || path.equals("/favoritos");
		if (privada && (u == null || (admin && !"ADMIN".equals(rol)) || (vend && !"VENDEDOR".equals(rol)))) {
			res.sendRedirect(req.getContextPath() + "/login");
			return;
		}
		ch.doFilter(rq, rs);
	}
}
