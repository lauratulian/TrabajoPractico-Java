package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class HashContrasenia {

	private static final String PREFIJO = "pbkdf2";
	private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
	private static final int ITERACIONES = 600_000;
	private static final int BYTES_SAL = 16;
	private static final int BITS_HASH = 256;

	private static final SecureRandom RANDOM = new SecureRandom();

	private HashContrasenia() {
	}

	public static String generar(String contrasenia) {
		byte[] sal = new byte[BYTES_SAL];
		RANDOM.nextBytes(sal);
		byte[] hash = pbkdf2(contrasenia, sal, ITERACIONES);
		Base64.Encoder b64 = Base64.getEncoder();
		return PREFIJO + "$" + ITERACIONES + "$" + b64.encodeToString(sal) + "$" + b64.encodeToString(hash);
	}

	public static boolean verificar(String contrasenia, String guardado) {
		if (contrasenia == null || guardado == null) {
			return false;
		}
		if (esFormatoViejo(guardado)) {
			byte[] calculado = sha256Hex(contrasenia).getBytes(StandardCharsets.US_ASCII);
			return MessageDigest.isEqual(calculado, guardado.toLowerCase().getBytes(StandardCharsets.US_ASCII));
		}

		String[] partes = guardado.split("\\$");
		if (partes.length != 4 || !PREFIJO.equals(partes[0])) {
			return false;
		}
		try {
			int iteraciones = Integer.parseInt(partes[1]);
			byte[] sal = Base64.getDecoder().decode(partes[2]);
			byte[] esperado = Base64.getDecoder().decode(partes[3]);
			byte[] calculado = pbkdf2(contrasenia, sal, iteraciones);
			return MessageDigest.isEqual(calculado, esperado);
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	public static boolean necesitaActualizarse(String guardado) {
		return guardado == null || !guardado.startsWith(PREFIJO + "$" + ITERACIONES + "$");
	}

	private static boolean esFormatoViejo(String guardado) {
		return guardado.matches("[0-9a-fA-F]{64}");
	}

	private static byte[] pbkdf2(String contrasenia, byte[] sal, int iteraciones) {
		PBEKeySpec spec = new PBEKeySpec(contrasenia.toCharArray(), sal, iteraciones, BITS_HASH);
		try {
			return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new IllegalStateException("No se pudo calcular el hash de la contraseña", e);
		} finally {
			spec.clearPassword();
		}
	}

	private static String sha256Hex(String texto) {
		try {
			byte[] hash = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder();
			for (byte b : hash) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("El algoritmo SHA-256 no está disponible", e);
		}
	}
}