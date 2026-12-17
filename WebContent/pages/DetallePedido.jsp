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
<% if (vistaAdmin) { %>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="ventas"/></jsp:include>
<% } %>

<div class="container my-5" style="max-width: 1000px;">
    <a href="<%= urlAcciones %>" class="small"><%= vistaAdmin ? "Volver a pedidos" : "Volver a mis compras" %></a>

    <div class="d-flex justify-content-between align-items-center mt-2">
        <h1 class="h3 mb-0">Pedido #<%= p.getId() %></h1>
        <span class="estado <%= Formato.claseEstado(p.getEstado()) %>"><%= Formato.nombreEstado(p.getEstado()) %></span>
    </div>

    <div class="mt-3"><jsp:include page="mensaje.jsp"/></div>

    <% if (cancelado) { %>
        <div class="alert alert-light border my-4">Este pedido fue cancelado y el stock se devolvió.</div>
    <% } else { %>
    <ol class="progreso-pedido">
        <li class="hecho">
            <strong>Pedido realizado</strong>
            <small><%= Formato.fecha(p.getFechaPedido()) %></small>
        </li>
        <li class="<%= entregado ? "hecho" : (enviado ? "actual" : "") %>">
            <strong>Enviado</strong>
            <small><%= enviado ? Formato.fecha(p.getFechaEnvio()) : "Lo estamos preparando" %></small>
        </li>
        <li class="<%= entregado ? "actual" : "" %>">
            <strong>Entregado</strong>
            <small><%= entregado ? Formato.fecha(p.getFechaRecepcion()) : (vistaAdmin ? "Lo confirma el cliente" : "Confirmalo cuando te llegue") %></small>
        </li>
    </ol>
    <% } %>

    <div class="row g-4">
        <div class="col-md-7">
            <div class="panel-blanco">
                <% for (LibroPedido item : p.getItems()) { %>
                <div class="d-flex justify-content-between gap-3 py-2 border-bottom">
                    <span><%= item.getCantidad() %> × <%= Html.escapar(item.getLibro().getTitulo()) %>
                        <span class="small text-muted d-block"><%= Formato.moneda(item.getPrecioUnitario()) %> c/u</span>
                    </span>
                    <span class="text-nowrap"><%= Formato.moneda(item.getSubtotal()) %></span>
                </div>
                <% } %>
                <div class="d-flex justify-content-between align-items-baseline pt-3">
                    <span class="fw-semibold">Total</span>
                    <span class="h5 mb-0"><%= Formato.moneda(p.getTotal()) %></span>
                </div>
            </div>
        </div>

        <div class="col-md-5">
            <div class="panel-blanco mb-3">
                <% if (vistaAdmin) { %>
                    <small class="text-muted">Cliente</small>
                    <p class="mb-3"><%= Html.escapar(p.getCliente().getNombre()) %><br>
                        <a href="mailto:<%= Html.escapar(p.getCliente().getMail()) %>"><%= Html.escapar(p.getCliente().getMail()) %></a></p>
                <% } %>
                <small class="text-muted">Envío</small>
                <p class="mb-3"><%= Html.escapar(p.getDireccionEnvio()) %></p>
                <small class="text-muted">Pago</small>
                <p class="mb-0"><%= Formato.metodoPago(p.getMetodoPago(), p.getUltimosDigitos()) %></p>
                <small class="text-muted">Operación <%= p.getNroOperacion() != null ? p.getNroOperacion() : "-" %></small>
            </div>

            <% if (vistaAdmin && Pedido.PENDIENTE.equals(p.getEstado())) { %>
                <form action="<%= urlAcciones %>" method="post" class="mb-2">
                    <input type="hidden" name="accion" value="MarcarEnviado">
                    <input type="hidden" name="id" value="<%= p.getId() %>">
                    <button type="submit" class="btn btn-primary w-100">Marcar como enviado</button>
                </form>
            <% } %>

            <% if (!vistaAdmin && Pedido.ENVIADO.equals(p.getEstado())) { %>
                <form action="<%= urlAcciones %>" method="post" class="mb-2">
                    <input type="hidden" name="accion" value="ConfirmarRecepcion">
                    <input type="hidden" name="id" value="<%= p.getId() %>">
                    <button type="submit" class="btn btn-primary w-100">Confirmar que lo recibí</button>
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

<% if (vistaAdmin) { %>
<jsp:include page="finAdmin.jsp"/>
<% } %>
<jsp:include page="footer.jsp"/>
