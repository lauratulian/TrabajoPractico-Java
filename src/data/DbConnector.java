package data;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DbConnector {

	private static final Logger LOG = Logger.getLogger(DbConnector.class.getName());

	private static DbConnector instancia;

	private String driver;
	private String host;
	private String port;
	private String user;
	private String password;
	private String db;

	private int conectados = 0;
	private Connection conn = null;

	private DbConnector() {
		loadConfig();
		try {
			Class.forName(driver);
		} catch (ClassNotFoundException e) {
			throw new DataAccessException("No se encontró el driver de MySQL (" + driver + ")", e);
		}
	}

	public static synchronized DbConnector getInstancia() {
		if (instancia == null) {
			instancia = new DbConnector();
		}
		return instancia;
	}

	private void loadConfig() {
		try (InputStream is = getClass().getClassLoader().getResourceAsStream("db.properties")) {
			if (is == null) {
				throw new DataAccessException("No se encontró db.properties en src", null);
			}
			Properties props = new Properties();
			props.load(is);

			driver = props.getProperty("db.driver");
			host = props.getProperty("db.host");
			port = props.getProperty("db.port");
			db = props.getProperty("db.name");
			user = props.getProperty("db.user");
			password = props.getProperty("db.password");
		} catch (java.io.IOException e) {
			throw new DataAccessException("No se pudo leer db.properties", e);
		}
	}

	public synchronized Connection getConn() {
		conectados++;
		try {
			if (conn == null || conn.isClosed()) {
				conn = DriverManager.getConnection("jdbc:mysql://" + host + ":" + port + "/" + db, user, password);
			}
		} catch (SQLException e) {
			throw new DataAccessException("No se pudo conectar con la base de datos", e);
		}
		return conn;
	}

	public synchronized void releaseConn() {
		conectados--;
		try {
			if (conectados <= 0 && conn != null) {
				conn.close();
				conn = null;
			}
		} catch (SQLException e) {
			LOG.log(Level.WARNING, "No se pudo cerrar la conexión", e);
		} finally {
			if (conectados < 0) {
				conectados = 0;
			}
		}
	}

	public static void deshacer(Connection conn) {
		if (conn == null) {
			return;
		}
		try {
			conn.rollback();
		} catch (SQLException e) {
			LOG.log(Level.WARNING, "No se pudo hacer rollback", e);
		}
	}
}
	
