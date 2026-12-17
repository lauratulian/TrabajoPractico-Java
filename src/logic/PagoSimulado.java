package logic;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ThreadLocalRandom;

import entities.Pedido;

public class PagoSimulado {

	public static final String TARJETA = "TARJETA";
	public static final String TRANSFERENCIA = "TRANSFERENCIA";
	public static final String EFECTIVO = "EFECTIVO";

	public void procesar(Pedido pedido, String metodo, String numeroTarjeta, String vencimiento, String codigo)
			throws CompraException {

		if (TARJETA.equals(metodo)) {
			String numero = (numeroTarjeta == null) ? "" : numeroTarjeta.replaceAll("[\\s-]", "");

			if (!numero.matches("\\d{16}") || !pasaLuhn(numero)) {
				throw new CompraException("El número de tarjeta no es válido.");
			}
			if (!vencimientoValido(vencimiento)) {
				throw new CompraException("La tarjeta está vencida o la fecha de vencimiento no es válida.");
			}
			if (codigo == null || !codigo.matches("\\d{3}")) {
				throw new CompraException("El código de seguridad tiene que tener 3 dígitos.");
			}
			if (numero.endsWith("0002")) {
				throw new CompraException("El pago fue rechazado por la entidad emisora. Probá con otra tarjeta.");
			}
			pedido.setUltimosDigitos(numero.substring(12));

		} else if (!TRANSFERENCIA.equals(metodo) && !EFECTIVO.equals(metodo)) {
			throw new CompraException("Elegí un medio de pago.");
		}

		pedido.setMetodoPago(metodo);
		pedido.setNroOperacion(generarNroOperacion());
	}

	private boolean pasaLuhn(String numero) {
		int suma = 0;
		boolean duplicar = false;
		for (int i = numero.length() - 1; i >= 0; i--) {
			int digito = numero.charAt(i) - '0';
			if (duplicar) {
				digito *= 2;
				if (digito > 9) {
					digito -= 9;
				}
			}
			suma += digito;
			duplicar = !duplicar;
		}
		return suma % 10 == 0;
	}

	private boolean vencimientoValido(String vencimiento) {
		try {
			YearMonth fecha = YearMonth.parse(vencimiento);
			return !fecha.isBefore(YearMonth.now());
		} catch (DateTimeParseException | NullPointerException e) {
			return false;
		}
	}

	private String generarNroOperacion() {
		String fecha = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
		int aleatorio = ThreadLocalRandom.current().nextInt(100000, 1000000);
		return "TR-" + fecha + "-" + aleatorio;
	}
}