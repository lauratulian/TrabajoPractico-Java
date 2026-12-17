<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.ItemCarrito" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Formato" %>
<%
    LinkedList<ItemCarrito> carrito = (LinkedList<ItemCarrito>) session.getAttribute("carrito");
    double total = (Double) request.getAttribute("total");
    String aviso = (String) request.getAttribute("aviso");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>

<div class="container my-4">
    <h3 class="mb-3">Tu carrito</h3>

    <jsp:include page="mensaje.jsp"/>

    <% if (aviso != null) { %>
        <div class="alert alert-warning"><%= aviso %></div>
    <% } %>

    <% if (carrito == null || carrito.isEmpty()) { %>
        <div class="alert alert-light border">
            Tu carrito está vacío.
            <a href="<%= ctx %>/controlador?menu=Catalogo">Ver el catálogo</a>
        </div>
    <% } else { %>
    <div class="row g-4">
        <div class="col-lg-8">
            <div class="table-responsive">
                <table class="table align-middle">
                    <thead class="table-light">
                        <tr>
                            <th>Libro</th>
                            <th class="text-end">Precio</th>
                            <th style="width: 170px;">Cantidad</th>
                            <th class="text-end">Subtotal</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (ItemCarrito item : carrito) { %>
                        <tr>
                            <td>
                                <div class="d-flex align-items-center">
                                    <% if (item.getLibro().getImagen() != null) { %>
                                        <img src="<%= ctx %>/<%= item.getLibro().getImagen() %>" alt=""
                                             class="me-3 rounded" style="height: 60px; width: 42px; object-fit: cover;">
                                    <% } %>
                                    <div>
                                        <div class="fw-semibold"><%= item.getLibro().getTitulo() %></div>
                                        <div class="small text-muted"><%= item.getLibro().getAutor().getDescripcion() %></div>
                                    </div>
                                </div>
                            </td>
                            <td class="text-end"><%= Formato.moneda(item.getLibro().getPrecio()) %></td>
                            <td>
                                <form action="<%= ctx %>/carrito" method="post" class="d-flex gap-1">
                                    <input type="hidden" name="accion" value="Actualizar">
                                    <input type="hidden" name="id" value="<%= item.getLibro().getId() %>">
                                    <input type="number" name="cantidad" value="<%= item.getCantidad() %>"
                                           min="1" max="<%= item.getLibro().getStock() %>"
                                           class="form-control form-control-sm" style="width: 70px;">
                                    <button type="submit" class="btn btn-outline-secondary btn-sm">Actualizar</button>
                                </form>
                            </td>
                            <td class="text-end"><%= Formato.moneda(item.getSubtotal()) %></td>
                            <td class="text-end">
                                <form action="<%= ctx %>/carrito" method="post" class="m-0">
                                    <input type="hidden" name="accion" value="Quitar">
                                    <input type="hidden" name="id" value="<%= item.getLibro().getId() %>">
                                    <button type="submit" class="btn btn-link text-danger btn-sm">Quitar</button>
                                </form>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>

            <form action="<%= ctx %>/carrito" method="post" onsubmit="return confirm('¿Vaciar el carrito?');">
                <input type="hidden" name="accion" value="Vaciar">
                <button type="submit" class="btn btn-outline-danger btn-sm">Vaciar carrito</button>
                <a href="<%= ctx %>/controlador?menu=Catalogo" class="btn btn-link btn-sm">Seguir comprando</a>
            </form>
        </div>

        <div class="col-lg-4">
            <div class="card shadow-sm">
                <div class="card-body">
                    <h5 class="card-title">Resumen</h5>
                    <div class="d-flex justify-content-between mb-2">
                        <span>Envío</span><span class="text-success">Gratis</span>
                    </div>
                    <hr>
                    <div class="d-flex justify-content-between fs-5 fw-bold mb-3">
                        <span>Total</span><span><%= Formato.moneda(total) %></span>
                    </div>
                    <a href="<%= ctx %>/compra" class="btn btn-info text-white w-100">Continuar con la compra</a>
                    <% if (session.getAttribute("usuario") == null) { %>
                        <p class="small text-muted mt-2 mb-0">Te vamos a pedir que inicies sesión para terminar la compra.</p>
                    <% } %>
                </div>
            </div>
        </div>
    </div>
    <% } %>
</div>

<jsp:include page="footer.jsp"/>