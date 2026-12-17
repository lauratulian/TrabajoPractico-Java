package servlet;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import data.DataAccessException;
import entities.Consulta;
import entities.Persona;
import filter.AccesoFilter;
import logic.ConsultaLogic;

@WebServlet("/contacto")
public class ContactoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(ContactoServlet.class.getName());

    private final ConsultaLogic consultaLogic = new ConsultaLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Persona usuario = AccesoFilter.getUsuario(request);
        if (usuario != null) {
            Consulta c = new Consulta();
            c.setNombre(usuario.getNombre());
            c.setMail(usuario.getMail());
            request.setAttribute("consulta", c);
        }
        request.getRequestDispatcher("pages/Contacto.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Consulta c = new Consulta();
        c.setNombre(limpiar(request.getParameter("txtNombre")));
        c.setMail(limpiar(request.getParameter("txtMail")));
        c.setAsunto(limpiar(request.getParameter("txtAsunto")));
        c.setMensaje(limpiar(request.getParameter("txtMensaje")));

        String error = consultaLogic.validar(c);
        if (error == null) {
            try {
                consultaLogic.add(c);
            } catch (DataAccessException e) {
                LOG.log(Level.SEVERE, "No se pudo guardar la consulta de " + c.getMail(), e);
                error = "No pudimos enviar tu consulta. Probá de nuevo en unos minutos.";
            }
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("consulta", c);
            request.getRequestDispatcher("pages/Contacto.jsp").forward(request, response);
            return;
        }

        request.getSession().setAttribute("mensaje", "¡Gracias! Recibimos tu consulta y te vamos a responder por mail.");
        request.getSession().setAttribute("tipoMensaje", "success");
        response.sendRedirect(request.getContextPath() + "/contacto");
    }

    private String limpiar(String valor) {
        return (valor == null) ? null : valor.trim();
    }
}