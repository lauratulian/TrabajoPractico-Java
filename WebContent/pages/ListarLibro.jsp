<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Libro" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Formato" %>
<%@ page import="util.Html" %>
<%
    LinkedList<Libro> libros = (LinkedList<Libro>) request.getAttribute("libros");
    String ctx = request.getContextPath();
    final int STOCK_BAJO = 3;
    int conStockBajo = 0;
    int dadosDeBaja = 0;
    for (Libro l : libros) {
        if (!l.isActivo()) { dadosDeBaja++; }
        else if (l.getStock() <= STOCK_BAJO) { conStockBajo++; }
    }
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="libros"/></jsp:include>

<div class="container my-4">

    <div class="d-flex justify-content-between align-items-center mb-1">
        <h1 class="h3 mb-0">Libros</h1>
        <div class="d-flex flex-wrap gap-2">
            <form action="<%= ctx %>/libros" method="post" class="m-0"
                  onsubmit="this.querySelector('button').disabled = true; this.querySelector('button').textContent = 'Buscando tapas…';">
                <input type="hidden" name="accion" value="BuscarTapas">
                <button type="submit" class="btn btn-outline-primary"
                        title="Busca en Open Library la tapa de los libros que no tienen imagen">Buscar tapas</button>
            </form>
            <a class="btn btn-primary btn-flecha" href="<%= ctx %>/libros?accion=Nuevo">Nuevo libro</a>
        </div>
    </div>
    <p class="text-muted mb-4">
        <%= libros.size() %> <%= libros.size() == 1 ? "libro" : "libros" %>
        <% if (conStockBajo > 0) { %> · <%= conStockBajo %> con poco o nada de stock<% } %>
        <% if (dadosDeBaja > 0) { %> · <%= dadosDeBaja %> dados de baja<% } %>
    </p>

    <jsp:include page="mensaje.jsp"/>

    <% if (libros.isEmpty()) { %>
        <div class="alert alert-light border">Todavía no cargaste libros. Empezá con "Nuevo libro".</div>
    <% } else { %>

    <label for="buscarLibro" class="visually-hidden">Buscar libro</label>
    <input type="search" id="buscarLibro" class="form-control buscador mb-3"
           placeholder="Buscar por título, autor, editorial o ISBN">

    <div class="table-responsive">
        <table class="table align-middle" id="tablaLibros">
            <thead>
                <tr>
                    <th>Libro</th>
                    <th>Categoría</th>
                    <th class="text-end">Precio</th>
                    <th>Stock</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
                <% for (Libro lib : libros) {
                    String texto = (lib.getTitulo() + " " + lib.getAutor().getDescripcion() + " "
                            + lib.getEditorial().getDescripcion() + " " + (lib.getIsbn() != null ? lib.getIsbn() : "")).toLowerCase();
                %>
                <tr data-buscar="<%= Html.escapar(texto) %>" class="<%= lib.isActivo() ? "" : "fila-baja" %>">
                    <td>
                        <div class="d-flex align-items-center gap-3">
                            <div class="mini-tapa tapa-<%= lib.getId() % 3 %>">
                                <% if (lib.getImagen() != null) { %>
                                    <img src="<%= Formato.urlImagen(ctx, lib.getImagen()) %>" alt="" loading="lazy">
                                <% } %>
                            </div>
                            <div>
                                <div class="fw-semibold"><%= Html.escapar(lib.getTitulo()) %></div>
                                <small class="text-muted"><%= Html.escapar(lib.getAutor().getDescripcion()) %> · <%= Html.escapar(lib.getEditorial().getDescripcion()) %></small>
                            </div>
                        </div>
                    </td>
                    <td><%= Html.escapar(lib.getCategoria().getDescripcion()) %></td>
                    <td class="text-end text-nowrap"><%= Formato.moneda(lib.getPrecio()) %></td>
                    <td>
                        <% if (!lib.isActivo()) { %>
                            <span class="estado estado-cancelado">Dado de baja</span>
                        <% } else if (lib.getStock() == 0) { %>
                            <span class="stock stock-cero">Sin stock</span>
                        <% } else if (lib.getStock() <= STOCK_BAJO) { %>
                            <span class="stock stock-bajo"><%= lib.getStock() %> · stock bajo</span>
                        <% } else { %>
                            <span class="stock stock-ok"><%= lib.getStock() %> unidades</span>
                        <% } %>
                    </td>
                    <td class="text-end text-nowrap acciones">
                        <a class="btn btn-warning btn-sm"
                           href="<%= ctx %>/libros?accion=Editar&id=<%= lib.getId() %>">Editar</a>
                        <% if (lib.isActivo()) { %>
                            <form action="<%= ctx %>/libros" method="post" class="d-inline"
                                  onsubmit="return confirm('¿Dar de baja el libro? Deja de aparecer en el catálogo, pero sigue en los pedidos.');">
                                <input type="hidden" name="accion" value="Baja">
                                <input type="hidden" name="id" value="<%= lib.getId() %>">
                                <button type="submit" class="btn btn-danger btn-sm">Dar de baja</button>
                            </form>
                        <% } else { %>
                            <form action="<%= ctx %>/libros" method="post" class="d-inline">
                                <input type="hidden" name="accion" value="Reactivar">
                                <input type="hidden" name="id" value="<%= lib.getId() %>">
                                <button type="submit" class="btn btn-warning btn-sm">Reactivar</button>
                            </form>
                        <% } %>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
    <p id="sinResultados" class="text-muted d-none">No hay libros que coincidan con la búsqueda.</p>

    <script>
        // Filtra las filas en el navegador, sin volver a consultar al servidor
        document.getElementById('buscarLibro').addEventListener('input', function () {
            var texto = this.value.trim().toLowerCase();
            var visibles = 0;
            document.querySelectorAll('#tablaLibros tbody tr').forEach(function (fila) {
                var coincide = fila.dataset.buscar.indexOf(texto) !== -1;
                fila.classList.toggle('d-none', !coincide);
                if (coincide) { visibles++; }
            });
            document.getElementById('sinResultados').classList.toggle('d-none', visibles > 0);
        });
    </script>
    <% } %>
</div>

<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>