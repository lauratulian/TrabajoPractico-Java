<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Rol" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Html" %>
<%
    LinkedList<Rol> lista = (LinkedList<Rol>) request.getAttribute("roles");
    Rol enEdicion = (Rol) request.getAttribute("rol");
    boolean editando = enEdicion != null && enEdicion.getId() != 0;
    boolean altaConError = enEdicion != null && enEdicion.getId() == 0;
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="roles"/></jsp:include>

<div class="container my-4">

    <div class="cabecera-lista">
        <div>
            <h1 class="h3">Roles</h1>
            <p><%= lista.size() %> roles · los roles del sistema no se pueden eliminar</p>
        </div>
        <button class="btn btn-primary btn-flecha" type="button" data-bs-toggle="collapse"
                data-bs-target="#panelAlta" aria-expanded="<%= altaConError %>">Nuevo rol</button>
    </div>

    <jsp:include page="mensaje.jsp"/>

    <div id="panelAlta" class="collapse <%= altaConError ? "show" : "" %>">
        <form action="<%= ctx %>/roles" method="post" class="panel-alta d-flex flex-wrap align-items-end gap-2">
            <input type="hidden" name="accion" value="Agregar">
            <div class="flex-grow-1" style="max-width: 420px">
                <label class="form-label small mb-1" for="nuevoRol">Nombre del rol</label>
                <input type="text" id="nuevoRol" name="txtDescripcion" class="form-control" maxlength="50" required
                       value="<%= altaConError ? Html.escapar(enEdicion.getDescripcion()) : "" %>">
            </div>
            <button type="submit" class="btn btn-primary">Agregar</button>
            <% if (altaConError && error != null) { %>
                <div class="w-100 text-danger small"><%= Html.escapar(error) %></div>
            <% } %>
        </form>
    </div>

    <div class="table-responsive">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th>Rol</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
            <% for (Rol item : lista) {
                boolean delSistema = item.getId() == 1 || item.getId() == 2;
                if (editando && item.getId() == enEdicion.getId()) { %>
                <tr class="fila-edicion">
                    <td colspan="2">
                        <form action="<%= ctx %>/roles" method="post" class="d-flex flex-wrap align-items-center gap-2">
                            <input type="hidden" name="accion" value="Actualizar">
                            <input type="hidden" name="id" value="<%= item.getId() %>">
                            <label for="editRol" class="visually-hidden">Nombre del rol</label>
                            <input type="text" id="editRol" name="txtDescripcion" class="form-control" maxlength="50" required autofocus
                                   value="<%= Html.escapar(enEdicion.getDescripcion()) %>">
                            <button type="submit" class="btn btn-primary btn-sm">Guardar</button>
                            <a href="<%= ctx %>/roles" class="btn btn-outline-secondary btn-sm">Cancelar</a>
                            <% if (error != null) { %><span class="text-danger small"><%= Html.escapar(error) %></span><% } %>
                        </form>
                    </td>
                </tr>
            <% } else { %>
                <tr>
                    <td>
                        <span class="rol <%= item.getId() == 1 ? "rol-admin" : "" %>"><%= Html.escapar(item.getDescripcion()) %></span>
                        <% if (delSistema) { %><small class="text-muted ms-2">Del sistema</small><% } %>
                    </td>
                    <td class="text-end text-nowrap acciones">
                        <a class="btn btn-warning btn-sm" href="<%= ctx %>/roles?accion=Editar&id=<%= item.getId() %>">Editar</a>
                        <% if (!delSistema) { %>
                        <form action="<%= ctx %>/roles" method="post" class="d-inline"
                              data-confirmar="¿Eliminar el rol «<%= Html.escapar(item.getDescripcion()) %>»?"
                              onsubmit="return confirm(this.dataset.confirmar);">
                            <input type="hidden" name="accion" value="Eliminar">
                            <input type="hidden" name="id" value="<%= item.getId() %>">
                            <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                        </form>
                        <% } %>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>
