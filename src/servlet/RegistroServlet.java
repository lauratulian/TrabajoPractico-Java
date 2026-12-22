package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import entities.Persona;
import filter.AccesoFilter;
import logic.PersonaLogic;

/**
 * "Crear cuenta" desde la tienda.
 * GET muestra el formulario; POST crea la cuenta (siempre como Cliente) y deja a la persona logueada.
 */
@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final PersonaLogic personaLogic = new PersonaLogic();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// Si ya está logueada no tiene sentido registrarse de nuevo
		if (AccesoFilter.getUsuario(request) != null) {
			response.sendRedirect(request.getContextPath() + "/controlador?menu=Principal");
			return;
		}
		request.getRequestDispatcher("pages/Registro.jsp").forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		Persona p = new Persona();
		p.setNombre(limpiar(request.getParameter("txtNombre")));
		p.setDni(limpiar(request.getParameter("txtDni")));
		p.setMail(limpiar(request.getParameter("txtMail")));
		p.setTelefono(limpiar(request.getParameter("txtTelefono")));
		p.setDireccion(limpiar(request.getParameter("txtDireccion")));
		p.setContrasenia(request.getParameter("txtPassword"));

		String error = personaLogic.registrarCliente(p, request.getParameter("txtRepetir"));
		if (error != null) {
			// Volvemos al formulario con lo que escribió (menos las contraseñas)
			p.setContrasenia(null);
			request.setAttribute("error", error);
			request.setAttribute("persona", p);
			request.getRequestDispatcher("pages/Registro.jsp").forward(request, response);
			return;
		}

		// Queda logueada: mismo procedimiento que en Signin
		HttpSession session = request.getSession(true);
		request.changeSessionId();
		session.setAttribute("usuario", personaLogic.getById(p.getId()));

		String volverA = (String) session.getAttribute("volverA");
		if (volverA != null) {
			session.removeAttribute("volverA");
			response.sendRedirect(volverA);
		} else {
			response.sendRedirect(request.getContextPath() + "/controlador?menu=Principal");
		}
	}

	/** Saca espacios de más; si queda vacío devuelve null. */
	private String limpiar(String texto) {
		if (texto == null) {
			return null;
		}
		texto = texto.trim();
		return texto.isEmpty() ? null : texto;
	}
}