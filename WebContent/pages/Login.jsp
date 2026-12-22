<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="util.Html" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String mail = request.getParameter("txtmail");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ingresar · Trama</title>
    <link rel="icon" type="image/svg+xml" href="<%= ctx %>/img/trama-icono.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Bricolage+Grotesque:opsz,wght@12..96,600;12..96,700;12..96,800&family=Figtree:wght@400;500;600&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="<%= ctx %>/css/trama.css" rel="stylesheet">
</head>
<body>
<div class="container-fluid">
    <div class="row min-vh-100">
        <div class="col-lg-5 portada d-flex flex-column justify-content-between p-4 p-lg-5">
            <a href="<%= ctx %>/controlador?menu=Principal">
                <img src="<%= ctx %>/img/trama-logo-claro.svg" alt="Trama" height="38">
            </a>
            <div class="d-none d-lg-block">
                <h1 class="mb-3">Seguí tus pedidos desde un solo lugar</h1>
                <p class="mb-0">Entrá con tu mail para comprar y ver el estado de tus envíos.</p>
            </div>
            <span class="small d-none d-lg-block" style="color: rgba(255,255,255,.6)">Librería en Rosario</span>
        </div>

        <div class="col-lg-7 d-flex align-items-center justify-content-center py-5">
            <div style="width: 100%; max-width: 380px;">
                <h2 class="mb-1">Ingresar</h2>
                	<p class="text-muted mb-4">¿No tenés cuenta? <a href="<%= ctx %>/registro">Creá una</a></p>
                <% if (error != null) { %>
                    <div class="alert alert-danger py-2"><%= Html.escapar(error) %></div>
                <% } %>

                <form action="<%= ctx %>/signin" method="post">
                    <div class="mb-3">
                        <label for="txtmail" class="form-label">Mail</label>
                        <input type="email" id="txtmail" name="txtmail" value="<%= Html.escapar(mail) %>"
                               class="form-control form-control-lg" autocomplete="email" required autofocus>
                    </div>
                    <div class="mb-4">
                        <label for="txtpass" class="form-label">Contraseña</label>
                        <input type="password" id="txtpass" name="txtpass"
                               class="form-control form-control-lg" autocomplete="current-password" required>
                    </div>
                    <button type="submit" name="accion" value="Ingresar" class="btn btn-primary btn-lg w-100">Ingresar</button>
                </form>

                <a href="<%= ctx %>/controlador?menu=Principal" class="d-inline-block mt-4 small">Volver a la tienda</a>
            </div>
        </div>
    </div>
</div>
</body>
</html>