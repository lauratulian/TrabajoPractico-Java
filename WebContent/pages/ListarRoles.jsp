<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Rol" %>
<%@ page import="java.util.LinkedList" %>
<%
    LinkedList<Rol> lista = (LinkedList<Rol>) request.getAttribute("roles");
    Rol enEdicion = (Rol) request.getAttribute("rol");
    boolean esAlta = (enEdicion == null || enEdicion.getId() == 0);
    String descripcion = (enEdicion != null && enEdicion.getDescripcion() != null) ? enEdicion.getDescripcion() : "";
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="roles"/></jsp:include>

<div class="container my-4">
    <h3 class="mb-3">Roles</h3>

    <jsp:include page="mensaje.jsp"/>

    <div class="row g-4">
        <div class="col-md-4">
            <div class="card shadow-sm">
                <div class="card-body">
                    <h5 class="card-title mb-3"><%= esAlta ? "Nuevo rol" : "Editar rol" %></h5>

                    <% if (error != null) { %>
                        <div class="alert alert-danger py-2"><%= error %></div>
                    <% } %>

                    <form action="<%= ctx %>/roles" method="post">
                        <input type="hidden" name="accion" value="<%= esAlta ? "Agregar" : "Actualizar" %>">
                        <% if (!esAlta) { %>
                            <input type="hidden" name="id" value="<%= enEdicion.getId() %>">
                        <% } %>

                        <div class="mb-3">
                            <label class="form-label">Descripción *</label>
                            <input type="text" name="txtDescripcion" value="<%= descripcion %>"
                                   class="form-control" maxlength="50" required autofocus>
                        </div>

                        <div class="d-flex justify-content-between">
                            <% if (!esAlta) { %>
                                <a href="<%= ctx %>/roles" class="btn btn-outline-secondary">Cancelar</a>
                            <% } else { %>
                                <span></span>
                            <% } %>
                            <button type="submit" class="btn btn-success">
                                <%= esAlta ? "Agregar" : "Guardar cambios" %>
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="col-md-8">
            <table class="table table-hover align-middle">
                <thead class="table-light">
                    <tr>
                        <th>ID</th>
                        <th>Descripción</th>
                        <th class="text-end">Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Rol item : lista) { %>
                    <tr class="<%= (!esAlta && item.getId() == enEdicion.getId()) ? "table-warning" : "" %>">
                        <td><%= item.getId() %></td>
                        <td>
                            <%= item.getDescripcion() %>
                            <% if (item.getId() == 1 || item.getId() == 2) { %>
                                <span class="badge bg-secondary ms-1">Sistema</span>
                            <% } %>
                        </td>
                        <td class="text-end text-nowrap">
                            <a class="btn btn-warning btn-sm"
                               href="<%= ctx %>/roles?accion=Editar&id=<%= item.getId() %>">Editar</a>
                            <% if (item.getId() != 1 && item.getId() != 2) { %>
                            <form action="<%= ctx %>/roles" method="post" class="d-inline"
                                  onsubmit="return confirm('¿Eliminar el rol?');">
                                <input type="hidden" name="accion" value="Eliminar">
                                <input type="hidden" name="id" value="<%= item.getId() %>">
                                <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                            </form>
                            <% } %>
                        </td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>