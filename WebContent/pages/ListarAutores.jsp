<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Autor" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Html" %>
<%
    LinkedList<Autor> lista = (LinkedList<Autor>) request.getAttribute("autores");
    Autor enEdicion = (Autor) request.getAttribute("autor");
    boolean esAlta = (enEdicion == null || enEdicion.getId() == 0);
    String descripcion = (enEdicion != null && enEdicion.getDescripcion() != null) ? enEdicion.getDescripcion() : "";
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
    int dadosDeBaja = 0;
    for (Autor item : lista) {
        if (!item.isActivo()) { dadosDeBaja++; }
    }
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="autores"/></jsp:include>

<div class="container my-4">
    <h3 class="mb-1">Autores</h3>
    <p class="text-muted mb-4">
        <%= lista.size() - dadosDeBaja %> activos<% if (dadosDeBaja > 0) { %> · <%= dadosDeBaja %> dados de baja<% } %>
    </p>

    <jsp:include page="mensaje.jsp"/>

    <div class="row g-4">
        <div class="col-md-4">
            <div class="card shadow-sm">
                <div class="card-body">
                    <h5 class="card-title mb-3"><%= esAlta ? "Nuevo autor" : "Editar autor" %></h5>

                    <% if (error != null) { %>
                        <div class="alert alert-danger py-2"><%= Html.escapar(error) %></div>
                    <% } %>

                    <form action="<%= ctx %>/autores" method="post">
                        <input type="hidden" name="accion" value="<%= esAlta ? "Agregar" : "Actualizar" %>">
                        <% if (!esAlta) { %>
                            <input type="hidden" name="id" value="<%= enEdicion.getId() %>">
                        <% } %>

                        <div class="mb-3">
                            <label class="form-label">Nombre *</label>
                            <input type="text" name="txtDescripcion" value="<%= Html.escapar(descripcion) %>"
                                   class="form-control" maxlength="100" required autofocus>
                        </div>

                        <div class="d-flex justify-content-between">
                            <% if (!esAlta) { %>
                                <a href="<%= ctx %>/autores" class="btn btn-outline-secondary">Cancelar</a>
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
                        <th>Libros activos</th>
                        <th>Estado</th>
                        <th class="text-end">Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Autor item : lista) {
                        String clase = !item.isActivo() ? "fila-baja"
                                : (!esAlta && item.getId() == enEdicion.getId()) ? "table-warning" : "";
                    %>
                    <tr class="<%= clase %>">
                        <td><%= Html.escapar(item.getDescripcion()) %></td>
                        <td><%= item.getCantidadLibros() %></td>
                        <td>
                            <% if (item.isActivo()) { %>
                                <span class="estado estado-entregado">Activo</span>
                            <% } else { %>
                                <span class="estado estado-cancelado">Dado de baja</span>
                            <% } %>
                        </td>
                        <td class="text-end text-nowrap acciones">
                            <a class="btn btn-warning btn-sm"
                               href="<%= ctx %>/autores?accion=Editar&id=<%= item.getId() %>">Editar</a>
                            <% if (!item.isActivo()) { %>
                                <form action="<%= ctx %>/autores" method="post" class="d-inline">
                                    <input type="hidden" name="accion" value="Reactivar">
                                    <input type="hidden" name="id" value="<%= item.getId() %>">
                                    <button type="submit" class="btn btn-warning btn-sm">Reactivar</button>
                                </form>
                            <% } else if (item.getCantidadLibros() > 0) { %>
                                <%-- Regla: no se puede dar de baja si tiene libros activos --%>
                                <span class="d-inline-block" tabindex="0"
                                      title="Tiene libros activos. Primero dalos de baja o cambiales el autor.">
                                    <button type="button" class="btn btn-danger btn-sm" disabled>Dar de baja</button>
                                </span>
                            <% } else { %>
                                <form action="<%= ctx %>/autores" method="post" class="d-inline"
                                      onsubmit="return confirm('¿Dar de baja el autor?');">
                                    <input type="hidden" name="accion" value="Baja">
                                    <input type="hidden" name="id" value="<%= item.getId() %>">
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
</div>

<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>
