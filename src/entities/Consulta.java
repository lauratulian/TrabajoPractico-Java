package entities;

import java.time.LocalDateTime;

public class Consulta {
	private int id;
	private String nombre;
	private String mail;
	private String asunto;
	private String mensaje;
	private LocalDateTime fecha;
	private boolean respondida;

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getMail() {
		return mail;
	}
	public void setMail(String mail) {
		this.mail = mail;
	}
	public String getAsunto() {
		return asunto;
	}
	public void setAsunto(String asunto) {
		this.asunto = asunto;
	}
	public String getMensaje() {
		return mensaje;
	}
	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}
	public LocalDateTime getFecha() {
		return fecha;
	}
	public void setFecha(LocalDateTime fecha) {
		this.fecha = fecha;
	}
	public boolean isRespondida() {
		return respondida;
	}
	public void setRespondida(boolean respondida) {
		this.respondida = respondida;
	}
}