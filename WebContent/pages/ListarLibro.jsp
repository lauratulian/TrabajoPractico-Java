<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Libro" %>
<%@ page import="java.util.LinkedList" %>
<%
    LinkedList<Libro> libros = (LinkedList<Libro>) request.getAttribute("libros");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>

<div class="container my-4">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3 class="mb-0">Libros</h3>
        <a class="btn btn-primary" href="<%= ctx %>/libros?accion=Nuevo">+ Nuevo libro</a>
    </div>

    <jsp:include page="mensaje.jsp"/>

    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead class="table-light">
                <tr>
                    <th></th>
                    <th>Título</th>
                    <th>Autor</th>
                    <th>Editorial</th>
                    <th>Categoría</th>
                    <th class="text-end">Precio</th>
                    <th class="text-end">Stock</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
                <% for (Libro lib : libros) { %>
                <tr>
                    <td style="width: 60px;">
                        <% if (lib.getImagen() != null) { %>
                            <img src="<%= ctx %>/<%= lib.getImagen() %>" alt="" class="img-thumbnail" style="max-height: 60px;">
                        <% } %>
                    </td>
                    <td><%= lib.getTitulo() %></td>
                    <td><%= lib.getAutor().getDescripcion() %></td>
                    <td><%= lib.getEditorial().getDescripcion() %></td>
                    <td><%= lib.getCategoria().getDescripcion() %></td>
                    <td class="text-end">$ <%= String.format("%,.2f", lib.getPrecio()) %></td>
                    <td class="text-end">
                        <span class="badge <%= lib.getStock() == 0 ? "bg-danger" : "bg-secondary" %>"><%= lib.getStock() %></span>
                    </td>
                    <td class="text-end text-nowrap">
                        <a class="btn btn-warning btn-sm"
                           href="<%= ctx %>/libros?accion=Editar&id=<%= lib.getId() %>">Editar</a>
                        <form action="<%= ctx %>/libros" method="post" class="d-inline"
                              onsubmit="return confirm('¿Eliminar el libro?');">
                            <input type="hidden" name="accion" value="Eliminar">
                            <input type="hidden" name="id" value="<%= lib.getId() %>">
                            <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                        </form>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="footer.jsp"/>