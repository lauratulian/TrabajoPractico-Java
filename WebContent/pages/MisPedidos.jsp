<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Pedido" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Formato" %>
<%
    LinkedList<Pedido> pedidos = (LinkedList<Pedido>) request.getAttribute("pedidos");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>

<div class="container my-4">
    <h3 class="mb-3">Mis compras</h3>

    <jsp:include page="mensaje.jsp"/>

    <% if (pedidos.isEmpty()) { %>
        <div class="alert alert-light border">
            Todavía no hiciste ninguna compra.
            <a href="<%= ctx %>/controlador?menu=Catalogo">Ver el catálogo</a>
        </div>
    <% } else { %>
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead class="table-light">
                <tr>
                    <th>Pedido</th>
                    <th>Fecha</th>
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
                    <td class="text-center"><%= p.getCantidadLibros() %></td>
                    <td class="text-end"><%= Formato.moneda(p.getTotal()) %></td>
					<td><span class="estado <%= Formato.claseEstado(p.getEstado()) %>"><%= Formato.nombreEstado(p.getEstado()) %></span></td>
                    <td class="text-end">
                        <a class="btn btn-outline-dark btn-sm" href="<%= ctx %>/mis-pedidos?id=<%= p.getId() %>">Ver detalle</a>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
    <% } %>
</div>

<jsp:include page="footer.jsp"/>