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
                <p class="mb-4">Tus libros favoritos en un solo lugar.</p>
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

<%-- Atajos: toda la tarjeta es el link --%>
<div class="container mt-5">
    <div class="row g-3 g-lg-4">
        <div class="col-lg-4">
            <a class="atajo atajo-tinta" href="<%= ctx %>/controlador?menu=Catalogo&orden=nuevos">
                <span class="atajo-marca"><svg viewBox="0 0 64 64" fill="none" aria-hidden="true"><path d="M32 15H9v32c8-2 16-1 23 4M32 15h23v32c-8-2-16-1-23 4" stroke="currentColor" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M28.5 15h7v38l-3.5-3.5-3.5 3.5z" class="cinta"/></svg><span>Trama</span></span>
                <span class="atajo-texto">
                    <span class="atajo-titulo">Encontrá tu próxima lectura</span>
                    <span class="atajo-indicacion">Ver novedades <span aria-hidden="true">→</span></span>
                </span>
            </a>
        </div>
        <div class="col-lg-4">
            <a class="atajo atajo-local" href="<%= ctx %>/controlador?menu=Local">
                <svg class="fachada" viewBox="0 0 240 180" fill="none" aria-hidden="true">
                    <ellipse cx="120" cy="170" rx="110" ry="7" fill="#D9D5E8"/>
                    <rect x="34" y="44" width="172" height="124" rx="4" fill="#FFFFFF" stroke="#2E3281" stroke-width="2.2"/>
                    <rect x="26" y="22" width="188" height="24" rx="5" fill="#2E3281"/>
                    <text x="120" y="39" text-anchor="middle" font-family="Bricolage Grotesque, sans-serif" font-weight="700" font-size="13" letter-spacing="3" fill="#FFFFFF">TRAMA</text>
                    <path d="M30 46h180l-8 20H38z" fill="#DC5F49"/>
                    <path d="M58 46l-4 20M88 46l-2 20M120 46v20M152 46l2 20M182 46l4 20" stroke="#FFFFFF" stroke-width="7" opacity=".35"/>
                    <path d="M38 66c6 6 14 6 20 0 6 6 14 6 20 0 6 6 14 6 20 0 6 6 14 6 20 0 6 6 14 6 20 0 6 6 14 6 20 0 6 6 14 6 20 0 6 6 14 6 20 0" stroke="#DC5F49" stroke-width="2.2"/>
                    <rect x="48" y="84" width="88" height="62" rx="3" fill="#EAE8F2" stroke="#2E3281" stroke-width="2"/>
                    <path d="M48 116h88" stroke="#2E3281" stroke-width="1.6"/>
                    <rect x="56" y="94" width="8" height="22" fill="#2E3281"/><rect x="66" y="98" width="7" height="18" fill="#DC5F49"/><rect x="75" y="92" width="9" height="24" fill="#0B0E22"/><rect x="86" y="96" width="7" height="20" fill="#AED8DD"/><path d="M96 116l6-21 7 2-6 21z" fill="#2E3281"/>
                    <rect x="58" y="126" width="7" height="20" fill="#AED8DD"/><rect x="67" y="122" width="9" height="24" fill="#2E3281"/><rect x="78" y="128" width="7" height="18" fill="#DC5F49"/><rect x="104" y="124" width="8" height="22" fill="#0B0E22"/><rect x="114" y="128" width="7" height="18" fill="#2E3281"/>
                    <rect x="150" y="84" width="40" height="84" rx="3" fill="#EAE8F2" stroke="#2E3281" stroke-width="2"/>
                    <rect x="157" y="92" width="26" height="30" rx="2" fill="#FFFFFF" stroke="#2E3281" stroke-width="1.6"/>
                    <circle cx="183" cy="130" r="2.4" fill="#2E3281"/>
                </svg>
                <span class="atajo-texto">
                    <span class="atajo-titulo">Pasá por el local</span>
                    <span class="atajo-indicacion">Cómo llegar <span aria-hidden="true">→</span></span>
                </span>
            </a>
        </div>
        <div class="col-lg-4">
            <a class="atajo atajo-coral" href="<%= ctx %>/controlador?menu=Catalogo">
                <span class="atajo-marca"><svg viewBox="0 0 64 64" fill="none" aria-hidden="true"><path d="M32 15H9v32c8-2 16-1 23 4M32 15h23v32c-8-2-16-1-23 4" stroke="currentColor" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M28.5 15h7v38l-3.5-3.5-3.5 3.5z" class="cinta"/></svg><span>Trama</span></span>
                <span class="atajo-texto">
                    <span class="atajo-titulo">Comprá libros fácil y rápido</span>
                    <span class="atajo-indicacion">Ver catálogo <span aria-hidden="true">→</span></span>
                </span>
            </a>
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