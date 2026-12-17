package logic;

import static org.junit.jupiter.api.Assertions.*;

import java.time.YearMonth;
import java.util.LinkedList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entities.ItemCarrito;
import entities.Libro;
import entities.Pedido;
import entities.Persona;

class PedidoLogicTest {

	private PedidoLogic pedidoLogic;
	private Persona cliente;
	private LinkedList<ItemCarrito> carrito;

	@BeforeEach
	void preparar() {
		pedidoLogic = new PedidoLogic();
		cliente = new Persona();
		cliente.setId(2);

		Libro libro = new Libro();
		libro.setId(1);
		libro.setTitulo("Rayuela");
		libro.setPrecio(25000);
		carrito = new LinkedList<>();
		carrito.add(new ItemCarrito(libro, 1));
	}

	@Test
	void noSePuedeComprarConElCarritoVacio() {
		CompraException e = assertThrows(CompraException.class, () ->
				pedidoLogic.confirmarCompra(cliente, new LinkedList<>(), "Calle 123",
						PagoSimulado.EFECTIVO, null, null, null));

		assertEquals("El carrito está vacío.", e.getMessage());
	}

	@Test
	void laDireccionDeEnvioEsObligatoria() {
		CompraException e = assertThrows(CompraException.class, () ->
				pedidoLogic.confirmarCompra(cliente, carrito, "   ",
						PagoSimulado.EFECTIVO, null, null, null));

		assertEquals("La dirección de envío es obligatoria.", e.getMessage());
	}

	@Test
	void siElPagoEsRechazadoNoSeRegistraElPedido() {
		String vencimiento = YearMonth.now().plusYears(1).toString();

		CompraException e = assertThrows(CompraException.class, () ->
				pedidoLogic.confirmarCompra(cliente, carrito, "Calle 123",
						PagoSimulado.TARJETA, "4000 0000 0000 0002", vencimiento, "123"));

		assertTrue(e.getMessage().contains("rechazado"));
	}

	@Test
	void estadosValidos() {
		assertTrue(pedidoLogic.esEstadoValido(Pedido.PENDIENTE));
		assertTrue(pedidoLogic.esEstadoValido(Pedido.ENVIADO));
		assertTrue(pedidoLogic.esEstadoValido(Pedido.ENTREGADO));
		assertTrue(pedidoLogic.esEstadoValido(Pedido.CANCELADO));
	}

	@Test
	void estadosInvalidos() {
		assertFalse(pedidoLogic.esEstadoValido("pendiente"));
		assertFalse(pedidoLogic.esEstadoValido("PERDIDO"));
		assertFalse(pedidoLogic.esEstadoValido(null));
	}
}