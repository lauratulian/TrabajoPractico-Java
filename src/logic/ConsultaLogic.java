package logic;

import java.util.LinkedList;
import java.util.regex.Pattern;

import data.DataConsulta;
import entities.Consulta;

public class ConsultaLogic {

	public static final String PENDIENTES = "pendientes";
	public static final String RESPONDIDAS = "respondidas";
	public static final String TODAS = "todas";

	private static final Pattern MAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	private DataConsulta dataConsulta = new DataConsulta();

	public LinkedList<Consulta> getAll(String filtro) {
		if (RESPONDIDAS.equals(filtro)) {
			return dataConsulta.getAll(true);
		}
		if (TODAS.equals(filtro)) {
			return dataConsulta.getAll(null);
		}
		return dataConsulta.getAll(false);
	}

	public int contarPendientes() {
		return dataConsulta.contarPendientes();
	}

	public String validar(Consulta c) {
		if (vacio(c.getNombre()) || vacio(c.getMail()) || vacio(c.getMensaje())) {
			return "Nombre, mail y mensaje son obligatorios.";
		}
		if (!MAIL.matcher(c.getMail()).matches()) {
			return "El mail no es válido.";
		}
		if (c.getNombre().length() > 100 || c.getMail().length() > 100) {
			return "El nombre y el mail no pueden superar los 100 caracteres.";
		}
		if (c.getAsunto() != null && c.getAsunto().length() > 150) {
			return "El asunto no puede superar los 150 caracteres.";
		}
		if (c.getMensaje().length() > 2000) {
			return "El mensaje no puede superar los 2000 caracteres.";
		}
		return null;
	}

	public void add(Consulta consulta) {
		dataConsulta.add(consulta);
	}

	public void marcarRespondida(int id, boolean respondida) {
		dataConsulta.marcarRespondida(id, respondida);
	}

	public void delete(int id) {
		dataConsulta.remove(id);
	}

	private boolean vacio(String valor) {
		return valor == null || valor.trim().isEmpty();
	}
}