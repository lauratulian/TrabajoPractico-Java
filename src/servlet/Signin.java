package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import entities.Persona;
import logic.PersonaLogic;

/**
 * Servlet implementation class Signin
 */
@WebServlet("/signin")
public class Signin extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public Signin() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Cerrar sesion: signin?accion=Salir
        if ("Salir".equalsIgnoreCase(request.getParameter("accion"))) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
        }
        response.sendRedirect(request.getContextPath() + "/controlador?menu=Principal");
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        try {
            String accion = request.getParameter("accion");

            if ("Ingresar".equalsIgnoreCase(accion)) {

                String mail = request.getParameter("txtmail");
                String pass = request.getParameter("txtpass");

                Persona persona = new Persona();
                persona.setMail(mail);
                persona.setContrasenia(pass);

                PersonaLogic ctrl = new PersonaLogic();

                Persona personaLogin = ctrl.validate(persona);

                if (personaLogin != null) {
                	 HttpSession session = request.getSession(true);
                     request.changeSessionId();
                     session.setAttribute("usuario", personaLogin);

                     String volverA = (String) session.getAttribute("volverA");
                     if (volverA != null) {
                         session.removeAttribute("volverA");
                         response.sendRedirect(volverA);
                     } else {
                         response.sendRedirect(request.getContextPath() + "/controlador?menu=Principal");
                     }
                } else {
                    request.setAttribute("error", "Usuario o contraseña incorrectos");
                    request.getRequestDispatcher("pages/Login.jsp").forward(request, response);
                }

            } else {
            	response.sendRedirect(request.getContextPath() + "/pages/Login.jsp");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error interno del servidor");
	    }
	}
}
