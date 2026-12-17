package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.Pedido;
import entities.Persona;
import filter.AccesoFilter;
import logic.PedidoLogic;

@WebServlet("/mis-pedidos")
public class MisPedidosServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final PedidoLogic pedidoLogic = new PedidoLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Persona usuario = AccesoFilter.getUsuario(request);
        String id = request.getParameter("id");

        if (id != null) {
            Pedido pedido = pedidoLogic.getById(leerId(id));
            if (pedido == null || pedido.getCliente().getId() != usuario.getId()) {
                redirigirConMensaje(request, response, "El pedido no existe.", "danger", null);
                return;
            }
            request.setAttribute("pedido", pedido);
            request.setAttribute("vistaAdmin", false);
            request.getRequestDispatcher("pages/DetallePedido.jsp").forward(request, response);
            return;
        }

        request.setAttribute("pedidos", pedidoLogic.getByCliente(usuario));
        request.getRequestDispatcher("pages/MisPedidos.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Persona usuario = AccesoFilter.getUsuario(request);
        int idPedido = leerId(request.getParameter("id"));
        String accion = request.getParameter("accion");
        String error;
        String exito;

        if ("ConfirmarRecepcion".equals(accion)) {
            error = pedidoLogic.confirmarRecepcion(idPedido, usuario);
            exito = "¡Listo! Confirmaste que recibiste el pedido.";
        } else if ("Cancelar".equals(accion)) {
            error = pedidoLogic.cancelar(idPedido, usuario, false);
            exito = "Pedido cancelado. Si pagaste con tarjeta, el reintegro se hace en tu próximo resumen.";
        } else {
            response.sendRedirect(request.getContextPath() + "/mis-pedidos");
            return;
        }

        if (error != null) {
            redirigirConMensaje(request, response, error, "danger", idPedido);
        } else {
            redirigirConMensaje(request, response, exito, "success", idPedido);
        }
    }

    private void redirigirConMensaje(HttpServletRequest request, HttpServletResponse response,
                                     String mensaje, String tipo, Integer idPedido) throws IOException {
        request.getSession().setAttribute("mensaje", mensaje);
        request.getSession().setAttribute("tipoMensaje", tipo);
        String destino = request.getContextPath() + "/mis-pedidos";
        if (idPedido != null && idPedido > 0) {
            destino += "?id=" + idPedido;
        }
        response.sendRedirect(destino);
    }

    private int leerId(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}