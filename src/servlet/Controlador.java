package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.Persona;
import filter.AccesoFilter;
import logic.CategoriaLogic;

@WebServlet("/controlador")
public class Controlador extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CategoriaLogic categoriaLogic = new CategoriaLogic();

    protected void procesarRequest(HttpServletRequest request, HttpServletResponse response,
                                   String menu, String accion)
            throws ServletException, IOException {

        if ("Principal".equals(menu)) {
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
            response.sendRedirect(request.getContextPath() + "/controlador?menu=Categoria&accion=Listar");
            return;
        }

        if ("Categoria".equals(menu)) {
            if ("Listar".equals(accion)) {
                request.setAttribute("categorias", categoriaLogic.getAll());
                request.getRequestDispatcher("pages/Catalogo.jsp").forward(request, response);
                return;
            }
        }

        response.sendRedirect(request.getContextPath() + "/controlador?menu=Principal");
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