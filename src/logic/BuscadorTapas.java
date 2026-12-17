package logic;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Busca la tapa de un libro en Open Library (openlibrary.org), una biblioteca online
 * gratuita que permite usar sus imágenes. Devuelve el link de la tapa o null.
 */
public class BuscadorTapas {

	private static final String BUSQUEDA = "https://openlibrary.org/search.json";
	private static final String TAPAS = "https://covers.openlibrary.org/b/id/";
	private static final Pattern COVER_ID = Pattern.compile("\"cover_i\"\\s*:\\s*(\\d+)");

	private final String urlBusqueda;
	private final HttpClient cliente = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(5))
			.followRedirects(HttpClient.Redirect.NORMAL)
			.build();

	public BuscadorTapas() {
		this(BUSQUEDA);
	}

	/** Permite usar otra dirección, por ejemplo un servidor de prueba en los tests. */
	public BuscadorTapas(String urlBusqueda) {
		this.urlBusqueda = urlBusqueda;
	}

	public String buscar(String titulo, String autor) {
		String url = urlBusqueda
				+ "?title=" + codificar(titulo)
				+ (autor != null && !autor.isEmpty() ? "&author=" + codificar(autor) : "")
				+ "&fields=cover_i&limit=5";
		try {
			HttpRequest pedido = HttpRequest.newBuilder(URI.create(url))
					.timeout(Duration.ofSeconds(10))
					.header("User-Agent", "Trama-Libreria/1.0 (trabajo practico UTN FRRo)")
					.GET()
					.build();
			HttpResponse<String> respuesta = cliente.send(pedido, HttpResponse.BodyHandlers.ofString());
			if (respuesta.statusCode() != 200) {
				return null;
			}
			Integer coverId = extraerCoverId(respuesta.body());
			return (coverId == null) ? null : TAPAS + coverId + "-L.jpg";
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return null;
		} catch (Exception e) {
			return null;
		}
	}

	/** Toma el primer "cover_i" de la respuesta de Open Library. */
	static Integer extraerCoverId(String json) {
		if (json == null) {
			return null;
		}
		Matcher m = COVER_ID.matcher(json);
		return m.find() ? Integer.valueOf(m.group(1)) : null;
	}

	private static String codificar(String texto) {
		return URLEncoder.encode(texto == null ? "" : texto, StandardCharsets.UTF_8);
	}
}