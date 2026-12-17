<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Persona" %>
<%@ page import="entities.Rol" %>
<%@ page import="java.util.LinkedList" %>
<%
    LinkedList<Persona> personas = (LinkedList<Persona>) request.getAttribute("personas");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="clientes"/></jsp:include>

<div class="container my-4">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3 class="mb-0">Clientes</h3>
        <a class="btn btn-primary" href="<%= ctx %>/clientes?accion=Nuevo">+ Nuevo cliente</a>
    </div>

    <jsp:include page="mensaje.jsp"/>

    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead class="table-light">
                <tr>
                    <th>ID</th>
                    <th>DNI</th>
                    <th>Nombre</th>
                    <th>Mail</th>
                    <th>Dirección</th>
                    <th>Teléfono</th>
                    <th>Adicional</th>
                    <th>Roles</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
                <% for (Persona per : personas) { %>
                <tr>
                    <td><%= per.getId() %></td>
                    <td><%= per.getDni() %></td>
                    <td><%= per.getNombre() %></td>
                    <td><%= per.getMail() %></td>
                    <td><%= (per.getDireccion() != null) ? per.getDireccion() : "" %></td>
                    <td><%= (per.getTelefono() != null) ? per.getTelefono() : "" %></td>
                    <td><%= (per.getAdicional() != null) ? per.getAdicional() : "" %></td>
                    <td>
                        <% for (Rol r : per.getAllRoles().values()) { %>
                            <span class="badge <%= r.getId() == 1 ? "bg-dark" : "bg-info" %>"><%= r.getDescripcion() %></span>
                        <% } %>
                    </td>
                    <td class="text-end text-nowrap">
                        <a class="btn btn-warning btn-sm"
                           href="<%= ctx %>/clientes?accion=Editar&id=<%= per.getId() %>">Editar</a>
                        <a class="btn btn-outline-dark btn-sm"
                           href="<%= ctx %>/clientes?accion=Roles&id=<%= per.getId() %>">Roles</a>

                        <%-- Eliminar va por POST (nunca un link GET), con confirmacion --%>
                        <form action="<%= ctx %>/clientes" method="post" class="d-inline"
                              onsubmit="return confirm('¿Eliminar a <%= per.getNombre() %>?');">
                            <input type="hidden" name="accion" value="Eliminar">
                            <input type="hidden" name="id" value="<%= per.getId() %>">
                            <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                        </form>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>