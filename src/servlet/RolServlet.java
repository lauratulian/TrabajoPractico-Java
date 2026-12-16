package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.Rol;
import logic.RolLogic;

@WebServlet("/roles")
public class RolServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final RolLogic rolLogic = new RolLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if ("Editar".equals(request.getParameter("accion"))) {
            Rol rol = rolLogic.getById(leerId(request));
            if (rol == null) {
                redirigirConMensaje(request, response, "El rol no existe.", "danger");
                return;
            }
            request.setAttribute("rol", rol);
        }

        mostrarListado(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        if ("Agregar".equals(accion) || "Actualizar".equals(accion)) {
            guardar(request, response, "Agregar".equals(accion));
        } else if ("Eliminar".equals(accion)) {
            eliminar(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/roles");
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response, boolean esAlta)
            throws ServletException, IOException {

        Rol rol = new Rol();
        rol.setDescripcion(limpiar(request.getParameter("txtDescripcion")));
        if (!esAlta) {
            rol.setId(leerId(request));
        }

        String error = null;
        if (rol.getDescripcion() == null || rol.getDescripcion().isEmpty()) {
            error = "La descripción es obligatoria.";
        } else if (rolLogic.existeDescripcion(rol.getDescripcion(), rol.getId())) {
            error = "Ya existe un rol con ese nombre.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("rol", rol);
            mostrarListado(request, response);
            return;
        }

        if (esAlta) {
            rolLogic.add(rol);
            redirigirConMensaje(request, response, "Rol agregado.", "success");
        } else {
            rolLogic.update(rol);
            redirigirConMensaje(request, response, "Rol actualizado.", "success");
        }
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Rol rol = new Rol();
        rol.setId(leerId(request));

        if (rolLogic.esRolDelSistema(rol.getId())) {
            redirigirConMensaje(request, response,
                    "Los roles Usuario avanzado y Cliente son del sistema y no se pueden eliminar.", "warning");
            return;
        }

        if (rolLogic.delete(rol)) {
            redirigirConMensaje(request, response, "Rol eliminado.", "success");
        } else {
            redirigirConMensaje(request, response,
                    "No se puede eliminar: hay personas con ese rol.", "danger");
        }
    }

    private void mostrarListado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("roles", rolLogic.getAll());
        request.getRequestDispatcher("pages/ListarRoles.jsp").forward(request, response);
    }

    private void redirigirConMensaje(HttpServletRequest request, HttpServletResponse response,
                                     String mensaje, String tipo) throws IOException {
        request.getSession().setAttribute("mensaje", mensaje);
        request.getSession().setAttribute("tipoMensaje", tipo);
        response.sendRedirect(request.getContextPath() + "/roles");
    }

    private int leerId(HttpServletRequest request) {
        try {
            return Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String limpiar(String valor) {
        return (valor == null) ? null : valor.trim();
    }
}