<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Categoria" %>
<%@ page import="entities.Autor" %>
<%@ page import="entities.Editorial" %>
<%@ page import="entities.Libro" %>
<%@ page import="entities.FiltroLibros" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="java.util.LinkedHashMap" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.net.URLEncoder" %>
<%@ page import="util.Html" %>
<%!
    /** Arma el link del catálogo con los filtros actuales, cambiando uno (valor null lo saca). */
    private String link(String ctx, Map<String, String> actuales, String clave, String valor) throws java.io.UnsupportedEncodingException {
        Map<String, String> p = new LinkedHashMap<>(actuales);
        if (valor == null) { p.remove(clave); } else { p.put(clave, valor); }
        StringBuilder sb = new StringBuilder(ctx + "/controlador?menu=Catalogo");
        for (Map.Entry<String, String> e : p.entrySet()) {
            sb.append("&").append(e.getKey()).append("=").append(URLEncoder.encode(e.getValue(), "UTF-8"));
        }
        return sb.toString();
    }
%>
<%
    String ctx = request.getContextPath();
    FiltroLibros f = (FiltroLibros) request.getAttribute("filtro");
    LinkedList<Libro> libros = (LinkedList<Libro>) request.getAttribute("libros");
    LinkedList<Categoria> categorias = (LinkedList<Categoria>) request.getAttribute("categorias");
    LinkedList<Autor> autores = (LinkedList<Autor>) request.getAttribute("autores");
    LinkedList<Editorial> editoriales = (LinkedList<Editorial>) request.getAttribute("editoriales");
    int totalLibros = (Integer) request.getAttribute("totalLibros");

    // Filtros activos, para armar los links y las etiquetas
    Map<String, String> actuales = new LinkedHashMap<>();
    if (f.getTexto() != null) { actuales.put("q", f.getTexto()); }
    if (f.getIdCategoria() > 0) { actuales.put("categoria", String.valueOf(f.getIdCategoria())); }
    if (f.getIdAutor() > 0) { actuales.put("autor", String.valueOf(f.getIdAutor())); }
    if (f.getIdEditorial() > 0) { actuales.put("editorial", String.valueOf(f.getIdEditorial())); }
    if (f.isSoloConStock()) { actuales.put("stock", "1"); }
    if (!FiltroLibros.ORDEN_NUEVOS.equals(f.getOrden())) { actuales.put("orden", f.getOrden()); }

    String nombreCategoria = null, nombreAutor = null, nombreEditorial = null;
    for (Categoria c : categorias) { if (c.getId() == f.getIdCategoria()) nombreCategoria = c.getDescripcion(); }
    for (Autor a : autores) { if (a.getId() == f.getIdAutor()) nombreAutor = a.getDescripcion(); }
    for (Editorial e : editoriales) { if (e.getId() == f.getIdEditorial()) nombreEditorial = e.getDescripcion(); }
%>
<jsp:include page="header.jsp"/>

