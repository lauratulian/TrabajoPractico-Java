package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.Editorial;
import logic.EditorialLogic;

@WebServlet("/editoriales")
public class EditorialServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final EditorialLogic editorialLogic = new EditorialLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if ("Editar".equals(request.getParameter("accion"))) {
            Editorial buscada = new Editorial();
            buscada.setId(leerId(request));
            Editorial editorial = editorialLogic.getById(buscada);
            if (editorial == null) {
                redirigirConMensaje(request, response, "La editorial no existe.", "danger");
                return;
            }
            request.setAttribute("editorial", editorial);
        }

        mostrarListado(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        if ("Agregar".equals(accion) || "Actualizar".equals(accion)) {
            guardar(request, response, "Agregar".equals(accion));
        } else if ("Baja".equals(accion)) {
            darDeBaja(request, response);
        } else if ("Reactivar".equals(accion)) {
            editorialLogic.reactivar(leerId(request));
            redirigirConMensaje(request, response, "Editorial reactivada.", "success");
        } else {
            response.sendRedirect(request.getContextPath() + "/editoriales");
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response, boolean esAlta)
            throws ServletException, IOException {

        Editorial editorial = new Editorial();
        editorial.setDescripcion(limpiar(request.getParameter("txtDescripcion")));
        if (!esAlta) {
            editorial.setId(leerId(request));
        }

        String error = null;
        if (editorial.getDescripcion() == null || editorial.getDescripcion().isEmpty()) {
            error = "El nombre es obligatorio.";
        } else if (editorialLogic.existeDescripcion(editorial.getDescripcion(), editorial.getId())) {
            Editorial existente = editorialLogic.getByDesc(editorial.getDescripcion());
            error = existente.isActivo()
                    ? "Ya existe una editorial con ese nombre."
                    : "Ya existe una editorial con ese nombre, pero está dada de baja. Reactivala desde la lista.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("editorial", editorial);
            mostrarListado(request, response);
            return;
        }

        if (esAlta) {
            editorialLogic.add(editorial);
            redirigirConMensaje(request, response, "Editorial agregada.", "success");
        } else {
            editorialLogic.update(editorial);
            redirigirConMensaje(request, response, "Editorial actualizada.", "success");
        }
    }

    private void darDeBaja(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int librosActivos = editorialLogic.darDeBaja(leerId(request));
        if (librosActivos == 0) {
            redirigirConMensaje(request, response, "Editorial dada de baja.", "success");
        } else {
            redirigirConMensaje(request, response,
                    "No se puede dar de baja: tiene " + librosActivos + (librosActivos == 1 ? " libro activo" : " libros activos")
                    + ". Primero dalos de baja o cambiales la editorial.", "warning");
        }
    }

    private void mostrarListado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("editoriales", editorialLogic.getAll());
        request.getRequestDispatcher("pages/ListarEditoriales.jsp").forward(request, response);
    }

    private void redirigirConMensaje(HttpServletRequest request, HttpServletResponse response,
                                     String mensaje, String tipo) throws IOException {
        request.getSession().setAttribute("mensaje", mensaje);
        request.getSession().setAttribute("tipoMensaje", tipo);
        response.sendRedirect(request.getContextPath() + "/editoriales");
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