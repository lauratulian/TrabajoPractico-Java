<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Persona" %>
<%!
    private String v(String valor) { return (valor == null) ? "" : valor; }
%>
<%
    Persona p = (Persona) request.getAttribute("persona");
    if (p == null) { p = new Persona(); }
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="clientes"/></jsp:include>

<div class="container my-4">
    <div class="row justify-content-center">
        <div class="col-lg-7">
            <div class="card shadow-sm">
                <div class="card-body p-4">
                    <h4 class="mb-4">Nuevo cliente</h4>

                    <% if (error != null) { %>
                        <div class="alert alert-danger"><%= error %></div>
                    <% } %>

                    <form action="<%= ctx %>/clientes" method="post">
                        <input type="hidden" name="accion" value="Agregar">

                        <div class="row">
                            <div class="col-md-4 mb-3">
                                <label class="form-label">DNI *</label>
                                <input type="text" name="txtDni" value="<%= v(p.getDni()) %>" class="form-control" required>
                            </div>
                            <div class="col-md-8 mb-3">
                                <label class="form-label">Nombre *</label>
                                <input type="text" name="txtNombre" value="<%= v(p.getNombre()) %>" class="form-control" required>
                            </div>
                        </div>

                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Mail *</label>
                                <input type="email" name="txtMail" value="<%= v(p.getMail()) %>" class="form-control" required>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label" for="txtPassword">Contraseña *</label>
                                <input type="password" id="txtPassword" name="txtPassword" class="form-control"
                                       minlength="8" maxlength="64" autocomplete="new-password" required
                                       data-politica="requisitosContrasenia">
                                <ul id="requisitosContrasenia" class="requisitos">
                                    <li data-regla="largo">Entre 8 y 64 caracteres</li>
                                    <li data-regla="letra">Al menos una letra</li>
                                    <li data-regla="numero">Al menos un número</li>
                                </ul>
                            </div>
                        </div>

                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Dirección</label>
                                <input type="text" name="txtDireccion" value="<%= v(p.getDireccion()) %>" class="form-control">
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Teléfono</label>
                                <input type="text" name="txtTelefono" value="<%= v(p.getTelefono()) %>" class="form-control">
                            </div>
                        </div>

                        <div class="mb-4">
                            <label class="form-label">Adicional</label>
                            <input type="text" name="txtAdicional" value="<%= v(p.getAdicional()) %>" class="form-control">
                        </div>

                        <div class="d-flex justify-content-between">
                            <a href="<%= ctx %>/clientes" class="btn btn-outline-secondary">Cancelar</a>
                            <button type="submit" class="btn btn-success">Guardar</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>
<script src="<%= ctx %>/js/contrasenia.js"></script>
<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>