package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedList;

import entities.Consulta;

public class DataConsulta {

	public LinkedList<Consulta> getAll(Boolean respondida) {
		String sql = "SELECT * FROM consulta";
		if (respondida != null) {
			sql += " WHERE respondida = ?";
		}
		sql += " ORDER BY fecha DESC";

		PreparedStatement stmt = null;
		ResultSet rs = null;
		LinkedList<Consulta> consultas = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(sql);
			if (respondida != null) {
				stmt.setBoolean(1, respondida);
			}
			rs = stmt.executeQuery();
			while (rs.next()) {
				Consulta c = new Consulta();
				c.setId(rs.getInt("id_consulta"));
				c.setNombre(rs.getString("nombre"));
				c.setMail(rs.getString("mail"));
				c.setAsunto(rs.getString("asunto"));
				c.setMensaje(rs.getString("mensaje"));
				c.setFecha(rs.getObject("fecha", LocalDateTime.class));
				c.setRespondida(rs.getBoolean("respondida"));
				consultas.add(c);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataConsulta.getAll", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return consultas;
	}

	public int contarPendientes() {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT COUNT(*) FROM consulta WHERE respondida = FALSE");
			rs = stmt.executeQuery();
			return rs.next() ? rs.getInt(1) : 0;
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataConsulta.contarPendientes", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public void add(Consulta consulta) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"INSERT INTO consulta(nombre, mail, asunto, mensaje) VALUES(?, ?, ?, ?)");
			stmt.setString(1, consulta.getNombre());
			stmt.setString(2, consulta.getMail());
			stmt.setString(3, consulta.getAsunto());
			stmt.setString(4, consulta.getMensaje());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataConsulta.add", e);
		} finally {
			try {
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public void marcarRespondida(int id, boolean respondida) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"UPDATE consulta SET respondida = ? WHERE id_consulta = ?");
			stmt.setBoolean(1, respondida);
			stmt.setInt(2, id);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataConsulta.marcarRespondida", e);
		} finally {
			try {
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public void remove(int id) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"DELETE FROM consulta WHERE id_consulta = ?");
			stmt.setInt(1, id);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataConsulta.remove", e);
		} finally {
			try {
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
}