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
    <div class="cabecera-lista">
        <div>
            <h1 class="h3">Locales</h1>
            <p><%= lista.size() %> <%= lista.size() == 1 ? "local" : "locales" %> · se muestran en la página pública de Locales</p>
        </div>
        <a href="<%= ctx %>/controlador?menu=Local" class="btn btn-outline-primary" target="_blank">Ver página pública</a>
    </div>

    <jsp:include page="mensaje.jsp"/>

    <%-- El formulario se abre al editar, si hubo un error, o con "Agregar local" --%>
    <div id="formLocal" class="collapse <%= (!esAlta || error != null) ? "show" : "" %>">
        <form action="<%= ctx %>/librerias" method="post" class="panel-alta mb-4">
            <h2 class="h5 mb-3"><%= esAlta ? "Nuevo local" : "Editar " + Html.escapar(enEdicion.getNombre()) %></h2>
            <% if (error != null) { %><div class="alert alert-danger py-2"><%= Html.escapar(error) %></div><% } %>
            <input type="hidden" name="accion" value="<%= esAlta ? "Agregar" : "Actualizar" %>">
            <% if (!esAlta) { %><input type="hidden" name="id" value="<%= enEdicion.getId() %>"><% } %>
            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label" for="txtNombre">Nombre *</label>
                    <input type="text" id="txtNombre" name="txtNombre" value="<%= Html.escapar(enEdicion.getNombre()) %>" class="form-control" maxlength="100" required>
                </div>
                <div class="col-md-6">
                    <label class="form-label" for="txtDireccion">Dirección *</label>
                    <input type="text" id="txtDireccion" name="txtDireccion" value="<%= Html.escapar(enEdicion.getDireccion()) %>" class="form-control" maxlength="150"
                           placeholder="Calle 123, Ciudad, Provincia" required>
                    <div class="form-text">Se usa para el mapa de la página de locales.</div>
                </div>
                <div class="col-md-6">
                    <label class="form-label" for="txtContacto">Teléfono</label>
                    <input type="text" id="txtContacto" name="txtContacto" value="<%= Html.escapar(enEdicion.getContacto()) %>" class="form-control" maxlength="100">
                </div>
                <div class="col-md-6">
                    <label class="form-label" for="txtMail">Mail</label>
                    <input type="email" id="txtMail" name="txtMail" value="<%= Html.escapar(enEdicion.getMail()) %>" class="form-control" maxlength="100">
                </div>
            </div>
            <div class="d-flex justify-content-end gap-2 mt-3">
                <a href="<%= ctx %>/librerias" class="btn btn-outline-secondary">Cancelar</a>
                <button type="submit" class="btn btn-primary"><%= esAlta ? "Agregar" : "Guardar cambios" %></button>
            </div>
        </form>
    </div>

    <div class="row g-3">
        <% for (Libreria item : lista) { %>
        <div class="col-md-6 col-xl-4">
            <article class="tarjeta-local">
                <h2><%= Html.escapar(item.getNombre()) %></h2>
                <dl>
                    <dt>Dirección</dt><dd><%= Html.escapar(item.getDireccion()) %></dd>
                    <dt>Teléfono</dt><dd><%= (item.getContacto() != null && !item.getContacto().isEmpty()) ? Html.escapar(item.getContacto()) : "—" %></dd>
                    <dt>Mail</dt><dd><%= (item.getMail() != null && !item.getMail().isEmpty()) ? Html.escapar(item.getMail()) : "—" %></dd>
                </dl>
                <div class="acciones-local">
                    <a class="btn btn-outline-primary btn-sm" href="<%= ctx %>/librerias?accion=Editar&id=<%= item.getId() %>">Editar</a>
                    <form action="<%= ctx %>/librerias" method="post" class="d-inline"
                          data-confirmar="¿Eliminar el local «<%= Html.escapar(item.getNombre()) %>»?"
                          onsubmit="return confirm(this.dataset.confirmar);">
                        <input type="hidden" name="accion" value="Eliminar">
                        <input type="hidden" name="id" value="<%= item.getId() %>">
                        <button type="submit" class="btn btn-outline-danger btn-sm">Eliminar</button>
                    </form>
                </div>
            </article>
        </div>
        <% } %>
        <% if (esAlta) { %>
        <div class="col-md-6 col-xl-4">
            <button type="button" class="tarjeta-local nueva w-100" data-bs-toggle="collapse" data-bs-target="#formLocal"
                    aria-controls="formLocal" onclick="window.scrollTo({ top: 0, behavior: 'smooth' })">+ Agregar local</button>
        </div>
        <% } %>
    </div>
</div>

<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>
