<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.ItemCarrito" %>
<%@ page import="entities.Libro" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Formato" %>
<%@ page import="util.Html" %>
<%@ page import="util.Formato" %>
<%
    LinkedList<ItemCarrito> carrito = (LinkedList<ItemCarrito>) session.getAttribute("carrito");
    double total = (Double) request.getAttribute("total");
    String aviso = (String) request.getAttribute("aviso");
    String ctx = request.getContextPath();
    int cantidadLibros = 0;
    if (carrito != null) {
        for (ItemCarrito i : carrito) { cantidadLibros += i.getCantidad(); }
    }
%>
<jsp:include page="header.jsp"/>

<div class="container my-5">
    <jsp:include page="mensaje.jsp"/>

    <% if (aviso != null) { %>
        <div class="alert alert-warning"><%= aviso %></div>
    <% } %>

    <% if (carrito == null || carrito.isEmpty()) { %>
        <div class="text-center py-5">
            <h1 class="h3 mb-2">Tu carrito está vacío</h1>
            <p class="text-muted mb-4">Agregá libros desde el catálogo y aparecen acá.</p>
            <a href="<%= ctx %>/controlador?menu=Catalogo" class="btn btn-primary btn-lg btn-flecha">Explorá el catálogo</a>
        </div>
    <% } else { %>
    <div class="row g-5">
        <div class="col-lg-8">
            <h1 class="h3 mb-1">Tu carrito</h1>
            <p class="text-muted mb-2"><%= cantidadLibros %> <%= cantidadLibros == 1 ? "libro" : "libros" %></p>

            <% for (ItemCarrito item : carrito) {
                Libro lib = item.getLibro();
                boolean hayMas = item.getCantidad() < lib.getStock();
            %>
            <div class="item-carrito">
                <div class="tapa-libro">
                    <% if (lib.getImagen() != null) { %>
                            <img src="<%= Formato.urlImagen(ctx, lib.getImagen()) %>" alt="">
                    <% } else { %>
                        <div class="tapa-generada tapa-<%= lib.getId() % 3 %>">
                            <span class="titulo"><%= Html.escapar(lib.getTitulo()) %></span>
                            <span class="autor"></span>
                        </div>
                    <% } %>
                </div>

                <div>
                    <div class="fw-semibold"><%= Html.escapar(lib.getTitulo()) %></div>
                    <div class="small text-muted mb-1">
                        <%= Html.escapar(lib.getAutor().getDescripcion()) %> · <%= Formato.moneda(lib.getPrecio()) %> c/u
                    </div>
                    <form action="<%= ctx %>/carrito" method="post" class="m-0">
                        <input type="hidden" name="accion" value="Quitar">
                        <input type="hidden" name="id" value="<%= lib.getId() %>">
                        <button type="submit" class="link-quitar">Quitar</button>
                    </form>
                </div>

                <div class="selector-cantidad" aria-label="Cantidad de <%= Html.escapar(lib.getTitulo()) %>">
                    <form action="<%= ctx %>/carrito" method="post">
                        <input type="hidden" name="accion" value="Actualizar">
                        <input type="hidden" name="id" value="<%= lib.getId() %>">
                        <input type="hidden" name="cantidad" value="<%= item.getCantidad() - 1 %>">
                        <button type="submit" aria-label="Uno menos" <%= item.getCantidad() <= 1 ? "disabled" : "" %>>−</button>
                    </form>
                    <span class="valor"><%= item.getCantidad() %></span>
                    <form action="<%= ctx %>/carrito" method="post">
                        <input type="hidden" name="accion" value="Actualizar">
                        <input type="hidden" name="id" value="<%= lib.getId() %>">
                        <input type="hidden" name="cantidad" value="<%= item.getCantidad() + 1 %>">
                        <button type="submit" aria-label="Uno más" <%= hayMas ? "" : "disabled" %>
                                title="<%= hayMas ? "" : "No hay más stock" %>">+</button>
                    </form>
                </div>

                <div class="subtotal"><%= Formato.moneda(item.getSubtotal()) %></div>
            </div>
            <% } %>

            <div class="d-flex justify-content-between align-items-center mt-3">
                <a href="<%= ctx %>/controlador?menu=Catalogo">Seguir comprando</a>
                <form action="<%= ctx %>/carrito" method="post" class="m-0" onsubmit="return confirm('¿Vaciar el carrito?');">
                    <input type="hidden" name="accion" value="Vaciar">
                    <button type="submit" class="link-quitar">Vaciar carrito</button>
                </form>
            </div>
        </div>

        <div class="col-lg-4">
            <div class="panel-resumen">
                <h2 class="h5 mb-3">Resumen</h2>
                <div class="d-flex justify-content-between mb-2">
                    <span>Subtotal</span><span><%= Formato.moneda(total) %></span>
                </div>
                <div class="d-flex justify-content-between mb-3">
                    <span>Envío</span><span class="fw-semibold" style="color: #2F7D5B;">Gratis</span>
                </div>
                <div class="d-flex justify-content-between align-items-baseline border-top pt-3 mb-4">
                    <span class="fw-semibold">Total</span><span class="h4 mb-0"><%= Formato.moneda(total) %></span>
                </div>
                <a href="<%= ctx %>/compra" class="btn btn-primary btn-lg w-100 btn-flecha justify-content-center">Continuar con la compra</a>
                <% if (session.getAttribute("usuario") == null) { %>
                    <p class="small text-muted mt-3 mb-0">Te vamos a pedir que ingreses con tu cuenta para terminar la compra.</p>
                <% } %>
            </div>
        </div>
    </div>
    <% } %>
</div>

<jsp:include page="footer.jsp"/>
