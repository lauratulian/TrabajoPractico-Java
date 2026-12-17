<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.ItemCarrito" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Formato" %>
<%@ page import="util.Html" %>
<%
    LinkedList<ItemCarrito> carrito = (LinkedList<ItemCarrito>) request.getAttribute("carrito");
    double total = (Double) request.getAttribute("total");
    String direccion = (String) request.getAttribute("direccion");
    String metodo = (String) request.getAttribute("metodoPago");
    if (metodo == null) { metodo = "TARJETA"; }
    String error = (String) request.getAttribute("error");
    String aviso = (String) request.getAttribute("aviso");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>

<div class="container my-4">
    <h3 class="mb-3">Confirmar compra</h3>

    <% if (aviso != null) { %>
        <div class="alert alert-warning"><%= aviso %></div>
    <% } %>
    <% if (error != null) { %>
        <div class="alert alert-danger"><%= error %></div>
    <% } %>

    <form action="<%= ctx %>/compra" method="post" autocomplete="off">
        <div class="row g-4">
            <div class="col-lg-7">

                <div class="card shadow-sm mb-4">
                    <div class="card-body">
                        <h5 class="card-title">1. Envío</h5>
                        <label class="form-label">Dirección de envío *</label>
                        <input type="text" name="txtDireccion" value="<%= Html.escapar(direccion) %>"
                               class="form-control" maxlength="150" required>
                    </div>
                </div>

                <div class="card shadow-sm">
                    <div class="card-body">
                        <h5 class="card-title">2. Pago</h5>

                        <div class="alert alert-secondary small py-2">
                            <strong>Pago simulado · entorno de prueba.</strong> No se realiza ningún cobro real:
                            no ingreses los datos de una tarjeta verdadera.
                        </div>

                        <div class="form-check">
                            <input class="form-check-input" type="radio" name="metodoPago" id="pagoTarjeta"
                                   value="TARJETA" <%= "TARJETA".equals(metodo) ? "checked" : "" %>>
                            <label class="form-check-label" for="pagoTarjeta">Tarjeta de crédito o débito</label>
                        </div>
                        <div class="form-check">
                            <input class="form-check-input" type="radio" name="metodoPago" id="pagoTransferencia"
                                   value="TRANSFERENCIA" <%= "TRANSFERENCIA".equals(metodo) ? "checked" : "" %>>
                            <label class="form-check-label" for="pagoTransferencia">Transferencia bancaria</label>
                        </div>
                        <div class="form-check mb-3">
                            <input class="form-check-input" type="radio" name="metodoPago" id="pagoEfectivo"
                                   value="EFECTIVO" <%= "EFECTIVO".equals(metodo) ? "checked" : "" %>>
                            <label class="form-check-label" for="pagoEfectivo">Efectivo al recibir</label>
                        </div>

                        <div id="datosTarjeta" class="border rounded p-3 bg-light">
                            <div class="mb-3">
                                <label class="form-label">Número de tarjeta</label>
                                <input type="text" name="txtTarjeta" class="form-control" inputmode="numeric"
                                       maxlength="19" placeholder="4111 1111 1111 1111">
                            </div>
                            <div class="row">
                                <div class="col-6">
                                    <label class="form-label">Vencimiento</label>
                                    <input type="month" name="txtVencimiento" class="form-control">
                                </div>
                                <div class="col-6">
                                    <label class="form-label">Código de seguridad</label>
                                    <input type="password" name="txtCodigo" class="form-control" inputmode="numeric"
                                           maxlength="3" placeholder="123">
                                </div>
                            </div>
                            <p class="small text-muted mt-3 mb-0">
                                Tarjetas de prueba: <code>4111 1111 1111 1111</code> (aprobada) ·
                                <code>4000 0000 0000 0002</code> (rechazada).
                            </p>
                        </div>
                    </div>
                </div>
            </div>

            <div class="col-lg-5">
                <div class="card shadow-sm">
                    <div class="card-body">
                        <h5 class="card-title">Tu pedido</h5>
                        <ul class="list-group list-group-flush mb-3">
                            <% for (ItemCarrito item : carrito) { %>
                                <li class="list-group-item d-flex justify-content-between px-0">
                                    <span><%= item.getCantidad() %> × <%= item.getLibro().getTitulo() %></span>
                                    <span><%= Formato.moneda(item.getSubtotal()) %></span>
                                </li>
                            <% } %>
                        </ul>
                        <div class="d-flex justify-content-between fs-5 fw-bold mb-3">
                            <span>Total</span><span><%= Formato.moneda(total) %></span>
                        </div>
                        <button type="submit" class="btn btn-success w-100">Pagar y confirmar</button>
                        <a href="<%= ctx %>/carrito" class="btn btn-link w-100 mt-1">Volver al carrito</a>
                    </div>
                </div>
            </div>
        </div>
    </form>
</div>

<script>
    function mostrarDatosTarjeta() {
        var tarjeta = document.getElementById('pagoTarjeta').checked;
        document.getElementById('datosTarjeta').style.display = tarjeta ? 'block' : 'none';
    }
    document.querySelectorAll('input[name="metodoPago"]').forEach(function (radio) {
        radio.addEventListener('change', mostrarDatosTarjeta);
    });
    mostrarDatosTarjeta();
</script>

<jsp:include page="footer.jsp"/>