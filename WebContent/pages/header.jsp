<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Persona" %>
<%@ page import="filter.AccesoFilter" %>
<%@ page import="entities.ItemCarrito" %>
<%@ page import="java.util.LinkedList" %>
<%
    String ctx = request.getContextPath();
    Persona usuarioLogueado = AccesoFilter.getUsuario(request);
    boolean esAdmin = AccesoFilter.tieneRol(usuarioLogueado, AccesoFilter.ROL_ADMIN);
    boolean esCliente = AccesoFilter.tieneRol(usuarioLogueado, AccesoFilter.ROL_CLIENTE);
    int librosEnCarrito = 0;
    LinkedList<ItemCarrito> carritoHeader = (LinkedList<ItemCarrito>) session.getAttribute("carrito");
    if (carritoHeader != null) {
        for (ItemCarrito i : carritoHeader) { librosEnCarrito += i.getCantidad(); }
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Trama Librería</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100">

<!-- TOPBAR -->
<div class="bg-dark text-light py-1">
    <div class="container d-flex justify-content-between small">
        <span>Bienvenido a Trama</span>
        <div>
            <% if (usuarioLogueado == null) { %>
                <a href="<%= ctx %>/pages/Login.jsp" class="text-light text-decoration-none">Ingresar</a>
            <% } else { %>
                <span class="me-3">Hola, <%= usuarioLogueado.getNombre() %></span>
                <a href="<%= ctx %>/signin?accion=Salir" class="text-light text-decoration-none">Salir</a>
            <% } %>
        </div>
    </div>
</div>

<!-- NAVBAR -->
<nav class="navbar navbar-expand-lg bg-info shadow-sm">
    <div class="container">
        <a class="navbar-brand fw-bold text-white" href="<%= ctx %>/controlador?menu=Principal">Trama</a>

        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#menuPrincipal">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="menuPrincipal">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item"><a class="nav-link text-white" href="<%= ctx %>/controlador?menu=Catalogo">Catálogo</a></li>
                <li class="nav-item"><a class="nav-link text-white" href="<%= ctx %>/controlador?menu=Local">Locales</a></li>
				<li class="nav-item"><a class="nav-link text-white" href="<%= ctx %>/contacto">Contacto</a></li>

                <% if (esCliente) { %>
                <li class="nav-item"><a class="nav-link text-white" href="<%= ctx %>/mis-pedidos">Mis compras</a></li>
                <% } %>

                <% if (esAdmin) { %>
                <li class="nav-item dropdown">
                    <a class="nav-link dropdown-toggle text-white" href="#" role="button" data-bs-toggle="dropdown">Administración</a>
                    <ul class="dropdown-menu dropdown-menu-end">
                        <li><a class="dropdown-item" href="<%= ctx %>/ventas">Ventas</a></li>
                        <li><hr class="dropdown-divider"></li>
                        <li><a class="dropdown-item" href="<%= ctx %>/clientes">Clientes</a></li>
                        <li><a class="dropdown-item" href="<%= ctx %>/libros">Libros</a></li>
                        <li><a class="dropdown-item" href="<%= ctx %>/categorias">Categorías</a></li>
                        <li><a class="dropdown-item" href="<%= ctx %>/autores">Autores</a></li>
                        <li><a class="dropdown-item" href="<%= ctx %>/editoriales">Editoriales</a></li>
                        <li><a class="dropdown-item" href="<%= ctx %>/roles">Roles</a></li>
                        <li><a class="dropdown-item" href="<%= ctx %>/librerias">Locales</a></li>
                        <li><hr class="dropdown-divider"></li>
                        <li><a class="dropdown-item" href="<%= ctx %>/consultas">Consultas</a></li>
                    </ul>
                </li>
                <% } %>
                <li class="nav-item">
                    <a class="nav-link text-white" href="<%= ctx %>/carrito">
                        Carrito <span class="badge bg-light text-dark"><%= librosEnCarrito %></span>
                    </a>
                </li>
            </ul>
        </div>
    </div>
</nav>