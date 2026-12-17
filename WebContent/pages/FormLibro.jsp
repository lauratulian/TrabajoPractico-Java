<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Libro" %>
<%@ page import="entities.Categoria" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="util.Formato" %>
<%@ page import="util.Html" %>
<%!
    private String v(Object valor) { return (valor == null) ? "" : valor.toString(); }
%>
<%
    Libro libro = (Libro) request.getAttribute("libro");
    if (libro == null) { libro = new Libro(); }
    boolean esAlta = libro.getId() == 0;

    LinkedList<Categoria> categorias = (LinkedList<Categoria>) request.getAttribute("categorias");
    int idCategoria = (libro.getCategoria() != null) ? libro.getCategoria().getId() : 0;
    String autor = (libro.getAutor() != null) ? libro.getAutor().getDescripcion() : null;
    String editorial = (libro.getEditorial() != null) ? libro.getEditorial().getDescripcion() : null;

    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="libros"/></jsp:include>

<div class="container my-4">
    <div class="row justify-content-center">
        <div class="col-lg-8">
            <div class="card shadow-sm">
                <div class="card-body p-4">
                    <h4 class="mb-4"><%= esAlta ? "Nuevo libro" : "Editar libro" %></h4>

                    <% if (error != null) { %>
                        <div class="alert alert-danger"><%= error %></div>
                    <% } %>

                    <form action="<%= ctx %>/libros" method="post" enctype="multipart/form-data">
                        <input type="hidden" name="accion" value="<%= esAlta ? "Agregar" : "Actualizar" %>">
                        <% if (!esAlta) { %>
                            <input type="hidden" name="id" value="<%= libro.getId() %>">
                        <% } %>

                        <h6 class="text-muted mb-3">Información general</h6>

                        <div class="mb-3">
                            <label class="form-label">Título *</label>
                            <input type="text" name="txtTitulo" value="<%= v(libro.getTitulo()) %>" class="form-control" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Descripción</label>
                            <textarea name="txtDescripcion" class="form-control" rows="3"><%= v(libro.getDescripcion()) %></textarea>
                        </div>

                        <div class="row">
                            <div class="col-md-4 mb-3">
                                <label class="form-label">ISBN</label>
                                <input type="text" name="txtIsbn" value="<%= v(libro.getIsbn()) %>" class="form-control">
                            </div>
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Idioma</label>
                                <input type="text" name="txtIdioma" value="<%= v(libro.getIdioma()) %>" class="form-control">
                            </div>
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Peso</label>
                                <input type="text" name="txtPeso" value="<%= v(libro.getPeso()) %>" class="form-control" placeholder="ej: 350g">
                            </div>
                        </div>

                        <h6 class="text-muted mt-3 mb-3">Clasificación</h6>

                        <div class="mb-3">
                            <label class="form-label">Categoría *</label>
                            <select name="txtCategoria" class="form-select" required>
                                <option value="" <%= idCategoria == 0 ? "selected" : "" %> disabled>Seleccionar categoría</option>
                                <% for (Categoria c : categorias) { %>
                                    <option value="<%= c.getId() %>" <%= c.getId() == idCategoria ? "selected" : "" %>>
                                        <%= c.getDescripcion() %>
                                    </option>
                                <% } %>
                            </select>
                        </div>

                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Autor *</label>
                                <input type="text" name="txtAutor" value="<%= v(autor) %>" class="form-control" required>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Editorial *</label>
                                <input type="text" name="txtEditorial" value="<%= v(editorial) %>" class="form-control" required>
                            </div>
                        </div>

                        <h6 class="text-muted mt-3 mb-3">Precio y stock</h6>

                        <div class="row">
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Precio *</label>
                                <input type="number" step="0.01" min="0" name="txtPrecio"
                                       value="<%= esAlta && libro.getPrecio() == 0 ? "" : libro.getPrecio() %>" class="form-control" required>
                            </div>
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Stock *</label>
                                <input type="number" min="0" name="txtStock"
                                       value="<%= esAlta && libro.getStock() == 0 ? "" : libro.getStock() %>" class="form-control" required>
                            </div>
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Cantidad de páginas</label>
                                <input type="number" min="1" name="txtCantidadPaginas"
                                       value="<%= libro.getCantidad_paginas() == 0 ? "" : libro.getCantidad_paginas() %>" class="form-control">
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Fecha de publicación</label>
                            <input type="date" name="txtFechaPublicacion" value="<%= v(libro.getFecha_publicacion()) %>" class="form-control">
                        </div>

                        <h6 class="text-muted mt-3 mb-3">Imagen del libro</h6>

                        <% if (libro.getImagen() != null) { %>
                            <div class="mb-2">
                                  <img src="<%= Formato.urlImagen(ctx, libro.getImagen()) %>" alt="Imagen actual" class="img-thumbnail" style="max-height: 150px;">
                                <div class="form-text">Si no elegís una imagen nueva, se mantiene la actual.</div>
                            </div>
                        <% } %>

                        <div class="mb-3">
                            <label class="form-label" for="imagen">Subir un archivo</label>
                            <input type="file" id="imagen" name="imagen" class="form-control" accept="image/*">
                        </div>
                        <div class="mb-4">
                            <label class="form-label" for="txtImagenUrl">o pegar el link de la tapa</label>
                            <input type="url" id="txtImagenUrl" name="txtImagenUrl" class="form-control" maxlength="255"
                                   placeholder="https://..."
                                   value="<%= (libro.getImagen() != null && libro.getImagen().startsWith("http")) ? Html.escapar(libro.getImagen()) : "" %>">
                            <div class="form-text">En Google Imágenes: clic derecho sobre la tapa → "Copiar dirección de imagen". Si subís un archivo, tiene prioridad sobre el link.</div>
                        </div>

                        <div class="d-flex justify-content-between">
                            <a href="<%= ctx %>/libros" class="btn btn-outline-secondary">Cancelar</a>
                            <button type="submit" class="btn btn-success">
                                <%= esAlta ? "Guardar libro" : "Guardar cambios" %>
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>