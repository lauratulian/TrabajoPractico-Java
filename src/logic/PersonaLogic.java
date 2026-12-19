package logic;

import java.util.LinkedList;

import data.DataPersona;
import entities.Persona;
import util.HashContrasenia;

public class PersonaLogic {
	private DataPersona dataPersona = new DataPersona();

	public LinkedList<Persona> getAll() {
		return this.dataPersona.getAll();
	}

	public void add(Persona persona) {
		persona.setContrasenia(HashContrasenia.generar(persona.getContrasenia()));
		this.dataPersona.add(persona);
	}

	/** Baja lógica: deja de poder ingresar, pero sus pedidos se conservan. */
	public void darDeBaja(int idPersona) {
		this.dataPersona.cambiarActivo(idPersona, false);
	}

	public void reactivar(int idPersona) {
		this.dataPersona.cambiarActivo(idPersona, true);
	}

	public void update(Persona persona) {
		this.dataPersona.update(persona);
	}

	public Persona validate(String mail, String contrasenia) {
		Persona persona = dataPersona.getByMail(mail);
		if (persona == null || !HashContrasenia.verificar(contrasenia, persona.getContrasenia())) {
			return null;
		}
		if (HashContrasenia.necesitaActualizarse(persona.getContrasenia())) {
			dataPersona.actualizarContrasenia(persona.getId(), HashContrasenia.generar(contrasenia));
		}
		persona.setContrasenia(null);
		return persona;
	}

	public Persona getById(int id) {
		return dataPersona.getById(id);
	}

	/** true si otra persona (distinta de idExcluir) ya usa ese mail. En un alta, idExcluir es 0. */
	public boolean existeMail(String mail, int idExcluir) {
		for (Persona p : dataPersona.getAll()) {
			if (p.getId() != idExcluir && p.getMail() != null && p.getMail().equalsIgnoreCase(mail)) {
				return true;
			}
		}
		return false;
	}

	/** true si otra persona (distinta de idExcluir) ya usa ese DNI. */
	public boolean existeDni(String dni, int idExcluir) {
		for (Persona p : dataPersona.getAll()) {
			if (p.getId() != idExcluir && dni.equals(p.getDni())) {
				return true;
			}
		}
		return false;
	}
}