<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Persona" %>
<%@ page import="entities.Rol" %>
<%@ page import="java.util.LinkedList" %>
<%
    Persona p = (Persona) request.getAttribute("persona");
    LinkedList<Rol> roles = (LinkedList<Rol>) request.getAttribute("roles");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="clientes"/></jsp:include>

<div class="container my-4">
    <div class="row justify-content-center">
        <div class="col-lg-5">
            <div class="card shadow-sm">
                <div class="card-body p-4">
                    <h4 class="mb-1">Roles de <%= p.getNombre() %></h4>
                    <p class="text-muted mb-4"><%= p.getMail() %></p>

                    <form action="<%= ctx %>/clientes" method="post">
                        <input type="hidden" name="accion" value="GuardarRoles">
                        <input type="hidden" name="id" value="<%= p.getId() %>">

                        <% for (Rol r : roles) { %>
                            <div class="form-check mb-2">
                                <input class="form-check-input" type="checkbox" name="roles"
                                       value="<%= r.getId() %>" id="rol<%= r.getId() %>"
                                       <%= p.hasRol(r) ? "checked" : "" %>>
                                <label class="form-check-label" for="rol<%= r.getId() %>">
                                    <%= r.getDescripcion() %>
                                </label>
                            </div>
                        <% } %>

                        <div class="alert alert-light border small mt-3">
                            <strong>Usuario avanzado</strong> puede administrar todo el sitio.
                            <strong>Cliente</strong> puede comprar y ver sus pedidos.
                        </div>

                        <div class="d-flex justify-content-between">
                            <a href="<%= ctx %>/clientes" class="btn btn-outline-secondary">Cancelar</a>
                            <button type="submit" class="btn btn-success">Guardar roles</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>