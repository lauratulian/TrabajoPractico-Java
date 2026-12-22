package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import entities.Persona;

/**
 * Prueba las validaciones del registro que se hacen antes de ir a la base
 * (por eso no hace falta tener MySQL levantado para correrlos).
 */
class RegistroClienteTest {

	private final PersonaLogic personaLogic = new PersonaLogic();

	private Persona personaValida() {
		Persona p = new Persona();
		p.setNombre("Ana Pérez");
		p.setDni("40123456");
		p.setMail("ana@mail.com");
		p.setContrasenia("libros2026");
		return p;
	}

	@Test
	void pideLosDatosObligatorios() {
		Persona p = personaValida();
		p.setDni(null);
		assertEquals("Nombre, DNI y mail son obligatorios.", personaLogic.registrarCliente(p, "libros2026"));
	}

	@Test
	void rechazaUnMailSinFormato() {
		Persona p = personaValida();
		p.setMail("ana.mail.com");
		assertEquals("El mail no es válido.", personaLogic.registrarCliente(p, "libros2026"));
	}

	@Test
	void rechazaUnDniConPuntos() {
		Persona p = personaValida();
		p.setDni("40.123.456");
		assertEquals("El DNI tiene que tener 7 u 8 números, sin puntos.", personaLogic.registrarCliente(p, "libros2026"));
	}

	@Test
	void aplicaLaPoliticaDeContrasenias() {
		Persona p = personaValida();
		p.setContrasenia("corta1");
		assertEquals(PoliticaContrasenia.validar("corta1"), personaLogic.registrarCliente(p, "corta1"));
	}

	@Test
	void lasContraseniasTienenQueCoincidir() {
		assertEquals("Las contraseñas no coinciden.", personaLogic.registrarCliente(personaValida(), "otra2026"));
	}
}