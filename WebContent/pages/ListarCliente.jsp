<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Persona" %>
<%@ page import="entities.Rol" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="filter.AccesoFilter" %>
<%@ page import="util.Html" %>
<%!
    private String v(String valor) { return (valor == null) ? "" : Html.escapar(valor); }
    private String iniciales(String nombre) {
        if (nombre == null || nombre.isBlank()) { return "?"; }
        String[] partes = nombre.trim().split("\\s+");
        String ini = partes[0].substring(0, 1);
        if (partes.length > 1) { ini += partes[partes.length - 1].substring(0, 1); }
        return ini.toUpperCase();
    }
%>
<%
    LinkedList<Persona> personas = (LinkedList<Persona>) request.getAttribute("personas");
    Persona yo = AccesoFilter.getUsuario(request);
    String ctx = request.getContextPath();
    int dadosDeBaja = 0;
    for (Persona p : personas) {
        if (!p.isActivo()) { dadosDeBaja++; }
    }
    int activos = personas.size() - dadosDeBaja;
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="clientes"/></jsp:include>

<div class="container my-4">

    <div class="cabecera-lista">
        <div>
            <h1 class="h3">Clientes</h1>
            <p><%= activos %> activos<% if (dadosDeBaja > 0) { %> · <%= dadosDeBaja %> <%= dadosDeBaja == 1 ? "dado" : "dados" %> de baja<% } %></p>
        </div>
        <a class="btn btn-primary btn-flecha" href="<%= ctx %>/clientes?accion=Nuevo">Nuevo cliente</a>
    </div>

    <jsp:include page="mensaje.jsp"/>

    <div data-lista="tablaClientes">
        <div class="barra-lista">
            <label for="buscarCliente" class="visually-hidden">Buscar cliente</label>
            <input type="search" id="buscarCliente" class="form-control buscador" placeholder="Buscar por nombre, mail o DNI">
            <div class="segmentado" role="group" aria-label="Mostrar">
                <button type="button" data-estado="activo" aria-pressed="true">Activos<span><%= activos %></span></button>
                <button type="button" data-estado="baja" aria-pressed="false">Dados de baja<span><%= dadosDeBaja %></span></button>
                <button type="button" data-estado="todos" aria-pressed="false">Todos</button>
            </div>
        </div>

        <div class="table-responsive">
            <table class="table align-middle" id="tablaClientes">
                <thead>
                    <tr>
                        <th>Cliente</th>
                        <th>DNI</th>
                        <th>Teléfono y dirección</th>
                        <th>Roles</th>
                        <th>Estado</th>
                        <th class="text-end">Acciones</th>
                    </tr>
                </thead>
                <tbody>
                <% for (Persona per : personas) {
                    boolean soyYo = yo != null && yo.getId() == per.getId();
                    String buscar = (v(per.getNombre()) + " " + v(per.getMail()) + " " + v(per.getDni())).toLowerCase();
                %>
                    <tr class="<%= per.isActivo() ? "" : "fila-baja" %>" data-buscar="<%= buscar %>" data-estado="<%= per.isActivo() ? "activo" : "baja" %>">
                        <td>
                            <div class="d-flex align-items-center gap-3">
                                <span class="avatar av-<%= per.getId() % 3 %>" aria-hidden="true"><%= iniciales(per.getNombre()) %></span>
                                <div>
                                    <div class="fw-semibold"><%= v(per.getNombre()) %><% if (soyYo) { %> <span class="text-muted small fw-normal">(vos)</span><% } %></div>
                                    <small class="text-muted"><%= v(per.getMail()) %></small>
                                </div>
                            </div>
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
                                <span class="rol <%= r.getId() == 1 ? "rol-admin" : "" %>"><%= v(r.getDescripcion()) %></span>
                            <% } %>
                        </td>
                        <td>
                            <span class="estado <%= per.isActivo() ? "estado-entregado" : "estado-cancelado" %>">
                                <%= per.isActivo() ? "Activo" : "Dado de baja" %></span>
                        </td>
                        <td class="text-end text-nowrap acciones">
                            <a class="btn btn-warning btn-sm" href="<%= ctx %>/clientes?accion=Editar&id=<%= per.getId() %>">Editar</a>
                            <a class="btn btn-warning btn-sm" href="<%= ctx %>/clientes?accion=Roles&id=<%= per.getId() %>">Roles</a>
                            <% if (!per.isActivo()) { %>
                                <form action="<%= ctx %>/clientes" method="post" class="d-inline">
                                    <input type="hidden" name="accion" value="Reactivar">
                                    <input type="hidden" name="id" value="<%= per.getId() %>">
                                    <button type="submit" class="btn btn-warning btn-sm">Reactivar</button>
                                </form>
                            <% } else if (!soyYo) { %>
                                <form action="<%= ctx %>/clientes" method="post" class="d-inline"
                                      data-confirmar="¿Dar de baja a <%= v(per.getNombre()) %>? No va a poder ingresar, pero sus pedidos se conservan."
                                      onsubmit="return confirm(this.dataset.confirmar);">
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
        <div class="paginador d-none"></div>
        <p id="tablaClientesVacio" class="text-muted d-none">No hay clientes que coincidan.</p>
    </div>
</div>

<script src="<%= ctx %>/js/listas.js"></script>
<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>
