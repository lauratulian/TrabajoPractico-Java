<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Editorial" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Html" %>
<%
    LinkedList<Editorial> lista = (LinkedList<Editorial>) request.getAttribute("editoriales");
    Editorial enEdicion = (Editorial) request.getAttribute("editorial");
    boolean editando = enEdicion != null && enEdicion.getId() != 0;
    boolean altaConError = enEdicion != null && enEdicion.getId() == 0;
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
    int dadosDeBaja = 0;
    for (Editorial item : lista) {
        if (!item.isActivo()) { dadosDeBaja++; }
    }
    int activos = lista.size() - dadosDeBaja;
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="editoriales"/></jsp:include>

<div class="container my-4">

    <div class="cabecera-lista">
        <div>
            <h1 class="h3">Editoriales</h1>
            <p><%= activos %> activas<% if (dadosDeBaja > 0) { %> · <%= dadosDeBaja %> <%= dadosDeBaja == 1 ? "dada" : "dadas" %> de baja<% } %></p>
        </div>
        <button class="btn btn-primary btn-flecha" type="button" data-bs-toggle="collapse"
                data-bs-target="#panelAlta" aria-expanded="<%= altaConError %>">Nueva editorial</button>
    </div>

    <jsp:include page="mensaje.jsp"/>

    <div id="panelAlta" class="collapse <%= altaConError ? "show" : "" %>">
        <form action="<%= ctx %>/editoriales" method="post" class="panel-alta d-flex flex-wrap align-items-end gap-2">
            <input type="hidden" name="accion" value="Agregar">
            <div class="flex-grow-1" style="max-width: 420px">
                <label class="form-label small mb-1" for="nuevoNombre">Nombre de la editorial</label>
                <input type="text" id="nuevoNombre" name="txtDescripcion" class="form-control" maxlength="100" required
                       value="<%= altaConError ? Html.escapar(enEdicion.getDescripcion()) : "" %>">
            </div>
            <button type="submit" class="btn btn-primary">Agregar</button>
            <% if (altaConError && error != null) { %>
                <div class="w-100 text-danger small"><%= Html.escapar(error) %></div>
            <% } %>
        </form>
    </div>

    <div data-lista="tablaEditoriales">
        <div class="barra-lista">
            <label for="buscarItem" class="visually-hidden">Buscar editorial</label>
            <input type="search" id="buscarItem" class="form-control buscador" placeholder="Buscar editorial">
            <div class="segmentado" role="group" aria-label="Mostrar">
                <button type="button" data-estado="activo" aria-pressed="true">Activas<span><%= activos %></span></button>
                <button type="button" data-estado="baja" aria-pressed="false">Dadas de baja<span><%= dadosDeBaja %></span></button>
                <button type="button" data-estado="todos" aria-pressed="false">Todas</button>
            </div>
        </div>

        <div class="table-responsive">
            <table class="table align-middle" id="tablaEditoriales">
                <thead>
                    <tr>
                        <th>Nombre</th>
                        <th>Libros activos</th>
                        <th>Estado</th>
                        <th class="text-end">Acciones</th>
                    </tr>
                </thead>
                <tbody>
                <% for (Editorial item : lista) {
                    String estado = item.isActivo() ? "activo" : "baja";
                    String buscar = Html.escapar(item.getDescripcion().toLowerCase());
                    if (editando && item.getId() == enEdicion.getId()) { %>
                    <tr class="fila-edicion" data-buscar="<%= buscar %>" data-estado="<%= estado %>">
                        <td colspan="4">
                            <form action="<%= ctx %>/editoriales" method="post" class="d-flex flex-wrap align-items-center gap-2">
                                <input type="hidden" name="accion" value="Actualizar">
                                <input type="hidden" name="id" value="<%= item.getId() %>">
                                <label for="editNombre" class="visually-hidden">Nombre</label>
                                <input type="text" id="editNombre" name="txtDescripcion" class="form-control" maxlength="100" required autofocus
                                       value="<%= Html.escapar(enEdicion.getDescripcion()) %>">
                                <button type="submit" class="btn btn-primary btn-sm">Guardar</button>
                                <a href="<%= ctx %>/editoriales" class="btn btn-outline-secondary btn-sm">Cancelar</a>
                                <% if (error != null) { %><span class="text-danger small"><%= Html.escapar(error) %></span><% } %>
                            </form>
                        </td>
                    </tr>
                <% } else { %>
                    <tr class="<%= item.isActivo() ? "" : "fila-baja" %>" data-buscar="<%= buscar %>" data-estado="<%= estado %>">
                        <td class="fw-semibold"><%= Html.escapar(item.getDescripcion()) %></td>
                        <td>
                            <% if (item.getCantidadLibros() > 0) { %>
                                <a class="cant-libros" href="<%= ctx %>/controlador?menu=Catalogo&editorial=<%= item.getId() %>" target="_blank">
                                    <%= item.getCantidadLibros() %> <%= item.getCantidadLibros() == 1 ? "libro" : "libros" %></a>
                            <% } else { %>
                                <span class="cant-libros cero">Sin libros</span>
                            <% } %>
                        </td>
                        <td>
                            <span class="estado <%= item.isActivo() ? "estado-entregado" : "estado-cancelado" %>">
                                <%= item.isActivo() ? "Activa" : "Dada de baja" %></span>
                        </td>
                        <td class="text-end text-nowrap acciones">
                            <a class="btn btn-warning btn-sm" href="<%= ctx %>/editoriales?accion=Editar&id=<%= item.getId() %>">Editar</a>
                            <% if (!item.isActivo()) { %>
                                <form action="<%= ctx %>/editoriales" method="post" class="d-inline">
                                    <input type="hidden" name="accion" value="Reactivar">
                                    <input type="hidden" name="id" value="<%= item.getId() %>">
                                    <button type="submit" class="btn btn-warning btn-sm">Reactivar</button>
                                </form>
                            <% } else if (item.getCantidadLibros() > 0) { %>
                                <span class="en-uso" title="Tiene libros activos. Para darla de baja, primero dalos de baja o cambiales la editorial.">En uso</span>
                            <% } else { %>
                                <form action="<%= ctx %>/editoriales" method="post" class="d-inline"
                                      data-confirmar="¿Dar de baja «<%= Html.escapar(item.getDescripcion()) %>»?"
                                      onsubmit="return confirm(this.dataset.confirmar);">
                                    <input type="hidden" name="accion" value="Baja">
                                    <input type="hidden" name="id" value="<%= item.getId() %>">
                                    <button type="submit" class="btn btn-danger btn-sm">Dar de baja</button>
                                </form>
                            <% } %>
                        </td>
                    </tr>
                <% } } %>
                </tbody>
            </table>
        </div>
        <div class="paginador d-none"></div>
        <p id="tablaEditorialesVacio" class="text-muted d-none">No hay editoriales que coincidan.</p>
    </div>
</div>

<script src="<%= ctx %>/js/listas.js"></script>
<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>
