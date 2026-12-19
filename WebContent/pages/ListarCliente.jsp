<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Persona" %>
<%@ page import="entities.Rol" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="filter.AccesoFilter" %>
<%@ page import="util.Html" %>
<%!
    private String v(String valor) { return (valor == null) ? "" : Html.escapar(valor); }
%>
<%
    LinkedList<Persona> personas = (LinkedList<Persona>) request.getAttribute("personas");
    Persona yo = AccesoFilter.getUsuario(request);
    String ctx = request.getContextPath();
    int dadosDeBaja = 0;
    for (Persona p : personas) {
        if (!p.isActivo()) { dadosDeBaja++; }
    }
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="clientes"/></jsp:include>

<div class="container my-4">

    <div class="d-flex justify-content-between align-items-center mb-1">
        <h3 class="mb-0">Clientes</h3>
        <a class="btn btn-primary btn-flecha" href="<%= ctx %>/clientes?accion=Nuevo">Nuevo cliente</a>
    </div>
    <p class="text-muted mb-4">
        <%= personas.size() - dadosDeBaja %> activos<% if (dadosDeBaja > 0) { %> · <%= dadosDeBaja %> dados de baja<% } %>
    </p>

    <jsp:include page="mensaje.jsp"/>

    <div class="table-responsive">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th>Cliente</th>
                    <th>DNI</th>
                    <th>Contacto</th>
                    <th>Roles</th>
                    <th>Estado</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
                <% for (Persona per : personas) {
                    boolean soyYo = yo != null && yo.getId() == per.getId();
                %>
                <tr class="<%= per.isActivo() ? "" : "fila-baja" %>">
                    <td>
                        <div class="fw-semibold"><%= v(per.getNombre()) %><%= soyYo ? " <span class=\"text-muted small\">(vos)</span>" : "" %></div>
                        <small class="text-muted"><%= v(per.getMail()) %></small>
                    </td>
                    <td><%= v(per.getDni()) %></td>
                    <td class="small">
                        <%= v(per.getTelefono()) %>
                        <% if (per.getDireccion() != null && !per.getDireccion().isEmpty()) { %>
                            <div class="text-muted"><%= v(per.getDireccion()) %></div>
                        <% } %>
                    </td>
                    <td>
                        <% for (Rol r : per.getAllRoles().values()) { %>
                            <span class="badge <%= r.getId() == 1 ? "bg-dark" : "bg-info" %>"><%= v(r.getDescripcion()) %></span>
                        <% } %>
                    </td>
                    <td>
                        <% if (per.isActivo()) { %>
                            <span class="estado estado-entregado">Activo</span>
                        <% } else { %>
                            <span class="estado estado-cancelado">Dado de baja</span>
                        <% } %>
                    </td>
                    <td class="text-end text-nowrap acciones">
                        <a class="btn btn-warning btn-sm"
                           href="<%= ctx %>/clientes?accion=Editar&id=<%= per.getId() %>">Editar</a>
                        <a class="btn btn-warning btn-sm"
                           href="<%= ctx %>/clientes?accion=Roles&id=<%= per.getId() %>">Roles</a>

                        <% if (!per.isActivo()) { %>
                            <form action="<%= ctx %>/clientes" method="post" class="d-inline">
                                <input type="hidden" name="accion" value="Reactivar">
                                <input type="hidden" name="id" value="<%= per.getId() %>">
                                <button type="submit" class="btn btn-warning btn-sm">Reactivar</button>
                            </form>
                        <% } else if (!soyYo) { %>
                            <%-- La baja va por POST (nunca un link GET), con confirmación --%>
                            <form action="<%= ctx %>/clientes" method="post" class="d-inline"
                                  onsubmit="return confirm('¿Dar de baja a <%= v(per.getNombre()) %>? No va a poder ingresar, pero sus pedidos se conservan.');">
                                <input type="hidden" name="accion" value="Baja">
                                <input type="hidden" name="id" value="<%= per.getId() %>">
                                <button type="submit" class="btn btn-danger btn-sm">Dar de baja</button>
                            </form>
                        <% } %>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>
