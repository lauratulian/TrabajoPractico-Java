package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.Autor;
import logic.AutorLogic;

@WebServlet("/autores")
public class AutorServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final AutorLogic autorLogic = new AutorLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if ("Editar".equals(request.getParameter("accion"))) {
            Autor buscado = new Autor();
            buscado.setId(leerId(request));
            Autor autor = autorLogic.getById(buscado);
            if (autor == null) {
                redirigirConMensaje(request, response, "El autor no existe.", "danger");
                return;
            }
            request.setAttribute("autor", autor);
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
            autorLogic.reactivar(leerId(request));
            redirigirConMensaje(request, response, "Autor reactivado.", "success");
        } else {
            response.sendRedirect(request.getContextPath() + "/autores");
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response, boolean esAlta)
            throws ServletException, IOException {

        Autor autor = new Autor();
        autor.setDescripcion(limpiar(request.getParameter("txtDescripcion")));
        if (!esAlta) {
            autor.setId(leerId(request));
        }

        String error = null;
        if (autor.getDescripcion() == null || autor.getDescripcion().isEmpty()) {
            error = "El nombre es obligatorio.";
        } else if (autorLogic.existeDescripcion(autor.getDescripcion(), autor.getId())) {
            Autor existente = autorLogic.getByDesc(autor.getDescripcion());
            error = existente.isActivo()
                    ? "Ya existe un autor con ese nombre."
                    : "Ya existe un autor con ese nombre, pero está dado de baja. Reactivalo desde la lista.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("autor", autor);
            mostrarListado(request, response);
            return;
        }

        if (esAlta) {
            autorLogic.add(autor);
            redirigirConMensaje(request, response, "Autor agregado.", "success");
        } else {
            autorLogic.update(autor);
            redirigirConMensaje(request, response, "Autor actualizado.", "success");
        }
    }

    private void darDeBaja(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int librosActivos = autorLogic.darDeBaja(leerId(request));
        if (librosActivos == 0) {
            redirigirConMensaje(request, response, "Autor dado de baja.", "success");
        } else {
            redirigirConMensaje(request, response,
                    "No se puede dar de baja: tiene " + librosActivos + (librosActivos == 1 ? " libro activo" : " libros activos")
                    + ". Primero dalos de baja o cambiales el autor.", "warning");
        }
    }

    private void mostrarListado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("autores", autorLogic.getAll());
        request.getRequestDispatcher("pages/ListarAutores.jsp").forward(request, response);
    }

    private void redirigirConMensaje(HttpServletRequest request, HttpServletResponse response,
                                     String mensaje, String tipo) throws IOException {
        request.getSession().setAttribute("mensaje", mensaje);
        request.getSession().setAttribute("tipoMensaje", tipo);
        response.sendRedirect(request.getContextPath() + "/autores");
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