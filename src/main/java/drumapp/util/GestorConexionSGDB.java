package drumapp.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class GestorConexionSGDB {

	 private static Connection conexion;

	    public static Connection getConexion() throws SQLException {
	        if (conexion == null || conexion.isClosed()) {

	            String driver = GestorFicheroConfiguracion.getValorConfiguracion("sqlite.driver");
	            String file = GestorFicheroConfiguracion.getValorConfiguracion("sqlite.file");
	            String prefix = GestorFicheroConfiguracion.getValorConfiguracion("sqlite.urlPrefix");

	            try {
	                Class.forName(driver);
	            } catch (ClassNotFoundException e) {
	                throw new SQLException("No se encontró el driver SQLite", e);
	            }

	            conexion = DriverManager.getConnection(prefix + file);
	        }

	        return conexion;
	    }
	}