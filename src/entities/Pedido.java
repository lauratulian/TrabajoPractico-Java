package entities;

import java.time.LocalDateTime;
import java.util.LinkedList;

public class Pedido {

	public static final String PENDIENTE = "PENDIENTE";
	public static final String ENVIADO = "ENVIADO";
	public static final String ENTREGADO = "ENTREGADO";
	public static final String CANCELADO = "CANCELADO";

	private int id;
	private Persona cliente;
	private LocalDateTime fechaPedido;
	private String estado;
	private String direccionEnvio;
	private double total;
	private LocalDateTime fechaEnvio;
	private LocalDateTime fechaRecepcion;
	private String metodoPago;
	private String ultimosDigitos;
	private String nroOperacion;
	private int cantidadLibros;
	private LinkedList<LibroPedido> items = new LinkedList<>();

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public Persona getCliente() {
		return cliente;
	}
	public void setCliente(Persona cliente) {
		this.cliente = cliente;
	}
	public LocalDateTime getFechaPedido() {
		return fechaPedido;
	}
	public void setFechaPedido(LocalDateTime fechaPedido) {
		this.fechaPedido = fechaPedido;
	}
	public String getEstado() {
		return estado;
	}
	public void setEstado(String estado) {
		this.estado = estado;
	}
	public String getDireccionEnvio() {
		return direccionEnvio;
	}
	public void setDireccionEnvio(String direccionEnvio) {
		this.direccionEnvio = direccionEnvio;
	}
	public double getTotal() {
		return total;
	}
	public void setTotal(double total) {
		this.total = total;
	}
	public LocalDateTime getFechaEnvio() {
		return fechaEnvio;
	}
	public void setFechaEnvio(LocalDateTime fechaEnvio) {
		this.fechaEnvio = fechaEnvio;
	}
	public LocalDateTime getFechaRecepcion() {
		return fechaRecepcion;
	}
	public void setFechaRecepcion(LocalDateTime fechaRecepcion) {
		this.fechaRecepcion = fechaRecepcion;
	}
	public String getMetodoPago() {
		return metodoPago;
	}
	public void setMetodoPago(String metodoPago) {
		this.metodoPago = metodoPago;
	}
	public String getUltimosDigitos() {
		return ultimosDigitos;
	}
	public void setUltimosDigitos(String ultimosDigitos) {
		this.ultimosDigitos = ultimosDigitos;
	}
	public String getNroOperacion() {
		return nroOperacion;
	}
	public void setNroOperacion(String nroOperacion) {
		this.nroOperacion = nroOperacion;
	}
	public int getCantidadLibros() {
		return cantidadLibros;
	}
	public void setCantidadLibros(int cantidadLibros) {
		this.cantidadLibros = cantidadLibros;
	}
	public LinkedList<LibroPedido> getItems() {
		return items;
	}
	public void setItems(LinkedList<LibroPedido> items) {
		this.items = items;
	}
}