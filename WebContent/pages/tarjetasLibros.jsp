<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Libro" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Formato" %>
<%@ page import="util.Html" %>
<%
    LinkedList<Libro> libros = (LinkedList<Libro>) request.getAttribute("libros");
    String ctx = request.getContextPath();
    String columnasLg = "3".equals(request.getParameter("columnas")) ? "row-cols-lg-3" : "row-cols-lg-4";
%>
<% if (libros == null || libros.isEmpty()) { %>
    <div class="alert alert-light border">Todavía no hay libros en esta sección. Mirá el catálogo completo.</div>
<% } else { %>
<div class="row row-cols-2 row-cols-md-3 <%= columnasLg %> g-3 g-md-4">
    <% for (Libro lib : libros) { %>
    <div class="col">
        <div class="card libro-card h-100">
            <div class="p-2 pb-0">
                <div class="tapa-libro">
                    <% if (lib.getImagen() != null) { %>
                        <img src="<%= Formato.urlImagen(ctx, lib.getImagen()) %>" alt="Tapa de <%= Html.escapar(lib.getTitulo()) %>" loading="lazy">
                    <% } else { %>
                        <div class="tapa-generada tapa-<%= lib.getId() % 3 %>">
                            <span class="titulo"><%= Html.escapar(lib.getTitulo()) %></span>
                            <span class="autor"><%= Html.escapar(lib.getAutor().getDescripcion()) %></span>
                        </div>
                    <% } %>
                </div>
            </div>

            <div class="card-body d-flex flex-column">
                <h6 class="card-title mb-1"><%= Html.escapar(lib.getTitulo()) %></h6>

                <a class="small autor-link"
                   href="<%= ctx %>/controlador?menu=Catalogo&autor=<%= lib.getAutor().getId() %>">
                    <%= Html.escapar(lib.getAutor().getDescripcion()) %>
                </a>
                <a class="small text-muted text-decoration-none mb-2"
                   href="<%= ctx %>/controlador?menu=Catalogo&editorial=<%= lib.getEditorial().getId() %>">
                    <%= Html.escapar(lib.getEditorial().getDescripcion()) %>
                </a>

                <div class="mt-auto">
                    <p class="precio mb-2"><%= Formato.moneda(lib.getPrecio()) %></p>
                    <% if (lib.getStock() > 0) { %>
                        <form action="<%= ctx %>/carrito" method="post" class="m-0">
                            <input type="hidden" name="accion" value="Agregar">
                            <input type="hidden" name="id" value="<%= lib.getId() %>">
                            <button type="submit" class="btn btn-outline-primary btn-sm w-100">Agregar al carrito</button>
                        </form>
                    <% } else { %>
                        <button class="btn btn-outline-secondary btn-sm w-100" disabled>Sin stock</button>
                    <% } %>
                </div>
            </div>
        </div>
    </div>
    <% } %>
</div>
<% } %>