package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

/** Prueba BuscadorTapas contra un servidor falso, sin salir a internet. */
class BuscadorTapasTest {

	private HttpServer servidor;
	private String respuesta;
	private int codigo;
	private String ultimaConsulta;

	@BeforeEach
	void levantarServidorFalso() throws IOException {
		servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
		servidor.createContext("/search.json", intercambio -> {
			ultimaConsulta = intercambio.getRequestURI().getRawQuery();
			byte[] cuerpo = respuesta.getBytes(StandardCharsets.UTF_8);
			intercambio.sendResponseHeaders(codigo, cuerpo.length);
			try (OutputStream os = intercambio.getResponseBody()) {
				os.write(cuerpo);
			}
		});
		servidor.start();
	}

	@AfterEach
	void apagarServidor() {
		servidor.stop(0);
	}

	private BuscadorTapas buscador() {
		return new BuscadorTapas("http://localhost:" + servidor.getAddress().getPort() + "/search.json");
	}

	@Test
	void devuelveElLinkDeLaPrimeraTapaEncontrada() {
		codigo = 200;
		respuesta = "{\"numFound\":2,\"docs\":[{\"cover_i\":8231856},{\"cover_i\":111}]}";
		assertEquals("https://covers.openlibrary.org/b/id/8231856-L.jpg", buscador().buscar("Rayuela", "Julio Cortazar"));
	}

	@Test
	void mandaTituloYAutorCodificados() {
		codigo = 200;
		respuesta = "{\"docs\":[]}";
		buscador().buscar("Cien años de soledad", "Gabriel García Márquez");
		assertTrue(ultimaConsulta.contains("title=Cien+a%C3%B1os+de+soledad"));
		assertTrue(ultimaConsulta.contains("author=Gabriel+Garc%C3%ADa+M%C3%A1rquez"));
	}

	@Test
	void sinTapaDevuelveNull() {
		codigo = 200;
		respuesta = "{\"numFound\":0,\"docs\":[]}";
		assertNull(buscador().buscar("Libro inexistente", null));
	}

	@Test
	void siElServidorFallaDevuelveNull() {
		codigo = 500;
		respuesta = "error";
		assertNull(buscador().buscar("Rayuela", "Julio Cortazar"));
	}

	@Test
	void siNoHayConexionDevuelveNull() {
		assertNull(new BuscadorTapas("http://localhost:1/search.json").buscar("Rayuela", null));
	}

	@Test
	void extraeElNumeroDeTapaDelJson() {
		assertEquals(Integer.valueOf(42), BuscadorTapas.extraerCoverId("{\"docs\":[{\"cover_i\": 42}]}"));
		assertNull(BuscadorTapas.extraerCoverId("{\"docs\":[{\"title\":\"x\"}]}"));
		assertNull(BuscadorTapas.extraerCoverId(null));
	}
}