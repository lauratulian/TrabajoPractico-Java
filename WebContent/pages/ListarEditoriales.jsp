<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Editorial" %>
<%@ page import="java.util.LinkedList" %>
<%
    LinkedList<Editorial> lista = (LinkedList<Editorial>) request.getAttribute("editoriales");
    Editorial enEdicion = (Editorial) request.getAttribute("editorial");
    boolean esAlta = (enEdicion == null || enEdicion.getId() == 0);
    String descripcion = (enEdicion != null && enEdicion.getDescripcion() != null) ? enEdicion.getDescripcion() : "";
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="editoriales"/></jsp:include>

<div class="container my-4">
    <h3 class="mb-3">Editoriales</h3>

    <jsp:include page="mensaje.jsp"/>

    <div class="row g-4">
        <div class="col-md-4">
            <div class="card shadow-sm">
                <div class="card-body">
                    <h5 class="card-title mb-3"><%= esAlta ? "Nueva editorial" : "Editar editorial" %></h5>

                    <% if (error != null) { %>
                        <div class="alert alert-danger py-2"><%= error %></div>
                    <% } %>

                    <form action="<%= ctx %>/editoriales" method="post">
                        <input type="hidden" name="accion" value="<%= esAlta ? "Agregar" : "Actualizar" %>">
                        <% if (!esAlta) { %>
                            <input type="hidden" name="id" value="<%= enEdicion.getId() %>">
                        <% } %>

                        <div class="mb-3">
                            <label class="form-label">Nombre *</label>
                            <input type="text" name="txtDescripcion" value="<%= descripcion %>"
                                   class="form-control" maxlength="100" required autofocus>
                        </div>

                        <div class="d-flex justify-content-between">
                            <% if (!esAlta) { %>
                                <a href="<%= ctx %>/editoriales" class="btn btn-outline-secondary">Cancelar</a>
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
                        <th>Nombre</th>
                        <th class="text-end">Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Editorial item : lista) { %>
                    <tr class="<%= (!esAlta && item.getId() == enEdicion.getId()) ? "table-warning" : "" %>">
                        <td><%= item.getId() %></td>
                        <td><%= item.getDescripcion() %></td>
                        <td class="text-end text-nowrap">
                            <a class="btn btn-warning btn-sm"
                               href="<%= ctx %>/editoriales?accion=Editar&id=<%= item.getId() %>">Editar</a>
                            <form action="<%= ctx %>/editoriales" method="post" class="d-inline"
                                  onsubmit="return confirm('¿Eliminar la editorial?');">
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