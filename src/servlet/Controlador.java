package servlet;

import java.io.IOException;
import java.util.LinkedList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.Autor;
import entities.Categoria;
import entities.Editorial;
import entities.Libro;
import entities.Persona;
import filter.AccesoFilter;
import logic.AutorLogic;
import logic.CategoriaLogic;
import logic.EditorialLogic;
import logic.LibroLogic;

@WebServlet("/controlador")
public class Controlador extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CategoriaLogic categoriaLogic = new CategoriaLogic();
    private final AutorLogic autorLogic = new AutorLogic();
    private final EditorialLogic editorialLogic = new EditorialLogic();
    private final LibroLogic libroLogic = new LibroLogic();

    protected void procesarRequest(HttpServletRequest request, HttpServletResponse response,
                                   String menu, String accion)
            throws ServletException, IOException {

        if ("Principal".equals(menu)) {
            request.setAttribute("libros", libroLogic.getAll());
            request.getRequestDispatcher("pages/Principal.jsp").forward(request, response);
            return;
        }

        if ("Contacto".equals(menu)) {
            request.getRequestDispatcher("pages/Contacto.jsp").forward(request, response);
            return;
        }

        if ("Local".equals(menu)) {
            request.getRequestDispatcher("pages/Local.jsp").forward(request, response);
            return;
        }

        if ("Ventas".equals(menu)) {
            Persona usuario = AccesoFilter.getUsuario(request);
            if (!AccesoFilter.tieneRol(usuario, AccesoFilter.ROL_CLIENTE)) {
                response.sendRedirect(request.getContextPath() + "/pages/AccesoDenegado.jsp");
                return;
            }
            request.getRequestDispatcher("pages/Ventas.jsp").forward(request, response);
            return;
        }

        if ("Catalogo".equals(menu)) {
            mostrarCatalogo(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/controlador?menu=Principal");
    }

    private void mostrarCatalogo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String tipo = request.getParameter("tipo");
        int id = leerId(request);

        LinkedList<Libro> libros = null;
        String titulo = null;

        if ("categoria".equals(tipo)) {
            Categoria buscada = new Categoria();
            buscada.setId(id);
            Categoria categoria = categoriaLogic.getById(buscada);
            if (categoria != null) {
                libros = libroLogic.getByCategoria(categoria);
                titulo = "Categoría: " + categoria.getDescripcion();
            }
        } else if ("autor".equals(tipo)) {
            Autor buscado = new Autor();
            buscado.setId(id);
            Autor autor = autorLogic.getById(buscado);
            if (autor != null) {
                libros = libroLogic.getByAutor(autor);
                titulo = "Autor: " + autor.getDescripcion();
            }
        } else if ("editorial".equals(tipo)) {
            Editorial buscada = new Editorial();
            buscada.setId(id);
            Editorial editorial = editorialLogic.getById(buscada);
            if (editorial != null) {
                libros = libroLogic.getByEditorial(editorial);
                titulo = "Editorial: " + editorial.getDescripcion();
            }
        }

        if (libros == null) {
            request.setAttribute("categorias", categoriaLogic.getAll());
            request.setAttribute("autores", autorLogic.getAll());
            request.setAttribute("editoriales", editorialLogic.getAll());
            request.getRequestDispatcher("pages/Catalogo.jsp").forward(request, response);
            return;
        }

        request.setAttribute("libros", libros);
        request.setAttribute("titulo", titulo);
        request.getRequestDispatcher("pages/CatalogoLibros.jsp").forward(request, response);
    }

    private int leerId(HttpServletRequest request) {
        try {
            return Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        procesarRequest(request, response,
                request.getParameter("menu"),
                request.getParameter("accion"));
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        procesarRequest(request, response,
                request.getParameter("menu"),
                request.getParameter("accion"));
    }
}