package logic;

import java.util.LinkedList;

import data.DataLibreria;
import entities.Libreria;

public class LibreriaLogic {

	private DataLibreria dataLibreria = new DataLibreria();

	public LinkedList<Libreria> getAll() {
		return this.dataLibreria.getAll();
	}

	public Libreria getById(int id) {
		return this.dataLibreria.getById(id);
	}

	public void add(Libreria libreria) {
		this.dataLibreria.add(libreria);
	}

	public void update(Libreria libreria) {
		this.dataLibreria.update(libreria);
	}

	public boolean delete(Libreria libreria) {
		return this.dataLibreria.remove(libreria);
	}

	public String validar(Libreria libreria) {
		if (vacio(libreria.getNombre()) || vacio(libreria.getDireccion())) {
			return "El nombre y la dirección son obligatorios.";
		}
		if (!vacio(libreria.getMail()) && !libreria.getMail().contains("@")) {
			return "El mail no es válido.";
		}
		return null;
	}

	private boolean vacio(String valor) {
		return valor == null || valor.trim().isEmpty();
	}
}