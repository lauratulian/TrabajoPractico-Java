package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.LinkedList;

import entities.Libreria;

public class DataLibreria {

	public LinkedList<Libreria> getAll() {
		Statement stmt = null;
		ResultSet rs = null;
		LinkedList<Libreria> librerias = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery("SELECT * FROM libreria ORDER BY nombre");
			while (rs.next()) {
				librerias.add(armar(rs));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataLibreria.getAll", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return librerias;
	}

	public Libreria getById(int id) {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		Libreria libreria = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM libreria WHERE id_libreria = ?");
			stmt.setInt(1, id);
			rs = stmt.executeQuery();
			if (rs.next()) {
				libreria = armar(rs);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataLibreria.getById", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return libreria;
	}

	public void add(Libreria libreria) {
		PreparedStatement stmt = null;
		ResultSet keys = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"INSERT INTO libreria(nombre, contacto, direccion, mail) VALUES(?, ?, ?, ?)",
					PreparedStatement.RETURN_GENERATED_KEYS);
			stmt.setString(1, libreria.getNombre());
			stmt.setString(2, libreria.getContacto());
			stmt.setString(3, libreria.getDireccion());
			stmt.setString(4, libreria.getMail());
			stmt.executeUpdate();
			keys = stmt.getGeneratedKeys();
			if (keys.next()) {
				libreria.setId(keys.getInt(1));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataLibreria.add", e);
		} finally {
			try {
				if (keys != null) keys.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public void update(Libreria libreria) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"UPDATE libreria SET nombre = ?, contacto = ?, direccion = ?, mail = ? WHERE id_libreria = ?");
			stmt.setString(1, libreria.getNombre());
			stmt.setString(2, libreria.getContacto());
			stmt.setString(3, libreria.getDireccion());
			stmt.setString(4, libreria.getMail());
			stmt.setInt(5, libreria.getId());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataLibreria.update", e);
		} finally {
			try {
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public boolean remove(Libreria libreria) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"DELETE FROM libreria WHERE id_libreria = ?");
			stmt.setInt(1, libreria.getId());
			stmt.executeUpdate();
			return true;
		} catch (SQLIntegrityConstraintViolationException e) {
			return false;
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataLibreria.remove", e);
		} finally {
			try {
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	private Libreria armar(ResultSet rs) throws SQLException {
		Libreria libreria = new Libreria();
		libreria.setId(rs.getInt("id_libreria"));
		libreria.setNombre(rs.getString("nombre"));
		libreria.setContacto(rs.getString("contacto"));
		libreria.setDireccion(rs.getString("direccion"));
		libreria.setMail(rs.getString("mail"));
		return libreria;
	}
}