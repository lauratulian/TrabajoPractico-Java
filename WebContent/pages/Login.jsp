<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
	 <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Bootstrap demo</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-T3c6CoIi6uLrA9TneNEoa7RxnatzjcDSCmG1MXxSR1GAsXEV/Dwwykc2MPK8M2HN" crossorigin="anonymous">
</head>
<body>
	<div class="container mt-4 col-lg-4">
		<div class="card col-sm-10">
			<div class= "card-body">
				<form class="form-sign" action="<%= request.getContextPath() %>/signin" method="post">
					<div class="form group text-center">
						<h3>Login</h3>
						<label>Bienvenido a Trama</label>
					</div>	
					<% if (request.getAttribute("error") != null) { %>
    				<div class="alert alert-danger py-2 mt-2"><%= request.getAttribute("error") %></div>
					<% } %>
						
					<div class="form group">
						<label>Mail:</label>
						<input type="text" name="txtmail" class="form-control">
					</div>
						<label>Password:</label>
						<input type="password" name="txtpass" class="form-control">
					<div class="form group">
					<input type="submit" name="accion" value="Ingresar" class="btn btn-primary">
					</div>
				</form>
			</div>
		</div>
	</div>
	 <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js" integrity="sha384-C6RzsynM9kWDrMNeT87bh95OGNyZPhcTNXj1NW7RuBCsyN/o0jlpcV8Qyq46cDfL" crossorigin="anonymous"></script>
  </body>
</body>
</html>