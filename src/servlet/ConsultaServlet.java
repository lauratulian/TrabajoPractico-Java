package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import logic.ConsultaLogic;

@WebServlet("/consultas")
public class ConsultaServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ConsultaLogic consultaLogic = new ConsultaLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String filtro = filtroValido(request.getParameter("filtro"));
        request.setAttribute("filtro", filtro);
        request.setAttribute("consultas", consultaLogic.getAll(filtro));
        request.setAttribute("pendientes", consultaLogic.contarPendientes());
        request.getRequestDispatcher("pages/ListarConsultas.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        String filtro = filtroValido(request.getParameter("filtro"));
        int id = leerId(request.getParameter("id"));

        if (id > 0) {
            String mensaje = null;
            if ("Respondida".equals(accion)) {
                consultaLogic.marcarRespondida(id, true);
                mensaje = "Consulta marcada como respondida.";
            } else if ("Pendiente".equals(accion)) {
                consultaLogic.marcarRespondida(id, false);
                mensaje = "La consulta volvió a pendientes.";
            } else if ("Eliminar".equals(accion)) {
                consultaLogic.delete(id);
                mensaje = "Consulta eliminada.";
            }
            if (mensaje != null) {
                request.getSession().setAttribute("mensaje", mensaje);
                request.getSession().setAttribute("tipoMensaje", "success");
            }
        }
        response.sendRedirect(request.getContextPath() + "/consultas?filtro=" + filtro);
    }

    private String filtroValido(String filtro) {
        if (ConsultaLogic.RESPONDIDAS.equals(filtro) || ConsultaLogic.TODAS.equals(filtro)) {
            return filtro;
        }
        return ConsultaLogic.PENDIENTES;
    }

    private int leerId(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}