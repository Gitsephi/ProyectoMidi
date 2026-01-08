package drumapp.util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBD {

	public static void crearTablasSiNoExisten() throws SQLException { // PENDIENTE HACER SISTEMA DE MIGRACIONES

	    String[] sqls = {
	        """
	        CREATE TABLE IF NOT EXISTS T_Kit_Sonidos (
	            id_kit INTEGER PRIMARY KEY AUTOINCREMENT,
	            nombre TEXT NOT NULL,
	            fecha_creacion TEXT,
	            fecha_actualizacion TEXT
	        );
	        """,
	        """
	        CREATE TABLE IF NOT EXISTS T_Sonido (
	            id_sonido INTEGER PRIMARY KEY AUTOINCREMENT,
	            nombre TEXT NOT NULL,
	            tipo TEXT NOT NULL,
	            nota_midi INTEGER,
	            ruta_archivo TEXT,
	            es_predeterminado INTEGER NOT NULL
	        );
	        """,
	        """
	        CREATE TABLE IF NOT EXISTS T_Mapeo_Teclado (
	            id_mapeo INTEGER PRIMARY KEY AUTOINCREMENT,
	            id_kit INTEGER NOT NULL,
	            id_sonido INTEGER NOT NULL,
	            tecla TEXT NOT NULL,
	            velocidad INTEGER,
	            FOREIGN KEY (id_kit) REFERENCES T_Kit_Sonidos(id_kit),
	            FOREIGN KEY (id_sonido) REFERENCES T_Sonido(id_sonido),
	            UNIQUE (id_kit, tecla)
	        );
	        """,
	        """
	        CREATE TABLE IF NOT EXISTS T_Composicion (
	            id_comp INTEGER PRIMARY KEY AUTOINCREMENT,
	            nombre TEXT NOT NULL,
	            tempo_bpm INTEGER NOT NULL DEFAULT 120,
	            fecha_creacion TEXT,
	            id_kit INTEGER,
	            FOREIGN KEY (id_kit) REFERENCES T_Kit_Sonidos(id_kit)
	        );
	        """,
	        """
	        CREATE TABLE IF NOT EXISTS T_Evento (
	            id_evento INTEGER PRIMARY KEY AUTOINCREMENT,
	            id_comp INTEGER NOT NULL,
	            t_ms INTEGER NOT NULL,
	            tipo_evento TEXT NOT NULL,
	            id_sonido INTEGER,
	            tecla TEXT,
	            velocidad INTEGER,
	            FOREIGN KEY (id_comp) REFERENCES T_Composicion(id_comp) ON DELETE CASCADE,
	            FOREIGN KEY (id_sonido) REFERENCES T_Sonido(id_sonido)
	        );
	        """,
	        """
	        CREATE INDEX IF NOT EXISTS idx_evento_comp_tms
	        ON T_Evento(id_comp, t_ms);
	        """
	    };

	    try (Connection conn = GestorConexionSGDB.getConexion();
	         Statement st = conn.createStatement()) {

	        st.execute("PRAGMA foreign_keys = ON"); 

	        for (String s : sqls) {
	            st.execute(s);
	        }
	    }
	}

	
	public static void main(String[] args) {
		try {
			InicializadorBD.crearTablasSiNoExisten();
			System.out.println("Tablas creadas / verificadas correctamente.");
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
