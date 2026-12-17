package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.Libreria;
import logic.LibreriaLogic;

@WebServlet("/librerias")
public class LibreriaServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final LibreriaLogic libreriaLogic = new LibreriaLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if ("Editar".equals(request.getParameter("accion"))) {
            Libreria libreria = libreriaLogic.getById(leerId(request));
            if (libreria == null) {
                redirigirConMensaje(request, response, "El local no existe.", "danger");
                return;
            }
            request.setAttribute("libreria", libreria);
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
            response.sendRedirect(request.getContextPath() + "/librerias");
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response, boolean esAlta)
            throws ServletException, IOException {

        Libreria libreria = new Libreria();
        libreria.setNombre(limpiar(request.getParameter("txtNombre")));
        libreria.setDireccion(limpiar(request.getParameter("txtDireccion")));
        libreria.setContacto(limpiar(request.getParameter("txtContacto")));
        libreria.setMail(limpiar(request.getParameter("txtMail")));
        if (!esAlta) {
            libreria.setId(leerId(request));
        }

        String error = libreriaLogic.validar(libreria);
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("libreria", libreria);
            mostrarListado(request, response);
            return;
        }

        if (esAlta) {
            libreriaLogic.add(libreria);
            redirigirConMensaje(request, response, "Local agregado.", "success");
        } else {
            libreriaLogic.update(libreria);
            redirigirConMensaje(request, response, "Local actualizado.", "success");
        }
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Libreria libreria = new Libreria();
        libreria.setId(leerId(request));

        if (libreriaLogic.delete(libreria)) {
            redirigirConMensaje(request, response, "Local eliminado.", "success");
        } else {
            redirigirConMensaje(request, response, "No se pudo eliminar el local.", "danger");
        }
    }

    private void mostrarListado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("librerias", libreriaLogic.getAll());
        request.getRequestDispatcher("pages/ListarLibrerias.jsp").forward(request, response);
    }

    private void redirigirConMensaje(HttpServletRequest request, HttpServletResponse response,
                                     String mensaje, String tipo) throws IOException {
        request.getSession().setAttribute("mensaje", mensaje);
        request.getSession().setAttribute("tipoMensaje", tipo);
        response.sendRedirect(request.getContextPath() + "/librerias");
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