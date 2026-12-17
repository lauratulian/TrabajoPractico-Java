package logic;

import static org.junit.jupiter.api.Assertions.*;

import java.time.YearMonth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entities.Pedido;

class PagoSimuladoTest {

	private PagoSimulado pago;
	private Pedido pedido;
	private String vencimientoFuturo;

	@BeforeEach
	void preparar() {
		pago = new PagoSimulado();
		pedido = new Pedido();
		vencimientoFuturo = YearMonth.now().plusYears(2).toString();
	}

	@Test
	void tarjetaValidaEsAprobada() throws CompraException {
		pago.procesar(pedido, PagoSimulado.TARJETA, "4111 1111 1111 1111", vencimientoFuturo, "123");

		assertEquals(PagoSimulado.TARJETA, pedido.getMetodoPago());
		assertNotNull(pedido.getNroOperacion());
		assertTrue(pedido.getNroOperacion().startsWith("TR-"));
	}

	@Test
	void soloSeGuardanLosUltimosCuatroDigitos() throws CompraException {
		pago.procesar(pedido, PagoSimulado.TARJETA, "4111-1111-1111-1111", vencimientoFuturo, "123");

		assertEquals("1111", pedido.getUltimosDigitos());
	}

	@Test
	void numeroQueNoPasaLuhnEsRechazado() {
		CompraException e = assertThrows(CompraException.class, () ->
				pago.procesar(pedido, PagoSimulado.TARJETA, "4111 1111 1111 1112", vencimientoFuturo, "123"));

		assertEquals("El número de tarjeta no es válido.", e.getMessage());
	}

	@Test
	void numeroConMenosDeDieciseisDigitosEsRechazado() {
		assertThrows(CompraException.class, () ->
				pago.procesar(pedido, PagoSimulado.TARJETA, "4111 1111", vencimientoFuturo, "123"));
	}

	@Test
	void tarjetaVencidaEsRechazada() {
		String vencida = YearMonth.now().minusMonths(1).toString();

		CompraException e = assertThrows(CompraException.class, () ->
				pago.procesar(pedido, PagoSimulado.TARJETA, "4111 1111 1111 1111", vencida, "123"));

		assertTrue(e.getMessage().contains("vencida"));
	}

	@Test
	void tarjetaQueVenceEsteMesEsAceptada() throws CompraException {
		pago.procesar(pedido, PagoSimulado.TARJETA, "4111 1111 1111 1111", YearMonth.now().toString(), "123");

		assertNotNull(pedido.getNroOperacion());
	}

	@Test
	void codigoDeSeguridadDeDosDigitosEsRechazado() {
		assertThrows(CompraException.class, () ->
				pago.procesar(pedido, PagoSimulado.TARJETA, "4111 1111 1111 1111", vencimientoFuturo, "12"));
	}

	@Test
	void tarjetaDePruebaDeRechazoEsRechazadaPorElEmisor() {
		CompraException e = assertThrows(CompraException.class, () ->
				pago.procesar(pedido, PagoSimulado.TARJETA, "4000 0000 0000 0002", vencimientoFuturo, "123"));

		assertTrue(e.getMessage().contains("rechazado"));
		assertNull(pedido.getNroOperacion());
	}

	@Test
	void transferenciaNoNecesitaDatosDeTarjeta() throws CompraException {
		pago.procesar(pedido, PagoSimulado.TRANSFERENCIA, null, null, null);

		assertEquals(PagoSimulado.TRANSFERENCIA, pedido.getMetodoPago());
		assertNull(pedido.getUltimosDigitos());
		assertNotNull(pedido.getNroOperacion());
	}

	@Test
	void medioDePagoDesconocidoEsRechazado() {
		assertThrows(CompraException.class, () ->
				pago.procesar(pedido, "BITCOIN", null, null, null));
	}
}