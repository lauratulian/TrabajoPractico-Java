<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Persona" %>
<%@ page import="filter.AccesoFilter" %>
<%@ page import="entities.ItemCarrito" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Html" %>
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
    <title>Trama · Librería</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="icon" type="image/svg+xml" href="<%= ctx %>/img/trama-icono.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Bricolage+Grotesque:opsz,wght@12..96,600;12..96,700;12..96,800&family=Figtree:wght@400;500;600&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="<%= ctx %>/css/trama.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100">

<nav class="navbar navbar-expand-lg barra-trama">
    <div class="container">
        <a class="navbar-brand" href="<%= ctx %>/controlador?menu=Principal">
            <img src="<%= ctx %>/img/trama-logo-claro.svg" alt="Trama">
        </a>

        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#menuPrincipal"
                aria-controls="menuPrincipal" aria-expanded="false" aria-label="Abrir menú">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="menuPrincipal">
            <ul class="navbar-nav me-auto ms-lg-4">
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/controlador?menu=Catalogo">Catálogo</a></li>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/controlador?menu=Local">Locales</a></li>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/contacto">Contacto</a></li>

                <% if (esCliente) { %>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/mis-pedidos">Mis compras</a></li>
                <% } %>

                <% if (esAdmin) { %>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/ventas">Administración</a></li>
                <% } %>
            </ul>

            <ul class="navbar-nav align-items-lg-center gap-lg-2">
                <% if (usuarioLogueado == null) { %>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/pages/Login.jsp">Ingresar</a></li>
                <% } else { %>
                <li class="nav-item"><span class="navbar-text saludo">Hola, <%= Html.escapar(usuarioLogueado.getNombre()) %></span></li>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/signin?accion=Salir">Salir</a></li>
                <% } %>
                <li class="nav-item">
                    <a class="btn btn-carrito" href="<%= ctx %>/carrito">
                        Carrito<span class="cantidad"><%= librosEnCarrito %></span>
                    </a>
                </li>
            </ul>
        </div>
    </div>
</nav>
