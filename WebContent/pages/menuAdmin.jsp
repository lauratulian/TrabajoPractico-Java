<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Pedido" %>
<%@ page import="logic.PedidoLogic" %>
<%@ page import="logic.ConsultaLogic" %>
<%
    String ctx = request.getContextPath();
    String activo = request.getParameter("activo");
    int pedidosPendientes = new PedidoLogic().getVentas(Pedido.PENDIENTE).size();
    int consultasPendientes = new ConsultaLogic().contarPendientes();
%>
<div class="admin">
    <nav class="admin-menu" aria-label="Administración">
        <div class="grupo">Ventas</div>
        <a href="<%= ctx %>/ventas" class="<%= "ventas".equals(activo) ? "activo" : "" %>">
            Pedidos <% if (pedidosPendientes > 0) { %><span class="num"><%= pedidosPendientes %></span><% } %>
        </a>
        <a href="<%= ctx %>/consultas" class="<%= "consultas".equals(activo) ? "activo" : "" %>">
            Consultas <% if (consultasPendientes > 0) { %><span class="num"><%= consultasPendientes %></span><% } %>
        </a>

        <div class="grupo">Catálogo</div>
        <a href="<%= ctx %>/libros" class="<%= "libros".equals(activo) ? "activo" : "" %>">Libros</a>
        <a href="<%= ctx %>/categorias" class="<%= "categorias".equals(activo) ? "activo" : "" %>">Categorías</a>
        <a href="<%= ctx %>/autores" class="<%= "autores".equals(activo) ? "activo" : "" %>">Autores</a>
        <a href="<%= ctx %>/editoriales" class="<%= "editoriales".equals(activo) ? "activo" : "" %>">Editoriales</a>

        <div class="grupo">Usuarios y locales</div>
        <a href="<%= ctx %>/clientes" class="<%= "clientes".equals(activo) ? "activo" : "" %>">Clientes</a>
        <a href="<%= ctx %>/roles" class="<%= "roles".equals(activo) ? "activo" : "" %>">Roles</a>
        <a href="<%= ctx %>/librerias" class="<%= "librerias".equals(activo) ? "activo" : "" %>">Locales</a>

        <a href="<%= ctx %>/controlador?menu=Principal" class="volver">Ver la tienda</a>
    </nav>
    <main class="admin-cont">
