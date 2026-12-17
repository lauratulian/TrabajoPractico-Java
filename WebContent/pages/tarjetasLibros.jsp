<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Libro" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Formato" %>
<%
    LinkedList<Libro> libros = (LinkedList<Libro>) request.getAttribute("libros");
    String ctx = request.getContextPath();
%>
<% if (libros == null || libros.isEmpty()) { %>
    <div class="alert alert-light border">No hay libros para mostrar.</div>
<% } else { %>
<div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-4 g-4">
    <% for (Libro lib : libros) { %>
    <div class="col">
        <div class="card h-100 shadow-sm">
            <% if (lib.getImagen() != null) { %>
                <img src="<%= ctx %>/<%= lib.getImagen() %>" class="card-img-top"
                     alt="<%= lib.getTitulo() %>" style="height: 260px; object-fit: cover;">
            <% } else { %>
                <div class="card-img-top bg-light d-flex align-items-center justify-content-center text-muted"
                     style="height: 260px;">Sin imagen</div>
            <% } %>

            <div class="card-body d-flex flex-column">
                <h6 class="card-title mb-1"><%= lib.getTitulo() %></h6>

                <a class="small text-decoration-none"
                   href="<%= ctx %>/controlador?menu=Catalogo&tipo=autor&id=<%= lib.getAutor().getId() %>">
                    <%= lib.getAutor().getDescripcion() %>
                </a>
                <a class="small text-muted text-decoration-none mb-2"
                   href="<%= ctx %>/controlador?menu=Catalogo&tipo=editorial&id=<%= lib.getEditorial().getId() %>">
                    <%= lib.getEditorial().getDescripcion() %>
                </a>

                <p class="fw-bold text-info mb-2"><%= Formato.moneda(lib.getPrecio()) %></p>

                <div class="mt-auto">
                    <% if (lib.getStock() > 0) { %>
                        <form action="<%= ctx %>/carrito" method="post" class="m-0">
                            <input type="hidden" name="accion" value="Agregar">
                            <input type="hidden" name="id" value="<%= lib.getId() %>">
                            <button type="submit" class="btn btn-outline-info btn-sm w-100">Agregar al carrito</button>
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