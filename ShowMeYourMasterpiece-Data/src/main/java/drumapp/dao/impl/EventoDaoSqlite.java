package drumapp.dao.impl;

import drumapp.modelo.Evento;
import drumapp.modelo.Sonido;
import drumapp.util.GestorConexionSGDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventoDaoSqlite {

    private SonidoDaoSqlite sonidoDao = new SonidoDaoSqlite();

    public void insertarEventos(int idComposicion, List<Evento> eventos) throws Exception {

        String sql = """
                    INSERT INTO T_Evento (id_comp, t_ms, tipo_evento, id_sonido, tecla, velocidad)
                    VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
        	conn.setAutoCommit(false);

        	try {
                for (Evento e : eventos) {
                    stmt.setInt(1, idComposicion);
                    stmt.setLong(2, e.gettMs());
                    stmt.setString(3, e.getTipoEvento().name());

                    if (e.getIdSonido() != null) stmt.setInt(4, e.getIdSonido());
                    else stmt.setNull(4, java.sql.Types.INTEGER);

                    if (e.getTecla() != null) stmt.setString(5, e.getTecla());
                    else stmt.setNull(5, java.sql.Types.VARCHAR);

                    if (e.getVelocidad() != null) stmt.setInt(6, e.getVelocidad());
                    else stmt.setNull(6, java.sql.Types.INTEGER);

                    stmt.addBatch();
                }

                stmt.executeBatch();
                conn.commit(); 
            } catch (Exception ex) {
                conn.rollback(); 
                throw ex;
            } finally {
                conn.setAutoCommit(true); 
            }
        }
    }
    public List<Evento> listarPorComposicion(int idComp, boolean cargarSonidos) throws Exception {

        String sql = """
            SELECT 
                e.id_evento, e.id_comp, e.t_ms, e.tipo_evento, e.id_sonido, e.tecla, e.velocidad,
                s.id_sonido AS s_id_sonido, s.nombre AS s_nombre, s.tipo AS s_tipo,
                s.nota_midi AS s_nota_midi, s.ruta_archivo AS s_ruta_archivo, s.es_predeterminado AS s_es_predeterminado
            FROM T_Evento e
            LEFT JOIN T_Sonido s ON e.id_sonido = s.id_sonido
            WHERE e.id_comp = ?
            ORDER BY e.t_ms ASC
        """;

        List<Evento> lista = new ArrayList<>();

        try (Connection conn = GestorConexionSGDB.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idComp);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Evento e = new Evento();
                    e.setIdEvento(rs.getInt("id_evento"));
                    e.setIdComposicion(rs.getInt("id_comp"));
                    e.settMs(rs.getLong("t_ms"));
                    e.setTipoEvento(Evento.TipoEvento.valueOf(rs.getString("tipo_evento")));

                    Integer idSonido = (Integer) rs.getObject("id_sonido");
                    e.setIdSonido(idSonido);
                    e.setTecla(rs.getString("tecla"));
                    e.setVelocidad((Integer) rs.getObject("velocidad"));

                    if (cargarSonidos && idSonido != null) {
                        Sonido s = new Sonido();
                        s.setIdSonido(rs.getInt("s_id_sonido"));
                        s.setNombre(rs.getString("s_nombre"));
                        s.setTipo(Sonido.TipoSonido.valueOf(rs.getString("s_tipo")));
                        s.setNotaMidi((Integer) rs.getObject("s_nota_midi"));
                        s.setRutaArchivo(rs.getString("s_ruta_archivo"));
                        s.setEsPredeterminado(rs.getBoolean("s_es_predeterminado"));
                        e.setSonido(s);
                    }

                    lista.add(e);
                }
            }
        }

        return lista;
    }

    public void borrarPorComposicion(int idComp) throws Exception {
        String sql = "DELETE FROM T_Evento WHERE id_comp = ?";
        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idComp);
            stmt.executeUpdate();
        }
    }
}