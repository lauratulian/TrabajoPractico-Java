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

/**
 * Filtro que se ejecuta antes de cada pedido al sitio.
 * 1) Pone UTF-8 para que los formularios acepten acentos y la ñ.
 * 2) Controla los niveles de acceso: invitado, cliente (rol 2) y usuario avanzado (rol 1).
 * Para proteger un servlet nuevo alcanza con agregar su ruta a RUTAS_PROTEGIDAS.
 */
@WebFilter("/*")
public class AccesoFilter implements Filter {

    public static final int ROL_ADMIN = 1;
    public static final int ROL_CLIENTE = 2;

    /** Ruta del servlet -> rol necesario para entrar. */
    private static final Map<String, Integer> RUTAS_PROTEGIDAS = Map.of(
            "/clientes", ROL_ADMIN,
            "/libros", ROL_ADMIN,
            "/categorias", ROL_ADMIN,
            "/autores", ROL_ADMIN,
            "/editoriales", ROL_ADMIN,
            "/roles", ROL_ADMIN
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
                // Invitado: lo mandamos a iniciar sesion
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