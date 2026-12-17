package filter;

import java.io.IOException;
import java.util.Map;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import entities.Persona;
import entities.Rol;

@WebFilter("/*")
public class AccesoFilter implements Filter {

    public static final int ROL_ADMIN = 1;
    public static final int ROL_CLIENTE = 2;

    private static final Map<String, Integer> RUTAS_PROTEGIDAS = Map.ofEntries(
            Map.entry("/clientes", ROL_ADMIN),
            Map.entry("/libros", ROL_ADMIN),
            Map.entry("/categorias", ROL_ADMIN),
            Map.entry("/autores", ROL_ADMIN),
            Map.entry("/editoriales", ROL_ADMIN),
            Map.entry("/consultas", ROL_ADMIN),
            Map.entry("/roles", ROL_ADMIN),
            Map.entry("/ventas", ROL_ADMIN),
            Map.entry("/compra", ROL_CLIENTE),
            Map.entry("/mis-pedidos", ROL_CLIENTE)
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        request.setCharacterEncoding("UTF-8");

        Integer rolNecesario = RUTAS_PROTEGIDAS.get(request.getServletPath());

        if (rolNecesario != null) {
            Persona usuario = getUsuario(request);

            if (usuario == null) {
                if ("GET".equals(request.getMethod())) {
                    String destino = request.getRequestURI();
                    if (request.getQueryString() != null) {
                        destino += "?" + request.getQueryString();
                    }
                    request.getSession().setAttribute("volverA", destino);
                }
                response.sendRedirect(request.getContextPath() + "/pages/Login.jsp");
                return;
            }
            if (!tieneRol(usuario, rolNecesario)) {
                response.sendRedirect(request.getContextPath() + "/pages/AccesoDenegado.jsp");
                return;
            }
        }

        chain.doFilter(req, res);
    }

    public static Persona getUsuario(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (Persona) session.getAttribute("usuario") : null;
    }

    public static boolean tieneRol(Persona usuario, int idRol) {
        if (usuario == null) {
            return false;
        }
        Rol r = new Rol();
        r.setId(idRol);
        return usuario.hasRol(r);
    }
}