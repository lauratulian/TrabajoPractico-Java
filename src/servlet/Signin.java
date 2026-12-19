package servlet;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import data.DataAccessException;
import entities.Persona;
import logic.PersonaLogic;

@WebServlet("/signin")
public class Signin extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final Logger LOG = Logger.getLogger(Signin.class.getName());

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		if ("Salir".equalsIgnoreCase(request.getParameter("accion"))) {
			HttpSession session = request.getSession(false);
			if (session != null) {
				session.invalidate();
			}
		}
		response.sendRedirect(request.getContextPath() + "/controlador?menu=Principal");
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		if (!"Ingresar".equalsIgnoreCase(request.getParameter("accion"))) {
			response.sendRedirect(request.getContextPath() + "/pages/Login.jsp");
			return;
		}

		String mail = request.getParameter("txtmail");
		String contrasenia = request.getParameter("txtpass");

		Persona personaLogin;
		try {
			personaLogin = new PersonaLogic().validate(mail, contrasenia);
		} catch (DataAccessException e) {
			LOG.log(Level.SEVERE, "No se pudo validar el login", e);
			mostrarError(request, response, "No pudimos conectarnos con el sistema. Probá de nuevo en unos minutos.");
			return;
		}

		if (personaLogin == null) {
			mostrarError(request, response, "Usuario o contraseña incorrectos");
			return;
		}
		if (!personaLogin.isActivo()) {
			mostrarError(request, response, "Tu cuenta está dada de baja. Si creés que es un error, escribinos desde Contacto.");
			return;
		}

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
	}

	private void mostrarError(HttpServletRequest request, HttpServletResponse response, String error)
			throws ServletException, IOException {
		request.setAttribute("error", error);
		request.getRequestDispatcher("pages/Login.jsp").forward(request, response);
	}
}