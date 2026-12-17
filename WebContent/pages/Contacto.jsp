<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Consulta" %>
<%@ page import="util.Html" %>
<%
    Consulta c = (Consulta) request.getAttribute("consulta");
    if (c == null) { c = new Consulta(); }
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>

<div class="container my-4">
    <div class="row justify-content-center">
        <div class="col-lg-7">
            <h3 class="mb-1">Contacto</h3>
            <p class="text-muted mb-4">¿Buscás un libro que no está en el catálogo o tenés una duda con tu pedido? Escribinos.</p>

            <jsp:include page="mensaje.jsp"/>

            <div class="card shadow-sm">
                <div class="card-body p-4">
                    <% if (error != null) { %>
                        <div class="alert alert-danger"><%= error %></div>
                    <% } %>

                    <form action="<%= ctx %>/contacto" method="post">
                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Nombre *</label>
                                <input type="text" name="txtNombre" value="<%= Html.escapar(c.getNombre()) %>"
                                       class="form-control" maxlength="100" required>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Mail *</label>
                                <input type="email" name="txtMail" value="<%= Html.escapar(c.getMail()) %>"
                                       class="form-control" maxlength="100" required>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Asunto</label>
                            <input type="text" name="txtAsunto" value="<%= Html.escapar(c.getAsunto()) %>"
                                   class="form-control" maxlength="150">
                        </div>

                        <div class="mb-4">
                            <label class="form-label">Mensaje *</label>
                            <textarea name="txtMensaje" class="form-control" rows="5" maxlength="2000" required><%= Html.escapar(c.getMensaje()) %></textarea>
                        </div>

                        <div class="text-end">
                            <button type="submit" class="btn btn-info text-white px-4">Enviar consulta</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="footer.jsp"/>