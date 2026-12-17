package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.Pedido;
import filter.AccesoFilter;
import logic.PedidoLogic;

@WebServlet("/ventas")
public class VentaServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final PedidoLogic pedidoLogic = new PedidoLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");

        if (id != null) {
            Pedido pedido = pedidoLogic.getById(leerId(id));
            if (pedido == null) {
                redirigirConMensaje(request, response, "El pedido no existe.", "danger", null);
                return;
            }
            request.setAttribute("pedido", pedido);
            request.setAttribute("vistaAdmin", true);
            request.getRequestDispatcher("pages/DetallePedido.jsp").forward(request, response);
            return;
        }

        String estado = request.getParameter("estado");
        if (estado != null && estado.isEmpty()) {
            estado = null;
        }
        request.setAttribute("estadoFiltro", estado);
        request.setAttribute("pedidos", pedidoLogic.getVentas(estado));
        request.getRequestDispatcher("pages/ListarVentas.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int idPedido = leerId(request.getParameter("id"));
        String accion = request.getParameter("accion");
        String error;
        String exito;

        if ("MarcarEnviado".equals(accion)) {
            error = pedidoLogic.marcarEnviado(idPedido);
            exito = "Pedido #" + idPedido + " marcado como enviado.";
        } else if ("Cancelar".equals(accion)) {
            error = pedidoLogic.cancelar(idPedido, AccesoFilter.getUsuario(request), true);
            exito = "Pedido #" + idPedido + " cancelado. Se devolvió el stock.";
        } else {
            response.sendRedirect(request.getContextPath() + "/ventas");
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
        String destino = request.getContextPath() + "/ventas";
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