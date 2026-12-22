<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Persona" %>
<%@ page import="util.Html" %>
<%!
    private String v(String valor) { return (valor == null) ? "" : Html.escapar(valor); }
%>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    Persona p = (Persona) request.getAttribute("persona");
    if (p == null) { p = new Persona(); }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Crear cuenta · Trama</title>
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
                <h1 class="mb-3">Tus libros favoritos en un solo lugar</h1>
                <p class="mb-0">Creá tu cuenta para comprar online, seguir tus envíos y retirar en el local.</p>
            </div>
            <span class="small d-none d-lg-block" style="color: rgba(255,255,255,.6)">Librería en Rosario</span>
        </div>

        <div class="col-lg-7 d-flex align-items-center justify-content-center py-5">
            <div style="width: 100%; max-width: 520px;">
                <h2 class="mb-1">Crear cuenta</h2>
                <p class="text-muted mb-4">¿Ya tenés cuenta? <a href="<%= ctx %>/pages/Login.jsp">Ingresá</a></p>

                <% if (error != null) { %>
                    <div class="alert alert-danger py-2"><%= Html.escapar(error) %></div>
                <% } %>

                <form action="<%= ctx %>/registro" method="post">
                    <div class="row g-3">
                        <div class="col-sm-7">
                            <label class="form-label" for="txtNombre">Nombre y apellido</label>
                            <input id="txtNombre" name="txtNombre" value="<%= v(p.getNombre()) %>"
                                   class="form-control form-control-lg" maxlength="100" autocomplete="name" required autofocus>
                        </div>
                        <div class="col-sm-5">
                            <label class="form-label" for="txtDni">DNI</label>
                            <input id="txtDni" name="txtDni" value="<%= v(p.getDni()) %>"
                                   class="form-control form-control-lg" inputmode="numeric" pattern="\d{7,8}"
                                   title="7 u 8 números, sin puntos" maxlength="8" required>
                        </div>
                        <div class="col-sm-7">
                            <label class="form-label" for="txtMail">Mail</label>
                            <input id="txtMail" name="txtMail" type="email" value="<%= v(p.getMail()) %>"
                                   class="form-control form-control-lg" maxlength="100" autocomplete="email" required>
                        </div>
                        <div class="col-sm-5">
                            <label class="form-label" for="txtTelefono">Teléfono <span class="text-muted fw-normal">(opcional)</span></label>
                            <input id="txtTelefono" name="txtTelefono" type="tel" value="<%= v(p.getTelefono()) %>"
                                   class="form-control form-control-lg" maxlength="30" autocomplete="tel">
                        </div>
                        <div class="col-12">
                            <label class="form-label" for="txtDireccion">Dirección de envío <span class="text-muted fw-normal">(opcional)</span></label>
                            <input id="txtDireccion" name="txtDireccion" value="<%= v(p.getDireccion()) %>"
                                   class="form-control form-control-lg" maxlength="150" autocomplete="street-address" placeholder="Calle 123, Rosario">
                            <div class="form-text">Si preferís, la cargás cuando hagas tu primera compra.</div>
                        </div>
                        <div class="col-sm-6">
                            <label class="form-label" for="txtPassword">Contraseña</label>
                            <input id="txtPassword" name="txtPassword" type="password" class="form-control form-control-lg"
                                   minlength="8" maxlength="64" autocomplete="new-password" required
                                   data-politica="requisitosContrasenia">
                            <ul id="requisitosContrasenia" class="requisitos">
                                <li data-regla="largo">Entre 8 y 64 caracteres</li>
                                <li data-regla="letra">Al menos una letra</li>
                                <li data-regla="numero">Al menos un número</li>
                            </ul>
                        </div>
                        <div class="col-sm-6">
                            <label class="form-label" for="txtRepetir">Repetí la contraseña</label>
                            <input id="txtRepetir" name="txtRepetir" type="password" class="form-control form-control-lg"
                                   maxlength="64" autocomplete="new-password" required>
                        </div>
                    </div>
                    <button type="submit" class="btn btn-primary btn-lg w-100 mt-4">Crear cuenta</button>
                </form>

                <a href="<%= ctx %>/controlador?menu=Principal" class="d-inline-block mt-4 small">Volver a la tienda</a>
            </div>
        </div>
    </div>
</div>
<script src="<%= ctx %>/js/contrasenia.js"></script>
<script>
    // Avisa enseguida si las dos contraseñas no coinciden (el servidor lo vuelve a controlar)
    (function () {
        var clave = document.getElementById('txtPassword');
        var repetir = document.getElementById('txtRepetir');
        function comparar() {
            repetir.setCustomValidity(repetir.value && repetir.value !== clave.value ? 'Las contraseñas no coinciden.' : '');
        }
        clave.addEventListener('input', comparar);
        repetir.addEventListener('input', comparar);
    })();
</script>
</body>
</html>