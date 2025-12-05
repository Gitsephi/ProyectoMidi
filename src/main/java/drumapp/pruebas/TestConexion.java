package drumapp.pruebas;

import java.sql.Connection;

import drumapp.util.GestorConexionSGDB;

public class TestConexion {
    public static void main(String[] args) {
        try {
            Connection conn = GestorConexionSGDB.getConexion();
            System.out.println("Conexión a SQLite correcta: " + conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
