<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Pedido" %>
<%@ page import="entities.LibroPedido" %>
<%@ page import="util.Formato" %>
<%@ page import="util.Html" %>
<%
    Pedido p = (Pedido) request.getAttribute("pedido");
    boolean vistaAdmin = (Boolean) request.getAttribute("vistaAdmin");
    String ctx = request.getContextPath();
    String urlAcciones = ctx + (vistaAdmin ? "/ventas" : "/mis-pedidos");
    boolean cancelado = Pedido.CANCELADO.equals(p.getEstado());
    boolean enviado = p.getFechaEnvio() != null;
    boolean entregado = p.getFechaRecepcion() != null;
%>
<jsp:include page="header.jsp"/>

<div class="container my-4">
    <a href="<%= urlAcciones %>" class="text-decoration-none">&larr; <%= vistaAdmin ? "Volver a ventas" : "Volver a mis compras" %></a>

    <div class="d-flex justify-content-between align-items-center mt-2 mb-3">
        <h3 class="mb-0">Pedido #<%= p.getId() %></h3>
        <span class="badge fs-6 bg-<%= Formato.colorEstado(p.getEstado()) %>"><%= p.getEstado() %></span>
    </div>

    <jsp:include page="mensaje.jsp"/>

    <% if (cancelado) { %>
        <div class="alert alert-secondary">Este pedido fue cancelado y el stock se devolvió.</div>
    <% } else { %>
    <div class="row text-center mb-4 g-2">
        <div class="col">
            <div class="border rounded p-2 bg-warning-subtle">
                <div class="fw-semibold">Pedido realizado</div>
                <div class="small"><%= Formato.fecha(p.getFechaPedido()) %></div>
            </div>
        </div>
        <div class="col">
            <div class="border rounded p-2 <%= enviado ? "bg-info-subtle" : "text-muted" %>">
                <div class="fw-semibold">Enviado</div>
                <div class="small"><%= Formato.fecha(p.getFechaEnvio()) %></div>
            </div>
        </div>
        <div class="col">
            <div class="border rounded p-2 <%= entregado ? "bg-success-subtle" : "text-muted" %>">
                <div class="fw-semibold">Entregado</div>
                <div class="small"><%= Formato.fecha(p.getFechaRecepcion()) %></div>
            </div>
        </div>
    </div>
    <% } %>

    <div class="row g-4">
        <div class="col-lg-8">
            <table class="table align-middle">
                <thead class="table-light">
                    <tr>
                        <th>Libro</th>
                        <th class="text-center">Cantidad</th>
                        <th class="text-end">Precio unitario</th>
                        <th class="text-end">Subtotal</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (LibroPedido item : p.getItems()) { %>
                    <tr>
                        <td><%= item.getLibro().getTitulo() %></td>
                        <td class="text-center"><%= item.getCantidad() %></td>
                        <td class="text-end"><%= Formato.moneda(item.getPrecioUnitario()) %></td>
                        <td class="text-end"><%= Formato.moneda(item.getSubtotal()) %></td>
                    </tr>
                    <% } %>
                </tbody>
                <tfoot>
                    <tr class="fw-bold">
                        <td colspan="3" class="text-end">Total</td>
                        <td class="text-end"><%= Formato.moneda(p.getTotal()) %></td>
                    </tr>
                </tfoot>
            </table>
        </div>

        <div class="col-lg-4">
            <div class="card shadow-sm mb-3">
                <div class="card-body">
                    <% if (vistaAdmin) { %>
                        <h6 class="text-muted">Cliente</h6>
                        <p class="mb-3"><%= p.getCliente().getNombre() %><br>
                            <a href="mailto:<%= p.getCliente().getMail() %>"><%= p.getCliente().getMail() %></a></p>
                    <% } %>
                    <h6 class="text-muted">Envío</h6>
                    <p class="mb-3"><%= Html.escapar(p.getDireccionEnvio()) %></p>
                    <h6 class="text-muted">Pago</h6>
                    <p class="mb-0"><%= Formato.metodoPago(p.getMetodoPago(), p.getUltimosDigitos()) %><br>
                        <span class="small text-muted">Operación <%= p.getNroOperacion() != null ? p.getNroOperacion() : "-" %></span></p>
                </div>
            </div>

            <% if (vistaAdmin && Pedido.PENDIENTE.equals(p.getEstado())) { %>
                <form action="<%= urlAcciones %>" method="post" class="mb-2">
                    <input type="hidden" name="accion" value="MarcarEnviado">
                    <input type="hidden" name="id" value="<%= p.getId() %>">
                    <button type="submit" class="btn btn-info text-white w-100">Marcar como enviado</button>
                </form>
            <% } %>

            <% if (!vistaAdmin && Pedido.ENVIADO.equals(p.getEstado())) { %>
                <form action="<%= urlAcciones %>" method="post" class="mb-2">
                    <input type="hidden" name="accion" value="ConfirmarRecepcion">
                    <input type="hidden" name="id" value="<%= p.getId() %>">
                    <button type="submit" class="btn btn-success w-100">Confirmar que lo recibí</button>
                </form>
            <% } %>

            <% if (Pedido.PENDIENTE.equals(p.getEstado())) { %>
                <form action="<%= urlAcciones %>" method="post"
                      onsubmit="return confirm('¿Cancelar el pedido #<%= p.getId() %>?');">
                    <input type="hidden" name="accion" value="Cancelar">
                    <input type="hidden" name="id" value="<%= p.getId() %>">
                    <button type="submit" class="btn btn-outline-danger w-100">Cancelar pedido</button>
                </form>
            <% } %>
        </div>
    </div>
</div>

<jsp:include page="footer.jsp"/>