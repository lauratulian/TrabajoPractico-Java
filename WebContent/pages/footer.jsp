<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<footer class="pie-trama mt-auto">
    <div class="container py-5">
        <div class="row gy-4">
            <div class="col-md-5">
                <img src="<%= request.getContextPath() %>/img/trama-logo-claro.svg" alt="Trama" class="mb-3">
                <p class="mb-0 small">Librería en Rosario. Elegí online y recibí en tu casa, o pasá por el local.</p>
            </div>
            <div class="col-6 col-md-3 small">
                <p class="text-white fw-semibold mb-2">Comprar</p>
                <ul class="list-unstyled mb-0">
                    <li class="mb-1"><a href="<%= request.getContextPath() %>/controlador?menu=Catalogo">Catálogo</a></li>
                    <li class="mb-1"><a href="<%= request.getContextPath() %>/carrito">Carrito</a></li>
                    <li><a href="<%= request.getContextPath() %>/mis-pedidos">Mis compras</a></li>
                </ul>
            </div>
            <div class="col-6 col-md-4 small">
                <p class="text-white fw-semibold mb-2">Trama</p>
                <ul class="list-unstyled mb-0">
                    <li class="mb-1"><a href="<%= request.getContextPath() %>/controlador?menu=Local">Locales y horarios</a></li>
                    <li><a href="<%= request.getContextPath() %>/contacto">Contacto</a></li>
                </ul>
            </div>
        </div>
    </div>
    <div class="linea">
        <div class="container py-3 small">© 2026 Trama Librería · Trabajo práctico UTN FRRo</div>
    </div>
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>