package servlet;

import java.io.IOException;
import java.util.LinkedList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.ItemCarrito;
import entities.Pedido;
import entities.Persona;
import filter.AccesoFilter;
import logic.CarritoLogic;
import logic.CompraException;
import logic.PedidoLogic;

@WebServlet("/compra")
public class CompraServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CarritoLogic carritoLogic = new CarritoLogic();
    private final PedidoLogic pedidoLogic = new PedidoLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        LinkedList<ItemCarrito> carrito = CarritoServlet.obtenerCarrito(request.getSession());
        String aviso = carritoLogic.actualizarPreciosYStock(carrito);

        if (carrito.isEmpty()) {
            request.getSession().setAttribute("mensaje",
                    (aviso != null) ? aviso : "Tu carrito está vacío.");
            request.getSession().setAttribute("tipoMensaje", "warning");
            response.sendRedirect(request.getContextPath() + "/carrito");
            return;
        }
        if (aviso != null) {
            request.setAttribute("aviso", aviso);
        }

        Persona usuario = AccesoFilter.getUsuario(request);
        request.setAttribute("direccion", usuario.getDireccion());
        mostrarFormulario(request, response, carrito);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        LinkedList<ItemCarrito> carrito = CarritoServlet.obtenerCarrito(request.getSession());
        Persona usuario = AccesoFilter.getUsuario(request);
        String metodo = request.getParameter("metodoPago");
        String direccion = request.getParameter("txtDireccion");

        try {
            Pedido pedido = pedidoLogic.confirmarCompra(usuario, carrito, direccion, metodo,
                    request.getParameter("txtTarjeta"),
                    request.getParameter("txtVencimiento"),
                    request.getParameter("txtCodigo"));

            carrito.clear();
            request.getSession().setAttribute("mensaje",
                    "¡Gracias por tu compra! Pedido #" + pedido.getId() + " confirmado. Operación " + pedido.getNroOperacion() + ".");
            request.getSession().setAttribute("tipoMensaje", "success");
            response.sendRedirect(request.getContextPath() + "/mis-pedidos?id=" + pedido.getId());

        } catch (CompraException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("direccion", direccion);
            request.setAttribute("metodoPago", metodo);
            carritoLogic.actualizarPreciosYStock(carrito);
            if (carrito.isEmpty()) {
                request.getSession().setAttribute("mensaje", e.getMessage());
                request.getSession().setAttribute("tipoMensaje", "danger");
                response.sendRedirect(request.getContextPath() + "/carrito");
                return;
            }
            mostrarFormulario(request, response, carrito);
        }
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   LinkedList<ItemCarrito> carrito) throws ServletException, IOException {
        request.setAttribute("carrito", carrito);
        request.setAttribute("total", carritoLogic.getTotal(carrito));
        request.getRequestDispatcher("pages/Checkout.jsp").forward(request, response);
    }
}