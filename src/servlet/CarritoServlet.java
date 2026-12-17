package servlet;

import java.io.IOException;
import java.util.LinkedList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import entities.ItemCarrito;
import logic.CarritoLogic;

@WebServlet("/carrito")
public class CarritoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CarritoLogic carritoLogic = new CarritoLogic();

    @SuppressWarnings("unchecked")
    public static LinkedList<ItemCarrito> obtenerCarrito(HttpSession session) {
        LinkedList<ItemCarrito> carrito = (LinkedList<ItemCarrito>) session.getAttribute("carrito");
        if (carrito == null) {
            carrito = new LinkedList<>();
            session.setAttribute("carrito", carrito);
        }
        return carrito;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        LinkedList<ItemCarrito> carrito = obtenerCarrito(request.getSession());

        String aviso = carritoLogic.actualizarPreciosYStock(carrito);
        if (aviso != null) {
            request.setAttribute("aviso", aviso);
        }

        request.setAttribute("total", carritoLogic.getTotal(carrito));
        request.getRequestDispatcher("pages/Carrito.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        LinkedList<ItemCarrito> carrito = obtenerCarrito(request.getSession());
        String accion = request.getParameter("accion");
        int idLibro = leerEntero(request.getParameter("id"), 0);
        String error = null;

        if ("Agregar".equals(accion)) {
            error = carritoLogic.agregar(carrito, idLibro, leerEntero(request.getParameter("cantidad"), 1));
            if (error == null) {
                mensaje(request, "Agregaste el libro al carrito.", "success");
            }
        } else if ("Actualizar".equals(accion)) {
            error = carritoLogic.cambiarCantidad(carrito, idLibro, leerEntero(request.getParameter("cantidad"), 1));
        } else if ("Quitar".equals(accion)) {
            carritoLogic.quitar(carrito, idLibro);
        } else if ("Vaciar".equals(accion)) {
            carrito.clear();
        }

        if (error != null) {
            mensaje(request, error, "danger");
        }
        response.sendRedirect(request.getContextPath() + "/carrito");
    }

    private void mensaje(HttpServletRequest request, String texto, String tipo) {
        request.getSession().setAttribute("mensaje", texto);
        request.getSession().setAttribute("tipoMensaje", tipo);
    }

    private int leerEntero(String valor, int porDefecto) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}