package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Formato {

	private static final Locale ARGENTINA = new Locale("es", "AR");
	private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	public static String moneda(double importe) {
		return "$ " + String.format(ARGENTINA, "%,.2f", importe);
	}

	public static String fecha(LocalDateTime fecha) {
		return (fecha == null) ? "-" : fecha.format(FECHA_HORA);
	}

	public static String colorEstado(String estado) {
		if (estado == null) {
			return "secondary";
		}
		switch (estado) {
			case "PENDIENTE": return "warning";
			case "ENVIADO": return "info";
			case "ENTREGADO": return "success";
			case "CANCELADO": return "secondary";
			default: return "secondary";
		}
	}

	public static String metodoPago(String metodo, String ultimosDigitos) {
		if ("TARJETA".equals(metodo)) {
			return "Tarjeta terminada en " + ultimosDigitos;
		}
		if ("TRANSFERENCIA".equals(metodo)) {
			return "Transferencia bancaria";
		}
		if ("EFECTIVO".equals(metodo)) {
			return "Efectivo al recibir";
		}
		return "-";
	}
	
	public static String claseEstado(String estado) {
		return (estado == null) ? "estado-cancelado" : "estado-" + estado.toLowerCase();
	}

	public static String nombreEstado(String estado) {
		if (estado == null || estado.isEmpty()) {
			return "-";
		}
		return estado.charAt(0) + estado.substring(1).toLowerCase();
	}
	
	public static String urlImagen(String ctx, String imagen) {
		if (imagen == null || imagen.isEmpty()) {
			return null;
		}
		if (imagen.startsWith("http://") || imagen.startsWith("https://")) {
			return imagen;
		}
		return ctx + "/" + imagen;
	}
}