<div class="container my-5">
    <div class="d-flex justify-content-between align-items-end flex-wrap gap-3 mb-4">
        <div>
            <h1 class="h2 mb-1">Catálogo</h1>
            <p class="text-muted mb-0"><%= totalLibros %> libros de <%= autores.size() %> autores y <%= editoriales.size() %> editoriales</p>
        </div>
        <button class="btn btn-outline-primary d-lg-none" type="button" data-bs-toggle="offcanvas" data-bs-target="#panelFiltros"
                aria-controls="panelFiltros">Filtros<%= f.tieneFiltros() ? " (" + (actuales.size() - (actuales.containsKey("orden") ? 1 : 0)) + ")" : "" %></button>
    </div>

    <div class="row g-4">
        <%-- Panel de filtros: fijo a la izquierda en pantallas grandes, se abre de costado en el celular --%>
        <aside class="col-lg-3">
            <div class="offcanvas-lg offcanvas-start" tabindex="-1" id="panelFiltros" aria-labelledby="tituloFiltros">
                <div class="offcanvas-header">
                    <h2 class="offcanvas-title h5" id="tituloFiltros">Filtros</h2>
                    <button type="button" class="btn-close" data-bs-dismiss="offcanvas" data-bs-target="#panelFiltros" aria-label="Cerrar"></button>
                </div>
                <div class="offcanvas-body">
                    <form id="formFiltros" class="filtros w-100" action="<%= ctx %>/controlador" method="get">
                        <input type="hidden" name="menu" value="Catalogo">
                        <% if (f.getIdCategoria() > 0) { %>
                            <input type="hidden" name="categoria" value="<%= f.getIdCategoria() %>">
                        <% } %>

                        <div class="bloque">
                            <label for="q" class="titulo-filtro">Buscar</label>
                            <div class="input-group">
                                <input type="search" id="q" name="q" value="<%= Html.escapar(f.getTexto()) %>"
                                       class="form-control" placeholder="Título o autor">
                                <button type="submit" class="btn btn-outline-primary" aria-label="Buscar">Buscar</button>
                            </div>
                        </div>

                        <div class="bloque">
                            <span class="titulo-filtro">Categoría</span>
                            <nav class="lista-filtro" aria-label="Categorías">
                                <a href="<%= Html.escapar(link(ctx, actuales, "categoria", null)) %>"
                                   class="<%= f.getIdCategoria() == 0 ? "activo" : "" %>">Todas <small><%= totalLibros %></small></a>
                                <% for (Categoria c : categorias) { %>
                                    <a href="<%= Html.escapar(link(ctx, actuales, "categoria", String.valueOf(c.getId()))) %>"
                                       class="<%= c.getId() == f.getIdCategoria() ? "activo" : "" %>">
                                        <%= Html.escapar(c.getDescripcion()) %> <small><%= c.getCantidadLibros() %></small>
                                    </a>
                                <% } %>
                            </nav>
                        </div>

                        <div class="bloque">
                            <label for="autor" class="titulo-filtro">Autor</label>
                            <select id="autor" name="autor" class="form-select" onchange="this.form.submit()">
                                <option value="">Todos los autores</option>
                                <% for (Autor a : autores) { %>
                                    <option value="<%= a.getId() %>" <%= a.getId() == f.getIdAutor() ? "selected" : "" %>><%= Html.escapar(a.getDescripcion()) %></option>
                                <% } %>
                            </select>
                        </div>

                        <div class="bloque">
                            <label for="editorial" class="titulo-filtro">Editorial</label>
                            <select id="editorial" name="editorial" class="form-select" onchange="this.form.submit()">
                                <option value="">Todas las editoriales</option>
                                <% for (Editorial e : editoriales) { %>
                                    <option value="<%= e.getId() %>" <%= e.getId() == f.getIdEditorial() ? "selected" : "" %>><%= Html.escapar(e.getDescripcion()) %></option>
                                <% } %>
                            </select>
                        </div>

                        <div class="bloque">
                            <div class="form-check">
                                <input class="form-check-input" type="checkbox" name="stock" value="1" id="stock"
                                       <%= f.isSoloConStock() ? "checked" : "" %> onchange="this.form.submit()">
                                <label class="form-check-label" for="stock">Solo libros con stock</label>
                            </div>
                        </div>
                    </form>
                </div>
            </div>
        </aside>

        <section class="col-lg-9">
            <div class="barra-resultados">
                <div class="d-flex flex-wrap align-items-center gap-2">
                    <strong><%= libros.size() %> <%= libros.size() == 1 ? "libro" : "libros" %></strong>
                    <% if (f.getTexto() != null) { %>
                        <a class="chip-filtro" href="<%= Html.escapar(link(ctx, actuales, "q", null)) %>">"<%= Html.escapar(f.getTexto()) %>" <span aria-label="Quitar filtro">✕</span></a>
                    <% } %>
                    <% if (nombreCategoria != null) { %>
                        <a class="chip-filtro" href="<%= Html.escapar(link(ctx, actuales, "categoria", null)) %>"><%= Html.escapar(nombreCategoria) %> <span aria-label="Quitar filtro">✕</span></a>
                    <% } %>
                    <% if (nombreAutor != null) { %>
                        <a class="chip-filtro" href="<%= Html.escapar(link(ctx, actuales, "autor", null)) %>"><%= Html.escapar(nombreAutor) %> <span aria-label="Quitar filtro">✕</span></a>
                    <% } %>
                    <% if (nombreEditorial != null) { %>
                        <a class="chip-filtro" href="<%= Html.escapar(link(ctx, actuales, "editorial", null)) %>"><%= Html.escapar(nombreEditorial) %> <span aria-label="Quitar filtro">✕</span></a>
                    <% } %>
                    <% if (f.isSoloConStock()) { %>
                        <a class="chip-filtro" href="<%= Html.escapar(link(ctx, actuales, "stock", null)) %>">Con stock <span aria-label="Quitar filtro">✕</span></a>
                    <% } %>
                    <% if (f.tieneFiltros()) { %>
                        <a href="<%= ctx %>/controlador?menu=Catalogo" class="small ms-1">Limpiar filtros</a>
                    <% } %>
                </div>

                <div class="d-flex align-items-center gap-2">
                    <label for="orden" class="small text-muted text-nowrap">Ordenar por</label>
                    <select id="orden" name="orden" form="formFiltros" class="form-select form-select-sm w-auto" onchange="this.form.submit()">
                        <option value="nuevos" <%= FiltroLibros.ORDEN_NUEVOS.equals(f.getOrden()) ? "selected" : "" %>>Más nuevos</option>
                        <option value="titulo" <%= FiltroLibros.ORDEN_TITULO.equals(f.getOrden()) ? "selected" : "" %>>Título (A-Z)</option>
                        <option value="precio_menor" <%= FiltroLibros.ORDEN_PRECIO_MENOR.equals(f.getOrden()) ? "selected" : "" %>>Precio: menor a mayor</option>
                        <option value="precio_mayor" <%= FiltroLibros.ORDEN_PRECIO_MAYOR.equals(f.getOrden()) ? "selected" : "" %>>Precio: mayor a menor</option>
                    </select>
                </div>
            </div>

            <% if (libros.isEmpty()) { %>
                <div class="text-center py-5">
                    <h2 class="h5 mb-2">No hay libros con esos filtros</h2>
                    <p class="text-muted mb-3">Probá sacando alguno o buscá con otras palabras.</p>
                    <a href="<%= ctx %>/controlador?menu=Catalogo" class="btn btn-outline-primary">Ver todo el catálogo</a>
                </div>
            <% } else { %>
                <jsp:include page="tarjetasLibros.jsp">
                    <jsp:param name="columnas" value="3"/>
                </jsp:include>
            <% } %>
        </section>
    </div>
</div>

<jsp:include page="footer.jsp"/>