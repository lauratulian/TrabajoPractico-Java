<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Muestra el mensaje guardado en la sesion (despues de agregar, editar o eliminar) y lo borra --%>
<%
    String mensaje = (String) session.getAttribute("mensaje");
    String tipoMensaje = (String) session.getAttribute("tipoMensaje");
    if (mensaje != null) {
        session.removeAttribute("mensaje");
        session.removeAttribute("tipoMensaje");
%>
    <div class="alert alert-<%= (tipoMensaje != null) ? tipoMensaje : "info" %> alert-dismissible fade show">
        <%= mensaje %>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
<%
    }
%>