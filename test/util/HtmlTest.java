package util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class HtmlTest {

	@Test
	void unScriptSeMuestraComoTextoYNoSeEjecuta() {
		assertEquals("&lt;script&gt;alert(&#39;hola&#39;)&lt;/script&gt;",
				Html.escapar("<script>alert('hola')</script>"));
	}

	@Test
	void lasComillasSeEscapanParaNoRomperLosAtributos() {
		assertEquals("Libro &quot;raro&quot; &amp; otro", Html.escapar("Libro \"raro\" & otro"));
	}

	@Test
	void textoNormalNoCambia() {
		assertEquals("Ana Núñez", Html.escapar("Ana Núñez"));
	}

	@Test
	void nullDevuelveTextoVacio() {
		assertEquals("", Html.escapar(null));
	}
}
