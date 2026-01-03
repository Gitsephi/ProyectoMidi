package drumapp.dao.impl;

import drumapp.modelo.Composicion;
import drumapp.modelo.Evento;
import drumapp.util.GestorConexionSGDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComposicionDaoSqlite {

    private final EventoDaoSqlite eventoDao = new EventoDaoSqlite();

    public int crear(Composicion c) throws Exception {
        String sql = """
                    INSERT INTO T_Composicion (nombre, tempo_bpm, fecha_creacion, id_kit)
                    VALUES (?, ?, datetime('now'), ?)
                """;

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, c.getNombre());
            stmt.setInt(2, c.getTempo());

            if (c.getIdKit() != null)
                stmt.setInt(3, c.getIdKit());
            else
                stmt.setNull(3, Types.INTEGER);

            stmt.executeUpdate();

            
            try (Statement st2 = conn.createStatement();
                    ResultSet rs = st2.executeQuery("SELECT last_insert_rowid()")) {
                int id = (rs.next() ? rs.getInt(1) : 0);
                c.setIdComposicion(id);
                return id;
            }
        }
    }

    public List<Composicion> listar() throws Exception {
        String sql = """
                    SELECT id_comp, nombre, tempo_bpm, fecha_creacion, id_kit
                    FROM T_Composicion
                    ORDER BY id_comp DESC
                """;

        List<Composicion> lista = new ArrayList<>();

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Composicion c = new Composicion(
                        rs.getString("nombre"),
                        rs.getInt("tempo_bpm"),
                        (Integer) rs.getObject("id_kit"));
                c.setIdComposicion(rs.getInt("id_comp"));
                c.setFechaCreacion(rs.getString("fecha_creacion"));
                lista.add(c);
            }
        }

        return lista;
    }

    public Composicion obtener(int idComp) throws Exception {
        String sql = """
                    SELECT id_comp, nombre, tempo_bpm, fecha_creacion, id_kit
                    FROM T_Composicion
                    WHERE id_comp = ?
                """;

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idComp);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next())
                    return null;

                Composicion c = new Composicion(
                        rs.getString("nombre"),
                        rs.getInt("tempo_bpm"),
                        (Integer) rs.getObject("id_kit"));
                c.setIdComposicion(rs.getInt("id_comp"));
                c.setFechaCreacion(rs.getString("fecha_creacion"));
                return c;
            }
        }
    }

    public Composicion obtenerConEventos(int idComp, boolean cargarSonidosEnEventos) throws Exception {
        Composicion c = obtener(idComp);
        if (c == null)
            return null;

        List<Evento> eventos = eventoDao.listarPorComposicion(idComp, cargarSonidosEnEventos);
        c.setEventos(eventos);
        return c;
    }

    public void borrar(int idComp) throws Exception {

        String sql = "DELETE FROM T_Composicion WHERE id_comp = ?";

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idComp);
            stmt.executeUpdate();
        }
    }
}