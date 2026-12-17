<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Libro" %>
<%@ page import="entities.Categoria" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Html" %>
<%@ page import="util.Formato" %>
<%
    LinkedList<Libro> novedades = (LinkedList<Libro>) request.getAttribute("libros");
    LinkedList<Categoria> categorias = (LinkedList<Categoria>) request.getAttribute("categorias");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>

<section class="portada">
    <div class="container py-5">
        <div class="row align-items-center gy-5 py-lg-4">
            <div class="col-lg-6">
                <h1 class="mb-3">Tu próxima lectura, a un clic de Rosario</h1>
                <p class="mb-4">Elegí tus libros, pagá online y seguí el envío desde Mis compras. Si preferís, pasá a buscarlos por el local.</p>
                <div class="d-flex flex-wrap gap-2">
                    <a href="<%= ctx %>/controlador?menu=Catalogo" class="btn btn-primary btn-lg btn-flecha">Explorá el catálogo</a>
                    <a href="<%= ctx %>/controlador?menu=Local" class="btn btn-outline-light btn-lg">Cómo llegar al local</a>
                </div>
            </div>
            <div class="col-lg-6 d-none d-md-block">
                <div class="pila-tapas" aria-hidden="true">
                    <% if (novedades != null) {
                        int n = 0;
                        for (Libro lib : novedades) {
                            if (n++ == 3) break; %>
                    <div class="tapa-libro">
                        <% if (lib.getImagen() != null) { %>
                            <img src="<%= Formato.urlImagen(ctx, lib.getImagen()) %>" alt="">
                        <% } else { %>
                            <div class="tapa-generada tapa-<%= lib.getId() % 3 %>">
                                <span class="titulo"><%= Html.escapar(lib.getTitulo()) %></span>
                                <span class="autor"><%= Html.escapar(lib.getAutor().getDescripcion()) %></span>
                            </div>
                        <% } %>
                    </div>
                    <% } } %>
                </div>
            </div>
        </div>
    </div>
</section>

<div class="container mt-5">
    <div class="row g-3 g-lg-4">
        <div class="col-md-4">
            <div class="banner banner-tinta">
                <div>
                    <h3>Encontrá tu próxima lectura</h3>
                    <p>Buscá por categoría, autor o editorial.</p>
                </div>
                <a href="<%= ctx %>/controlador?menu=Catalogo" class="btn btn-primary btn-lg btn-flecha">Buscar libros</a>
            </div>
        </div>
        <div class="col-md-4">
            <div class="banner banner-agua">
                <div>
                    <h3>Pasá por el local</h3>
                    <p>Retirá tu pedido o mirá los libros en persona.</p>
                </div>
                <a href="<%= ctx %>/controlador?menu=Local" class="btn btn-tinta btn-lg btn-flecha">Ver dirección</a>
            </div>
        </div>
        <div class="col-md-4">
            <div class="banner banner-coral">
                <div>
                    <h3>Comprá fácil y rápido</h3>
                    <p>Pagá online y seguí el envío desde Mis compras.</p>
                </div>
                <a href="<%= ctx %>/carrito" class="btn btn-outline-light btn-lg btn-flecha">Ir al carrito</a>
            </div>
        </div>
    </div>
</div>

<% if (categorias != null && !categorias.isEmpty()) { %>
<div class="container mt-5">
    <h2 class="h4 mb-3">Explorá por categoría</h2>
    <div class="categorias-rapidas">
        <% for (Categoria cat : categorias) { %>
            <a class="chip-categoria" href="<%= ctx %>/controlador?menu=Catalogo&categoria=<%= cat.getId() %>">
                <%= Html.escapar(cat.getDescripcion()) %> <small><%= cat.getCantidadLibros() %></small>
            </a>
        <% } %>
    </div>
</div>
<% } %>

<div class="container my-5">
    <div class="d-flex justify-content-between align-items-baseline mb-4">
        <h2 class="h3 mb-0">Novedades</h2>
        <a href="<%= ctx %>/controlador?menu=Catalogo" class="btn btn-outline-primary btn-sm btn-flecha">Ver todo</a>
    </div>

    <jsp:include page="tarjetasLibros.jsp"/>
</div>

<jsp:include page="footer.jsp"/>