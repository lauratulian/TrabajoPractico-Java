<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Pedido" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Formato" %>
<%
    LinkedList<Pedido> pedidos = (LinkedList<Pedido>) request.getAttribute("pedidos");
    String filtro = (String) request.getAttribute("estadoFiltro");
    String[] estados = { Pedido.PENDIENTE, Pedido.ENVIADO, Pedido.ENTREGADO, Pedido.CANCELADO };
    double totalVendido = 0;
    for (Pedido p : pedidos) {
        if (!Pedido.CANCELADO.equals(p.getEstado())) { totalVendido += p.getTotal(); }
    }
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="ventas"/></jsp:include>

<div class="container my-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3 class="mb-0">Ventas</h3>
        <span class="text-muted">Total (sin cancelados): <strong><%= Formato.moneda(totalVendido) %></strong></span>
    </div>

    <jsp:include page="mensaje.jsp"/>

    <ul class="nav nav-pills mb-3">
        <li class="nav-item">
            <a class="nav-link <%= filtro == null ? "active" : "" %>" href="<%= ctx %>/ventas">Todos</a>
        </li>
        <% for (String e : estados) { %>
        <li class="nav-item">
            <a class="nav-link <%= e.equals(filtro) ? "active" : "" %>" href="<%= ctx %>/ventas?estado=<%= e %>">
                <%= e.charAt(0) + e.substring(1).toLowerCase() %>
            </a>
        </li>
        <% } %>
    </ul>

    <% if (pedidos.isEmpty()) { %>
        <div class="alert alert-light border">No hay pedidos para mostrar.</div>
    <% } else { %>
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead class="table-light">
                <tr>
                    <th>Pedido</th>
                    <th>Fecha</th>
                    <th>Cliente</th>
                    <th class="text-center">Libros</th>
                    <th class="text-end">Total</th>
                    <th>Estado</th>
                    <th></th>
                </tr>
            </thead>
            <tbody>
                <% for (Pedido p : pedidos) { %>
                <tr>
                    <td>#<%= p.getId() %></td>
                    <td><%= Formato.fecha(p.getFechaPedido()) %></td>
                    <td>
                        <%= p.getCliente().getNombre() %>
                        <div class="small text-muted"><%= p.getCliente().getMail() %></div>
                    </td>
                    <td class="text-center"><%= p.getCantidadLibros() %></td>
                    <td class="text-end"><%= Formato.moneda(p.getTotal()) %></td>
                    <td><span class="estado <%= Formato.claseEstado(p.getEstado()) %>"><%= Formato.nombreEstado(p.getEstado()) %></span></td>
                    <td class="text-end">
                        <a class="btn btn-outline-dark btn-sm" href="<%= ctx %>/ventas?id=<%= p.getId() %>">Gestionar</a>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
    <% } %>
</div>

<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>