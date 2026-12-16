<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Categoria" %>
<%@ page import="entities.Autor" %>
<%@ page import="entities.Editorial" %>
<%@ page import="java.util.LinkedList" %>
<%
    LinkedList<Categoria> categorias = (LinkedList<Categoria>) request.getAttribute("categorias");
    LinkedList<Autor> autores = (LinkedList<Autor>) request.getAttribute("autores");
    LinkedList<Editorial> editoriales = (LinkedList<Editorial>) request.getAttribute("editoriales");
    String url = request.getContextPath() + "/controlador?menu=Catalogo";
%>
<jsp:include page="header.jsp"/>

<div class="container my-4">
    <h3 class="mb-4">Catálogo</h3>

    <div class="row g-4">
        <div class="col-md-4">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold">Por categoría</div>
                <div class="list-group list-group-flush">
                    <% for (Categoria c : categorias) { %>
                        <a class="list-group-item list-group-item-action"
                           href="<%= url %>&tipo=categoria&id=<%= c.getId() %>"><%= c.getDescripcion() %></a>
                    <% } %>
                </div>
            </div>
        </div>

        <div class="col-md-4">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold">Por autor</div>
                <div class="list-group list-group-flush">
                    <% for (Autor a : autores) { %>
                        <a class="list-group-item list-group-item-action"
                           href="<%= url %>&tipo=autor&id=<%= a.getId() %>"><%= a.getDescripcion() %></a>
                    <% } %>
                </div>
            </div>
        </div>

        <div class="col-md-4">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold">Por editorial</div>
                <div class="list-group list-group-flush">
                    <% for (Editorial e : editoriales) { %>
                        <a class="list-group-item list-group-item-action"
                           href="<%= url %>&tipo=editorial&id=<%= e.getId() %>"><%= e.getDescripcion() %></a>
                    <% } %>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="footer.jsp"/>