package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entities.Persona;
import entities.Rol;
import filter.AccesoFilter;
import logic.PersonaLogic;
import logic.RolLogic;
import logic.PoliticaContrasenia;

@WebServlet("/clientes")
public class ClienteServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final PersonaLogic personaLogic = new PersonaLogic();
    private final RolLogic rolLogic = new RolLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        if ("Nuevo".equals(accion)) {
            request.getRequestDispatcher("pages/AltaCliente.jsp").forward(request, response);
            return;
        }

        if ("Editar".equals(accion)) {
            Persona persona = personaLogic.getById(leerId(request));
            if (persona == null) {
                redirigirConMensaje(request, response, "El cliente no existe.", "danger");
                return;
            }
            request.setAttribute("persona", persona);
            request.getRequestDispatcher("pages/EditarCliente.jsp").forward(request, response);
            return;
        }

        if ("Roles".equals(accion)) {
            Persona persona = personaLogic.getById(leerId(request));
            if (persona == null) {
                redirigirConMensaje(request, response, "El cliente no existe.", "danger");
                return;
            }
            request.setAttribute("persona", persona);
            request.setAttribute("roles", rolLogic.getAll());
            request.getRequestDispatcher("pages/RolesCliente.jsp").forward(request, response);
            return;
        }

        request.setAttribute("personas", personaLogic.getAll());
        request.getRequestDispatcher("pages/ListarCliente.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        if ("Agregar".equals(accion)) {
            agregar(request, response);
        } else if ("Actualizar".equals(accion)) {
            actualizar(request, response);
        } else if ("Baja".equals(accion)) {
            darDeBaja(request, response);
        } else if ("Reactivar".equals(accion)) {
            reactivar(request, response);
        } else if ("GuardarRoles".equals(accion)) {
            guardarRoles(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/clientes");
        }
    }

    private void agregar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Persona p = leerFormulario(request);
        p.setContrasenia(request.getParameter("txtPassword"));
        p.addRol(crearRol(AccesoFilter.ROL_CLIENTE));

        String error = validar(p, true);
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("persona", p);
            request.getRequestDispatcher("pages/AltaCliente.jsp").forward(request, response);
            return;
        }

        personaLogic.add(p);
        redirigirConMensaje(request, response, "Cliente agregado correctamente.", "success");
    }

    private void actualizar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Persona p = leerFormulario(request);
        p.setId(leerId(request));

        String error = validar(p, false);
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("persona", p);
            request.getRequestDispatcher("pages/EditarCliente.jsp").forward(request, response);
            return;
        }

        personaLogic.update(p);
        redirigirConMensaje(request, response, "Cliente actualizado correctamente.", "success");
    }

    private void darDeBaja(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = leerId(request);
        Persona usuario = AccesoFilter.getUsuario(request);

        if (usuario != null && usuario.getId() == id) {
            redirigirConMensaje(request, response, "No podés dar de baja tu propio usuario.", "warning");
            return;
        }

        personaLogic.darDeBaja(id);
        redirigirConMensaje(request, response,
                "Cliente dado de baja. Ya no puede ingresar, pero sus pedidos se conservan.", "success");
    }

    private void reactivar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        personaLogic.reactivar(leerId(request));
        redirigirConMensaje(request, response, "Cliente reactivado. Ya puede volver a ingresar.", "success");
    }

    private void guardarRoles(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Persona persona = personaLogic.getById(leerId(request));
        if (persona == null) {
            redirigirConMensaje(request, response, "El cliente no existe.", "danger");
            return;
        }

        persona.getAllRoles().clear();
        String[] seleccionados = request.getParameterValues("roles");
        if (seleccionados != null) {
            for (String idRol : seleccionados) {
                try {
                    persona.addRol(crearRol(Integer.parseInt(idRol)));
                } catch (NumberFormatException e) {
                }
            }
        }

        Persona usuario = AccesoFilter.getUsuario(request);
        boolean esElMismo = usuario != null && usuario.getId() == persona.getId();

        if (persona.getAllRoles().isEmpty()) {
            redirigirConMensaje(request, response, "Una persona tiene que tener al menos un rol.", "warning");
            return;
        }
        if (esElMismo && !AccesoFilter.tieneRol(persona, AccesoFilter.ROL_ADMIN)) {
            redirigirConMensaje(request, response,
                    "No podés quitarte a vos misma el rol de usuario avanzado.", "warning");
            return;
        }

        if (!rolLogic.actualizarRolesDePersona(persona)) {
            redirigirConMensaje(request, response, "No se pudieron guardar los roles.", "danger");
            return;
        }

        if (esElMismo) {
            usuario.setRoles(persona.getAllRoles());
        }
        redirigirConMensaje(request, response, "Roles de " + persona.getNombre() + " actualizados.", "success");
    }

    private Persona leerFormulario(HttpServletRequest request) {
        Persona p = new Persona();
        p.setDni(limpiar(request.getParameter("txtDni")));
        p.setNombre(limpiar(request.getParameter("txtNombre")));
        p.setMail(limpiar(request.getParameter("txtMail")));
        p.setTelefono(limpiar(request.getParameter("txtTelefono")));
        p.setDireccion(limpiar(request.getParameter("txtDireccion")));
        p.setAdicional(limpiar(request.getParameter("txtAdicional")));
        return p;
    }

    private String validar(Persona p, boolean esAlta) {
        if (vacio(p.getDni()) || vacio(p.getNombre()) || vacio(p.getMail())) {
            return "DNI, nombre y mail son obligatorios.";
        }
        if (!p.getMail().contains("@")) {
            return "El mail no es válido.";
        }
        if (esAlta) {
            String errorContrasenia = PoliticaContrasenia.validar(p.getContrasenia());
            if (errorContrasenia != null) {
                return errorContrasenia;
            }
        }
        if (personaLogic.existeMail(p.getMail(), p.getId())) {
            return "Ya existe una persona con ese mail.";
        }
        if (personaLogic.existeDni(p.getDni(), p.getId())) {
            return "Ya existe una persona con ese DNI.";
        }
        return null;
    }

    private void redirigirConMensaje(HttpServletRequest request, HttpServletResponse response,
                                     String mensaje, String tipo) throws IOException {
        request.getSession().setAttribute("mensaje", mensaje);
        request.getSession().setAttribute("tipoMensaje", tipo);
        response.sendRedirect(request.getContextPath() + "/clientes");
    }

    private int leerId(HttpServletRequest request) {
        try {
            return Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private Rol crearRol(int id) {
        Rol r = new Rol();
        r.setId(id);
        return r;
    }

    private String limpiar(String valor) {
        return (valor == null) ? null : valor.trim();
    }

    private boolean vacio(String valor) {
        return valor == null || valor.isEmpty();
    }
}
