package logic;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedList;

import data.DataPersona;
import entities.Persona;

public class PersonaLogic {
	private DataPersona dataPersona=new DataPersona();
	
    public LinkedList<Persona> getAll()
    {
        return this.dataPersona.getAll();
    }
    
	public void add(Persona persona) {
		String passHash = convertirSHA256(persona.getContrasenia());
	    persona.setContrasenia(passHash);
	    
		this.dataPersona.add(persona);
	}
	
	public boolean delete(Persona persona)
    {
       return this.dataPersona.remove(persona);
    }
	
	public String convertirSHA256(String password) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder();
			for (byte b : hash) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("El algoritmo SHA-256 no está disponible", e);
		}
	}
	
	public void update(Persona persona) 
	{
		this.dataPersona.update(persona);
	}
	
	public Persona validate(Persona persona) {

	    String passHash = convertirSHA256(persona.getContrasenia());
	    persona.setContrasenia(passHash);

	    Persona per = dataPersona.getByUser(persona);

	    if (per != null && per.getId() != 0) {
	        return per;
	    } else {
	        return null;
	    }
	}
	
	public Persona getById(int id) 
	{
		return dataPersona.getById(id);
	}
	
	public boolean existeMail(String mail, int idExcluir) {
		for (Persona p : dataPersona.getAll()) {
			if (p.getId() != idExcluir && p.getMail() != null && p.getMail().equalsIgnoreCase(mail)) {
				return true;
			}
		}
		return false;
	}

	public boolean existeDni(String dni, int idExcluir) {
		for (Persona p : dataPersona.getAll()) {
			if (p.getId() != idExcluir && dni.equals(p.getDni())) {
				return true;
			}
		}
		return false;
	}
}

