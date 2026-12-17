<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Libreria" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Html" %>
<%
    LinkedList<Libreria> lista = (LinkedList<Libreria>) request.getAttribute("librerias");
    Libreria enEdicion = (Libreria) request.getAttribute("libreria");
    if (enEdicion == null) { enEdicion = new Libreria(); }
    boolean esAlta = enEdicion.getId() == 0;
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="librerias"/></jsp:include>

<div class="container my-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3 class="mb-0">Locales</h3>
        <a href="<%= ctx %>/controlador?menu=Local" class="btn btn-outline-secondary btn-sm">Ver página pública</a>
    </div>

    <jsp:include page="mensaje.jsp"/>

    <div class="row g-4">
        <div class="col-md-4">
            <div class="card shadow-sm">
                <div class="card-body">
                    <h5 class="card-title mb-3"><%= esAlta ? "Nuevo local" : "Editar local" %></h5>

                    <% if (error != null) { %>
                        <div class="alert alert-danger py-2"><%= error %></div>
                    <% } %>

                    <form action="<%= ctx %>/librerias" method="post">
                        <input type="hidden" name="accion" value="<%= esAlta ? "Agregar" : "Actualizar" %>">
                        <% if (!esAlta) { %>
                            <input type="hidden" name="id" value="<%= enEdicion.getId() %>">
                        <% } %>

                        <div class="mb-3">
                            <label class="form-label">Nombre *</label>
                            <input type="text" name="txtNombre" value="<%= Html.escapar(enEdicion.getNombre()) %>"
                                   class="form-control" maxlength="100" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Dirección *</label>
                            <input type="text" name="txtDireccion" value="<%= Html.escapar(enEdicion.getDireccion()) %>"
                                   class="form-control" maxlength="150" placeholder="Calle 123, Ciudad, Provincia" required>
                            <div class="form-text">Se usa para el mapa de la página de locales.</div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Teléfono</label>
                            <input type="text" name="txtContacto" value="<%= Html.escapar(enEdicion.getContacto()) %>"
                                   class="form-control" maxlength="100">
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Mail</label>
                            <input type="email" name="txtMail" value="<%= Html.escapar(enEdicion.getMail()) %>"
                                   class="form-control" maxlength="100">
                        </div>

                        <div class="d-flex justify-content-between">
                            <% if (!esAlta) { %>
                                <a href="<%= ctx %>/librerias" class="btn btn-outline-secondary">Cancelar</a>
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
                        <th>Nombre</th>
                        <th>Dirección</th>
                        <th>Contacto</th>
                        <th class="text-end">Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Libreria item : lista) { %>
                    <tr class="<%= (!esAlta && item.getId() == enEdicion.getId()) ? "table-warning" : "" %>">
                        <td><%= Html.escapar(item.getNombre()) %></td>
                        <td><%= Html.escapar(item.getDireccion()) %></td>
                        <td class="small">
                            <%= Html.escapar(item.getContacto()) %>
                            <% if (item.getMail() != null && !item.getMail().isEmpty()) { %>
                                <div><%= Html.escapar(item.getMail()) %></div>
                            <% } %>
                        </td>
                        <td class="text-end text-nowrap">
                            <a class="btn btn-warning btn-sm"
                               href="<%= ctx %>/librerias?accion=Editar&id=<%= item.getId() %>">Editar</a>
                            <form action="<%= ctx %>/librerias" method="post" class="d-inline"
                                  onsubmit="return confirm('¿Eliminar el local?');">
                                <input type="hidden" name="accion" value="Eliminar">
                                <input type="hidden" name="id" value="<%= item.getId() %>">
                                <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                            </form>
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