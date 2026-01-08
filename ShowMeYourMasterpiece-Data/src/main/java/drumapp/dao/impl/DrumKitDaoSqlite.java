package drumapp.dao.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import drumapp.dao.IDaoGenerico;
import drumapp.modelo.DrumKit;
import drumapp.modelo.MapeoTeclado;
import drumapp.util.GestorConexionSGDB;

public class DrumKitDaoSqlite implements IDaoGenerico<DrumKit, Integer> {

    private MapeoTecladoDaoSqlite mapeoDao = new MapeoTecladoDaoSqlite();

    @Override
    public List<DrumKit> listar() throws Exception {
        String sql = "SELECT * FROM T_Kit_Sonidos";
        List<DrumKit> lista = new ArrayList<>();

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                DrumKit k = new DrumKit();
                k.setIdKit(rs.getInt("id_kit"));
                k.setNombre(rs.getString("nombre"));
                

                lista.add(k);
            }
        }

        return lista;
    }

    @Override
    public DrumKit obtener(Integer id) throws Exception {
        String sql = "SELECT * FROM T_Kit_Sonidos WHERE id_kit = ?";

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                DrumKit k = new DrumKit();
                k.setIdKit(rs.getInt("id_kit"));
                k.setNombre(rs.getString("nombre"));

                
                List<MapeoTeclado> mapeos = mapeoDao.listarPorKit(k.getIdKit());
                k.setMapeos(mapeos);

                return k;
            }
        }

        return null;
    }

    @Override

    public void crear(DrumKit entidad) throws Exception {
        
        String sqlKit = """
                    INSERT INTO T_Kit_Sonidos (nombre, fecha_creacion, fecha_actualizacion)
                    VALUES (?, datetime('now'), datetime('now'))
                """;

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sqlKit)) {

            stmt.setString(1, entidad.getNombre());
            stmt.executeUpdate();
            
        }

       
        if (entidad.getMapeos() != null) {
            for (MapeoTeclado m : entidad.getMapeos()) {
               
                m.setIdKit(entidad.getIdKit());
                mapeoDao.crear(m);
            }
        }
    }

    @Override
    public void borrar(Integer id) throws Exception {
        // Borramos primero los mapeos del kit
        mapeoDao.borrarPorKit(id);

        // Luego borramos el kit
        String sqlKit = "DELETE FROM T_Kit_Sonidos WHERE id_kit = ?";

        try (Connection conn = GestorConexionSGDB.getConexion();
                PreparedStatement stmt = conn.prepareStatement(sqlKit)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
