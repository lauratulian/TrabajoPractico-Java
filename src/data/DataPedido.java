package data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedList;

import entities.Libro;
import entities.LibroPedido;
import entities.Pedido;
import entities.Persona;

public class DataPedido {

	private static final String SELECT_PEDIDO =
			"SELECT p.*, per.nombre, per.mail, "
			+ "(SELECT SUM(lp.cantidad) FROM libro_pedido lp WHERE lp.id_pedido = p.id_pedido) AS cantidad_libros "
			+ "FROM pedido p INNER JOIN persona per ON p.id_persona = per.id_persona ";

	public void registrar(Pedido pedido) throws StockInsuficienteException {
		Connection conn = null;
		PreparedStatement descontar = null;
		PreparedStatement insertarPedido = null;
		PreparedStatement insertarItem = null;
		ResultSet keys = null;
		try {
			conn = DbConnector.getInstancia().getConn();
			conn.setAutoCommit(false);

			descontar = conn.prepareStatement(
					"UPDATE libro SET stock = stock - ? WHERE id_libro = ? AND stock >= ? AND activo = TRUE");
			for (LibroPedido item : pedido.getItems()) {
				descontar.setInt(1, item.getCantidad());
				descontar.setInt(2, item.getLibro().getId());
				descontar.setInt(3, item.getCantidad());
				if (descontar.executeUpdate() == 0) {
					DbConnector.deshacer(conn);
					throw new StockInsuficienteException(item.getLibro().getTitulo());
				}
			}

			insertarPedido = conn.prepareStatement(
					"INSERT INTO pedido(id_persona, estado, direccion_envio, total, metodo_pago, ultimos_digitos, nro_operacion) "
					+ "VALUES(?, ?, ?, ?, ?, ?, ?)",
					PreparedStatement.RETURN_GENERATED_KEYS);
			insertarPedido.setInt(1, pedido.getCliente().getId());
			insertarPedido.setString(2, Pedido.PENDIENTE);
			insertarPedido.setString(3, pedido.getDireccionEnvio());
			insertarPedido.setDouble(4, pedido.getTotal());
			insertarPedido.setString(5, pedido.getMetodoPago());
			insertarPedido.setString(6, pedido.getUltimosDigitos());
			insertarPedido.setString(7, pedido.getNroOperacion());
			insertarPedido.executeUpdate();

			keys = insertarPedido.getGeneratedKeys();
			if (keys.next()) {
				pedido.setId(keys.getInt(1));
			}

			insertarItem = conn.prepareStatement(
					"INSERT INTO libro_pedido(id_pedido, id_libro, cantidad, precio_unitario) VALUES(?, ?, ?, ?)");
			for (LibroPedido item : pedido.getItems()) {
				insertarItem.setInt(1, pedido.getId());
				insertarItem.setInt(2, item.getLibro().getId());
				insertarItem.setInt(3, item.getCantidad());
				insertarItem.setDouble(4, item.getPrecioUnitario());
				insertarItem.addBatch();
			}
			insertarItem.executeBatch();

			conn.commit();
			pedido.setEstado(Pedido.PENDIENTE);
		} catch (SQLException e) {
			DbConnector.deshacer(conn);
			throw new DataAccessException("Error en DataPedido.registrar", e);
		} finally {
			try {
				if (keys != null) keys.close();
				if (descontar != null) descontar.close();
				if (insertarPedido != null) insertarPedido.close();
				if (insertarItem != null) insertarItem.close();
				if (conn != null) conn.setAutoCommit(true);
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public LinkedList<Pedido> getByCliente(int idPersona) {
		return listar(SELECT_PEDIDO + "WHERE p.id_persona = ? ORDER BY p.fecha_pedido DESC", idPersona, null);
	}

	public LinkedList<Pedido> getAll(String estado) {
		if (estado == null) {
			return listar(SELECT_PEDIDO + "ORDER BY p.fecha_pedido DESC", null, null);
		}
		return listar(SELECT_PEDIDO + "WHERE p.estado = ? ORDER BY p.fecha_pedido DESC", null, estado);
	}

	public Pedido getById(int idPedido) {
		LinkedList<Pedido> encontrados = listar(SELECT_PEDIDO + "WHERE p.id_pedido = ?", idPedido, null);
		if (encontrados.isEmpty()) {
			return null;
		}
		Pedido pedido = encontrados.getFirst();
		pedido.setItems(getItems(idPedido));
		return pedido;
	}

	public boolean cambiarEstado(int idPedido, String estadoActual, String estadoNuevo) {
		String sql = "UPDATE pedido SET estado = ?";
		if (Pedido.ENVIADO.equals(estadoNuevo)) {
			sql += ", fecha_envio = NOW()";
		} else if (Pedido.ENTREGADO.equals(estadoNuevo)) {
			sql += ", fecha_recepcion = NOW()";
		}
		sql += " WHERE id_pedido = ? AND estado = ?";

		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(sql);
			stmt.setString(1, estadoNuevo);
			stmt.setInt(2, idPedido);
			stmt.setString(3, estadoActual);
			return stmt.executeUpdate() == 1;
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataPedido.cambiarEstado", e);
		} finally {
			try {
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public boolean cancelar(int idPedido, String estadoActual) {
		Connection conn = null;
		PreparedStatement cambiar = null;
		PreparedStatement devolver = null;
		try {
			conn = DbConnector.getInstancia().getConn();
			conn.setAutoCommit(false);

			cambiar = conn.prepareStatement(
					"UPDATE pedido SET estado = ? WHERE id_pedido = ? AND estado = ?");
			cambiar.setString(1, Pedido.CANCELADO);
			cambiar.setInt(2, idPedido);
			cambiar.setString(3, estadoActual);
			if (cambiar.executeUpdate() == 0) {
				DbConnector.deshacer(conn);
				return false;
			}

			devolver = conn.prepareStatement(
					"UPDATE libro l INNER JOIN libro_pedido lp ON l.id_libro = lp.id_libro "
					+ "SET l.stock = l.stock + lp.cantidad WHERE lp.id_pedido = ?");
			devolver.setInt(1, idPedido);
			devolver.executeUpdate();

			conn.commit();
			return true;
		} catch (SQLException e) {
			DbConnector.deshacer(conn);
			throw new DataAccessException("Error en DataPedido.cancelar", e);
		} finally {
			try {
				if (cambiar != null) cambiar.close();
				if (devolver != null) devolver.close();
				if (conn != null) conn.setAutoCommit(true);
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	private LinkedList<Pedido> listar(String sql, Integer parametroEntero, String parametroTexto) {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		LinkedList<Pedido> pedidos = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(sql);
			if (parametroEntero != null) {
				stmt.setInt(1, parametroEntero);
			} else if (parametroTexto != null) {
				stmt.setString(1, parametroTexto);
			}
			rs = stmt.executeQuery();
			while (rs.next()) {
				Pedido p = new Pedido();
				p.setId(rs.getInt("id_pedido"));
				p.setFechaPedido(rs.getObject("fecha_pedido", LocalDateTime.class));
				p.setEstado(rs.getString("estado"));
				p.setDireccionEnvio(rs.getString("direccion_envio"));
				p.setTotal(rs.getDouble("total"));
				p.setFechaEnvio(rs.getObject("fecha_envio", LocalDateTime.class));
				p.setFechaRecepcion(rs.getObject("fecha_recepcion", LocalDateTime.class));
				p.setMetodoPago(rs.getString("metodo_pago"));
				p.setUltimosDigitos(rs.getString("ultimos_digitos"));
				p.setNroOperacion(rs.getString("nro_operacion"));
				p.setCantidadLibros(rs.getInt("cantidad_libros"));

				Persona cliente = new Persona();
				cliente.setId(rs.getInt("id_persona"));
				cliente.setNombre(rs.getString("nombre"));
				cliente.setMail(rs.getString("mail"));
				p.setCliente(cliente);

				pedidos.add(p);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataPedido.listar", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return pedidos;
	}

	private LinkedList<LibroPedido> getItems(int idPedido) {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		LinkedList<LibroPedido> items = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT lp.*, l.titulo, l.imagen FROM libro_pedido lp "
					+ "INNER JOIN libro l ON lp.id_libro = l.id_libro WHERE lp.id_pedido = ? ORDER BY l.titulo");
			stmt.setInt(1, idPedido);
			rs = stmt.executeQuery();
			while (rs.next()) {
				Libro libro = new Libro();
				libro.setId(rs.getInt("id_libro"));
				libro.setTitulo(rs.getString("titulo"));
				libro.setImagen(rs.getString("imagen"));

				LibroPedido item = new LibroPedido();
				item.setLibro(libro);
				item.setCantidad(rs.getInt("cantidad"));
				item.setPrecioUnitario(rs.getDouble("precio_unitario"));
				items.add(item);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataPedido.getItems", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return items;
	}
}