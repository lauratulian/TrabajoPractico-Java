package util;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class FormatoTest {

	@Test
	void monedaConFormatoArgentino() {
		assertEquals("$ 1.234,50", Formato.moneda(1234.5));
		assertEquals("$ 45.000,00", Formato.moneda(45000));
		assertEquals("$ 0,00", Formato.moneda(0));
	}

	@Test
	void fechaConDiaMesAnioYHora() {
		assertEquals("05/01/2027 09:30", Formato.fecha(LocalDateTime.of(2027, 1, 5, 9, 30)));
	}

	@Test
	void fechaVaciaMuestraGuion() {
		assertEquals("-", Formato.fecha(null));
	}

	@Test
	void colorSegunEstado() {
		assertEquals("warning", Formato.colorEstado("PENDIENTE"));
		assertEquals("success", Formato.colorEstado("ENTREGADO"));
		assertEquals("secondary", Formato.colorEstado(null));
	}

	@Test
	void descripcionDelMedioDePago() {
		assertEquals("Tarjeta terminada en 1111", Formato.metodoPago("TARJETA", "1111"));
		assertEquals("Efectivo al recibir", Formato.metodoPago("EFECTIVO", null));
	}
}