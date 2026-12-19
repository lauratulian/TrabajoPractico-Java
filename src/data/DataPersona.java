package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

import entities.Persona;

public class DataPersona {
	
	public LinkedList<Persona> getAll(){
		DataRol dr=new DataRol();
		Statement stmt=null;
		ResultSet rs=null;
		LinkedList<Persona> personas= new LinkedList<>();
		
		try {
			stmt= DbConnector.getInstancia().getConn().createStatement();
			rs= stmt.executeQuery("SELECT id_persona, dni, nombre, mail, telefono, direccion, adicional, activo FROM persona ORDER BY activo DESC, nombre");
			if(rs!=null) {
				while(rs.next()) {
					Persona persona=new Persona();
					persona.setId(rs.getInt("id_persona"));
					persona.setDni(rs.getString("dni"));
					persona.setNombre(rs.getString("nombre"));
					persona.setMail(rs.getString("mail"));
					persona.setTelefono(rs.getString("telefono"));
					persona.setDireccion(rs.getString("direccion"));
					persona.setAdicional(rs.getString("adicional"));
					persona.setActivo(rs.getBoolean("activo"));
					
					dr.setRoles(persona);
					
					personas.add(persona);
				}
			}
			
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataPersona.getAll", e);
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		
		return personas;
	}
	
	
	public Persona getByMail(String mail) {
		DataRol dr = new DataRol();
		Persona persona = null;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT id_persona, dni, nombre, mail, contrasenia, telefono, direccion, adicional, activo FROM persona WHERE mail = ?");
			stmt.setString(1, mail);
			rs = stmt.executeQuery();
			if (rs.next()) {
				persona = new Persona();
				persona.setId(rs.getInt("id_persona"));
				persona.setDni(rs.getString("dni"));
				persona.setNombre(rs.getString("nombre"));
				persona.setMail(rs.getString("mail"));
				persona.setContrasenia(rs.getString("contrasenia"));
				persona.setTelefono(rs.getString("telefono"));
				persona.setDireccion(rs.getString("direccion"));
				persona.setAdicional(rs.getString("adicional"));
				persona.setActivo(rs.getBoolean("activo"));
				dr.setRoles(persona);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataPersona.getByMail", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return persona;
	}

	public void actualizarContrasenia(int idPersona, String hash) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"UPDATE persona SET contrasenia = ? WHERE id_persona = ?");
			stmt.setString(1, hash);
			stmt.setInt(2, idPersona);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataPersona.actualizarContrasenia", e);
		} finally {
			try {
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	
	public Persona getById(int id) {
		DataRol dr=new DataRol();
		Persona persona= null;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT id_persona, dni, nombre, mail, telefono, direccion, adicional, activo FROM persona WHERE id_persona=?"
					);
			stmt.setInt(1, id);
			rs=stmt.executeQuery();
			if(rs!=null && rs.next()) {
				persona=new Persona();
				persona.setId(rs.getInt("id_persona"));
				persona.setDni(rs.getString("dni"));
				persona.setNombre(rs.getString("nombre"));
				persona.setMail(rs.getString("mail"));
				persona.setTelefono(rs.getString("telefono"));
				persona.setDireccion(rs.getString("direccion"));
				persona.setAdicional(rs.getString("adicional"));
				persona.setActivo(rs.getBoolean("activo"));
				dr.setRoles(persona);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataPersona.getById", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		return persona;
	}
	
	public void add(Persona p) {
		PreparedStatement stmt= null;
		ResultSet keyResultSet=null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"INSERT into persona(dni, nombre, mail, contrasenia,  telefono, direccion, adicional) values(?,?,?,?,?,?,?)",
							PreparedStatement.RETURN_GENERATED_KEYS
							);
			stmt.setString(1, p.getDni());
			stmt.setString(2, p.getNombre());
			stmt.setString(3, p.getMail());
			stmt.setString(4, p.getContrasenia());
			stmt.setString(5, p.getTelefono());
			stmt.setString(6, p.getDireccion());
			stmt.setString(7, p.getAdicional());
			stmt.executeUpdate();
			
			keyResultSet=stmt.getGeneratedKeys();
            if(keyResultSet!=null && keyResultSet.next()){
                p.setId(keyResultSet.getInt(1));
            }
            
            DataRol dr = new DataRol();
            dr.setRolesDePersona(p);

			
		}  catch (SQLException e) {
            throw new DataAccessException("Error en DataPersona.add", e);
		} finally {
            try {
                if(keyResultSet!=null)keyResultSet.close();
                if(stmt!=null)stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
            	e.printStackTrace();
            }
		}
	}
	
	public void update(Persona p) {
		PreparedStatement stmt= null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"UPDATE persona set dni = ?, nombre = ?, mail = ?, telefono = ?, direccion = ?, adicional = ? WHERE id_persona=?");
			
			stmt.setString(1, p.getDni());
			stmt.setString(2, p.getNombre());
			stmt.setString(3, p.getMail());
			stmt.setString(4, p.getTelefono());
			stmt.setString(5, p.getDireccion());
			stmt.setString(6, p.getAdicional());
			stmt.setInt(7, p.getId());
			
			stmt.executeUpdate();
		} catch (SQLException e) {
            throw new DataAccessException("Error en DataPersona.update", e);
		} finally {
            try {
                if(stmt!=null)stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
            	e.printStackTrace();
            }
		}
	}

	
	/**
	 * Baja lógica: la persona no se borra, se marca como inactiva.
	 * Así se conservan sus pedidos y se puede reactivar.
	 */
	public void cambiarActivo(int idPersona, boolean activo) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"UPDATE persona SET activo = ? WHERE id_persona = ?");
			stmt.setBoolean(1, activo);
			stmt.setInt(2, idPersona);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataPersona.cambiarActivo", e);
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
