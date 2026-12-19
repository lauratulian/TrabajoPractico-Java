<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Autor" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Html" %>
<%
    LinkedList<Autor> lista = (LinkedList<Autor>) request.getAttribute("autores");
    Autor enEdicion = (Autor) request.getAttribute("autor");
    boolean editando = enEdicion != null && enEdicion.getId() != 0;
    boolean altaConError = enEdicion != null && enEdicion.getId() == 0;
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
    int dadosDeBaja = 0;
    for (Autor item : lista) {
        if (!item.isActivo()) { dadosDeBaja++; }
    }
    int activos = lista.size() - dadosDeBaja;
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="autores"/></jsp:include>

<div class="container my-4">

    <div class="cabecera-lista">
        <div>
            <h1 class="h3">Autores</h1>
            <p><%= activos %> activos<% if (dadosDeBaja > 0) { %> · <%= dadosDeBaja %> <%= dadosDeBaja == 1 ? "dado" : "dados" %> de baja<% } %></p>
        </div>
        <button class="btn btn-primary btn-flecha" type="button" data-bs-toggle="collapse"
                data-bs-target="#panelAlta" aria-expanded="<%= altaConError %>">Nuevo autor</button>
    </div>

    <jsp:include page="mensaje.jsp"/>

    <div id="panelAlta" class="collapse <%= altaConError ? "show" : "" %>">
        <form action="<%= ctx %>/autores" method="post" class="panel-alta d-flex flex-wrap align-items-end gap-2">
            <input type="hidden" name="accion" value="Agregar">
            <div class="flex-grow-1" style="max-width: 420px">
                <label class="form-label small mb-1" for="nuevoNombre">Nombre del autor</label>
                <input type="text" id="nuevoNombre" name="txtDescripcion" class="form-control" maxlength="100" required
                       value="<%= altaConError ? Html.escapar(enEdicion.getDescripcion()) : "" %>">
            </div>
            <button type="submit" class="btn btn-primary">Agregar</button>
            <% if (altaConError && error != null) { %>
                <div class="w-100 text-danger small"><%= Html.escapar(error) %></div>
            <% } %>
        </form>
    </div>

    <div data-lista="tablaAutores">
        <div class="barra-lista">
            <label for="buscarItem" class="visually-hidden">Buscar autor</label>
            <input type="search" id="buscarItem" class="form-control buscador" placeholder="Buscar autor">
            <div class="segmentado" role="group" aria-label="Mostrar">
                <button type="button" data-estado="activo" aria-pressed="true">Activos<span><%= activos %></span></button>
                <button type="button" data-estado="baja" aria-pressed="false">Dados de baja<span><%= dadosDeBaja %></span></button>
                <button type="button" data-estado="todos" aria-pressed="false">Todos</button>
            </div>
        </div>

        <div class="table-responsive">
            <table class="table align-middle" id="tablaAutores">
                <thead>
                    <tr>
                        <th>Nombre</th>
                        <th>Libros activos</th>
                        <th>Estado</th>
                        <th class="text-end">Acciones</th>
                    </tr>
                </thead>
                <tbody>
                <% for (Autor item : lista) {
                    String estado = item.isActivo() ? "activo" : "baja";
                    String buscar = Html.escapar(item.getDescripcion().toLowerCase());
                    if (editando && item.getId() == enEdicion.getId()) { %>
                    <tr class="fila-edicion" data-buscar="<%= buscar %>" data-estado="<%= estado %>">
                        <td colspan="4">
                            <form action="<%= ctx %>/autores" method="post" class="d-flex flex-wrap align-items-center gap-2">
                                <input type="hidden" name="accion" value="Actualizar">
                                <input type="hidden" name="id" value="<%= item.getId() %>">
                                <label for="editNombre" class="visually-hidden">Nombre</label>
                                <input type="text" id="editNombre" name="txtDescripcion" class="form-control" maxlength="100" required autofocus
                                       value="<%= Html.escapar(enEdicion.getDescripcion()) %>">
                                <button type="submit" class="btn btn-primary btn-sm">Guardar</button>
                                <a href="<%= ctx %>/autores" class="btn btn-outline-secondary btn-sm">Cancelar</a>
                                <% if (error != null) { %><span class="text-danger small"><%= Html.escapar(error) %></span><% } %>
                            </form>
                        </td>
                    </tr>
                <% } else { %>
                    <tr class="<%= item.isActivo() ? "" : "fila-baja" %>" data-buscar="<%= buscar %>" data-estado="<%= estado %>">
                        <td class="fw-semibold"><%= Html.escapar(item.getDescripcion()) %></td>
                        <td>
                            <% if (item.getCantidadLibros() > 0) { %>
                                <a class="cant-libros" href="<%= ctx %>/controlador?menu=Catalogo&autor=<%= item.getId() %>" target="_blank">
                                    <%= item.getCantidadLibros() %> <%= item.getCantidadLibros() == 1 ? "libro" : "libros" %></a>
                            <% } else { %>
                                <span class="cant-libros cero">Sin libros</span>
                            <% } %>
                        </td>
                        <td>
                            <span class="estado <%= item.isActivo() ? "estado-entregado" : "estado-cancelado" %>">
                                <%= item.isActivo() ? "Activo" : "Dado de baja" %></span>
                        </td>
                        <td class="text-end text-nowrap acciones">
                            <a class="btn btn-warning btn-sm" href="<%= ctx %>/autores?accion=Editar&id=<%= item.getId() %>">Editar</a>
                            <% if (!item.isActivo()) { %>
                                <form action="<%= ctx %>/autores" method="post" class="d-inline">
                                    <input type="hidden" name="accion" value="Reactivar">
                                    <input type="hidden" name="id" value="<%= item.getId() %>">
                                    <button type="submit" class="btn btn-warning btn-sm">Reactivar</button>
                                </form>
                            <% } else if (item.getCantidadLibros() > 0) { %>
                                <span class="en-uso" title="Tiene libros activos. Para darlo de baja, primero dalos de baja o cambiales el autor.">En uso</span>
                            <% } else { %>
                                <form action="<%= ctx %>/autores" method="post" class="d-inline"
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
        <p id="tablaAutoresVacio" class="text-muted d-none">No hay autores que coincidan.</p>
    </div>
</div>

<script src="<%= ctx %>/js/listas.js"></script>
<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>
