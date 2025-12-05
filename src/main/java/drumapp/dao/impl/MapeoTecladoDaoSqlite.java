package drumapp.dao.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import drumapp.modelo.MapeoTeclado;
import drumapp.modelo.Sonido;
import drumapp.util.GestorConexionSGDB;

public class MapeoTecladoDaoSqlite {

    private SonidoDaoSqlite sonidoDao = new SonidoDaoSqlite();

    public List<MapeoTeclado> listarPorKit(int idKit) throws Exception { // Devuelvo todos los mapeos de un
                                                                         // kit.(pendiente d etest)

        String sql = """
                SELECT  m.id_mapeo,
                        m.tecla,
                        m.velocidad,
                        m.id_kit,
                        s.id_sonido,
                        s.nombre,
                        s.tipo,
                        s.nota_midi,
                        s.ruta_archivo,
                        s.es_predeterminado
                FROM T_Mapeo_Teclado m
                JOIN T_Sonido s ON m.id_sonido = s.id_sonido
                WHERE m.id_kit = ?
                """;

        List<MapeoTeclado> lista = new ArrayList<>();

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idKit);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    // Construir Sonido
                    Sonido sonido = new Sonido();
                    sonido.setIdSonido(rs.getInt("id_sonido"));
                    sonido.setNombre(rs.getString("nombre"));
                    sonido.setTipo(Sonido.TipoSonido.valueOf(rs.getString("tipo")));
                    sonido.setNotaMidi((Integer) rs.getObject("nota_midi"));
                    sonido.setRutaArchivo(rs.getString("ruta_archivo"));
                    sonido.setEsPredeterminado(rs.getBoolean("es_predeterminado"));

                    // Construir MapeoTeclado
                    MapeoTeclado m = new MapeoTeclado();
                    m.setIdMapeo(rs.getInt("id_mapeo"));
                    m.setIdKit(rs.getInt("id_kit"));

                    String t = rs.getString("tecla");
                    if (t != null && !t.isEmpty()) {
                        m.setTecla(t.charAt(0));
                    }

                    m.setVelocidad((Integer) rs.getObject("velocidad"));
                    m.setSonido(sonido);

                    lista.add(m);
                }
            }
        }

        return lista;
    }

    public void crear(MapeoTeclado mapeo) throws Exception {
        String sql = """
                    INSERT INTO T_Mapeo_Teclado (id_kit, id_sonido, tecla, velocidad)
                    VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, mapeo.getIdKit());
            stmt.setInt(2, mapeo.getSonido().getIdSonido());
            stmt.setString(3, String.valueOf(mapeo.getTecla()));
            if (mapeo.getVelocidad() != null) {
                stmt.setInt(4, mapeo.getVelocidad());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }

            stmt.executeUpdate();
        }
    }

    public void borrarPorKit(int idKit) throws Exception {
        String sql = "DELETE FROM T_Mapeo_Teclado WHERE id_kit = ?";

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idKit);
            stmt.executeUpdate();
        }
    }

    public void borrarPorId(int idMapeo) throws Exception {
        String sql = "DELETE FROM T_Mapeo_Teclado WHERE id_mapeo = ?";

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMapeo);
            stmt.executeUpdate();
        }
    }
}
