package logic;

import java.util.LinkedList;

import data.DataRol;
import entities.Persona;
import entities.Rol;

public class RolLogic {

	public static final int ROL_ADMIN = 1;
	public static final int ROL_CLIENTE = 2;

	private DataRol dataRol = new DataRol();

	public LinkedList<Rol> getAll() {
		return this.dataRol.getAll();
	}

	public Rol getById(int id) {
		Rol r = new Rol();
		r.setId(id);
		return this.dataRol.getById(r);
	}

	public void add(Rol rol) {
		this.dataRol.add(rol);
	}

	public void update(Rol rol) {
		this.dataRol.update(rol);
	}

	public boolean esRolDelSistema(int id) {
		return id == ROL_ADMIN || id == ROL_CLIENTE;
	}

	public boolean delete(Rol rol) {
		if (esRolDelSistema(rol.getId())) {
			return false;
		}
		return this.dataRol.remove(rol);
	}

	public boolean existeDescripcion(String descripcion, int idExcluir) {
		Rol buscado = new Rol();
		buscado.setDescripcion(descripcion);
		Rol encontrado = this.dataRol.getByDesc(buscado);
		return encontrado != null && encontrado.getId() != idExcluir;
	}

	public boolean actualizarRolesDePersona(Persona persona) {
		return this.dataRol.actualizarRolesDePersona(persona);
	}
}