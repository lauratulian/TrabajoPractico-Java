package logic;

import java.util.LinkedList;

import data.DataPersona;
import entities.Persona;
import util.HashContrasenia;
import entities.Rol;

public class PersonaLogic {
	private DataPersona dataPersona = new DataPersona();
	/** Id del rol Cliente en la tabla rol. */
	private static final int ROL_CLIENTE = 2;

	public LinkedList<Persona> getAll() {
		return this.dataPersona.getAll();
	}

	public void add(Persona persona) {
		persona.setContrasenia(HashContrasenia.generar(persona.getContrasenia()));
		this.dataPersona.add(persona);
	}
	
	/**
	 * Registro desde la tienda: valida los datos y crea la cuenta siempre como Cliente.
	 * Devuelve null si se creó, o el mensaje para mostrarle a la persona si algo no está bien.
	 */
	public String registrarCliente(Persona p, String repeticion) {
		if (vacio(p.getNombre()) || vacio(p.getDni()) || vacio(p.getMail())) {
			return "Nombre, DNI y mail son obligatorios.";
		}
		if (!p.getMail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
			return "El mail no es válido.";
		}
		if (!p.getDni().matches("\\d{7,8}")) {
			return "El DNI tiene que tener 7 u 8 números, sin puntos.";
		}

		String errorContrasenia = PoliticaContrasenia.validar(p.getContrasenia());
		if (errorContrasenia != null) {
			return errorContrasenia;
		}
		if (!p.getContrasenia().equals(repeticion)) {
			return "Las contraseñas no coinciden.";
		}

		if (existeMail(p.getMail(), 0)) {
			return "Ya hay una cuenta con ese mail. Si es tuya, ingresá con tu contraseña.";
		}
		if (existeDni(p.getDni(), 0)) {
			return "Ya hay una cuenta con ese DNI.";
		}

		// Desde la tienda nadie puede crearse una cuenta de administrador
		p.getRoles().clear();
		Rol cliente = new Rol();
		cliente.setId(ROL_CLIENTE);
		p.addRol(cliente);

		add(p);
		return null;
	}

	private boolean vacio(String texto) {
		return texto == null || texto.isBlank();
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