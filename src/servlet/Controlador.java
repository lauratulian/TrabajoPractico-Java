package servlet;

import java.io.IOException;
import java.util.LinkedList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.Categoria;
import entities.FiltroLibros;
import logic.CategoriaLogic;
import logic.EditorialLogic;
import logic.LibreriaLogic;
import logic.AutorLogic;
import logic.LibroLogic; 

@WebServlet("/controlador")
public class Controlador extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CategoriaLogic categoriaLogic = new CategoriaLogic();
    private final AutorLogic autorLogic = new AutorLogic();
    private final EditorialLogic editorialLogic = new EditorialLogic();
    private final LibroLogic libroLogic = new LibroLogic();
    private final LibreriaLogic libreriaLogic = new LibreriaLogic();

    protected void procesarRequest(HttpServletRequest request, HttpServletResponse response,
                                   String menu, String accion)
            throws ServletException, IOException {

        if ("Principal".equals(menu)) {
            request.setAttribute("libros", libroLogic.getNovedades());
            request.setAttribute("categorias", categoriaLogic.getConLibros());
            request.getRequestDispatcher("pages/Principal.jsp").forward(request, response);
            return;
        }

        if ("Local".equals(menu)) {
            request.setAttribute("librerias", libreriaLogic.getAll());
            request.getRequestDispatcher("pages/Local.jsp").forward(request, response);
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

        FiltroLibros filtro = new FiltroLibros();
        filtro.setTexto(request.getParameter("q"));
        filtro.setIdCategoria(leerEntero(request.getParameter("categoria")));
        filtro.setIdAutor(leerEntero(request.getParameter("autor")));
        filtro.setIdEditorial(leerEntero(request.getParameter("editorial")));
        filtro.setSoloConStock("1".equals(request.getParameter("stock")));
        filtro.setOrden(request.getParameter("orden"));

        // Links viejos del tipo ?tipo=autor&id=3 (por ejemplo, los de las tarjetas) siguen funcionando
        String tipo = request.getParameter("tipo");
        int id = leerId(request);
        if ("categoria".equals(tipo)) {
            filtro.setIdCategoria(id);
        } else if ("autor".equals(tipo)) {
            filtro.setIdAutor(id);
        } else if ("editorial".equals(tipo)) {
            filtro.setIdEditorial(id);
        }

        LinkedList<Categoria> categorias = categoriaLogic.getConLibros();
        int totalLibros = 0;
        for (Categoria c : categorias) {
            totalLibros += c.getCantidadLibros();
        }

        request.setAttribute("filtro", filtro);
        request.setAttribute("libros", libroLogic.buscar(filtro));
        request.setAttribute("categorias", categorias);
        request.setAttribute("totalLibros", totalLibros);
        request.setAttribute("autores", autorLogic.getActivos());
        request.setAttribute("editoriales", editorialLogic.getActivos());
        request.getRequestDispatcher("pages/Catalogo.jsp").forward(request, response);
    }

    private int leerEntero(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return 0;
        }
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