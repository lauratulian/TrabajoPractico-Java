package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.Categoria;
import logic.CategoriaLogic;

@WebServlet("/categorias")
public class CategoriaServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CategoriaLogic categoriaLogic = new CategoriaLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if ("Editar".equals(request.getParameter("accion"))) {
            Categoria buscada = new Categoria();
            buscada.setId(leerId(request));
            Categoria categoria = categoriaLogic.getById(buscada);
            if (categoria == null) {
                redirigirConMensaje(request, response, "La categoría no existe.", "danger");
                return;
            }
            request.setAttribute("categoria", categoria);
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
            response.sendRedirect(request.getContextPath() + "/categorias");
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response, boolean esAlta)
            throws ServletException, IOException {

        Categoria categoria = new Categoria();
        categoria.setDescripcion(limpiar(request.getParameter("txtDescripcion")));
        if (!esAlta) {
            categoria.setId(leerId(request));
        }

        String error = null;
        if (categoria.getDescripcion() == null || categoria.getDescripcion().isEmpty()) {
            error = "La descripción es obligatoria.";
        } else if (categoriaLogic.existeDescripcion(categoria.getDescripcion(), categoria.getId())) {
            error = "Ya existe una categoría con ese nombre.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("categoria", categoria);
            mostrarListado(request, response);
            return;
        }

        if (esAlta) {
            categoriaLogic.add(categoria);
            redirigirConMensaje(request, response, "Categoría agregada.", "success");
        } else {
            categoriaLogic.update(categoria);
            redirigirConMensaje(request, response, "Categoría actualizada.", "success");
        }
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Categoria categoria = new Categoria();
        categoria.setId(leerId(request));

        if (categoriaLogic.delete(categoria)) {
            redirigirConMensaje(request, response, "Categoría eliminada.", "success");
        } else {
            redirigirConMensaje(request, response,
                    "No se puede eliminar: hay libros en esa categoría.", "danger");
        }
    }

    private void mostrarListado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("categorias", categoriaLogic.getAll());
        request.getRequestDispatcher("pages/ListarCategorias.jsp").forward(request, response);
    }

    private void redirigirConMensaje(HttpServletRequest request, HttpServletResponse response,
                                     String mensaje, String tipo) throws IOException {
        request.getSession().setAttribute("mensaje", mensaje);
        request.getSession().setAttribute("tipoMensaje", tipo);
        response.sendRedirect(request.getContextPath() + "/categorias");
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