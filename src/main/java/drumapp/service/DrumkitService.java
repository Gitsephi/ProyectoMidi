package drumapp.service;

import java.util.List;

import drumapp.dao.impl.DrumKitDaoSqlite;
import drumapp.helpers.GestorEventos;
import drumapp.modelo.DrumKit;
import drumapp.modelo.MapeoTeclado;
import drumapp.dao.impl.MapeoTecladoDaoSqlite;
import drumapp.modelo.Sonido;
import java.sql.SQLException;

public class DrumkitService {

    private final DrumKitDaoSqlite dao = new DrumKitDaoSqlite();
    private final MapeoTecladoDaoSqlite daoMapeo = new MapeoTecladoDaoSqlite();

    public List<DrumKit> listar() throws Exception {
        return dao.listar();
    }

    public DrumKit obtener(int idKit) throws Exception {
        return dao.obtener(idKit);
    }

    public void crear(DrumKit kit) throws Exception {
        dao.crear(kit);
        GestorEventos.notificar(GestorEventos.KITS_CAMBIADOS);
    }

    public void borrar(int idKit) throws Exception {
        dao.borrar(idKit);
        GestorEventos.notificar(GestorEventos.KITS_CAMBIADOS);
    }

    public List<MapeoTeclado> listarMapeos(int idKit) throws Exception {
        return daoMapeo.listarPorKit(idKit);
    }

    public void anadirMapeo(int idKit, char tecla, Sonido sonido, Integer velocidad) throws Exception {
        if (sonido == null || sonido.getIdSonido() <= 0) {
            throw new IllegalArgumentException("Debes seleccionar un sonido válido.");
        }

        char t = Character.toUpperCase(tecla);
        if (!Character.isLetterOrDigit(t)) {
            throw new IllegalArgumentException("La tecla debe ser una letra o número.");
        }

        MapeoTeclado m = new MapeoTeclado();
        m.setIdKit(idKit);
        m.setTecla(t);
        m.setSonido(sonido);
        m.setVelocidad(velocidad);

        try {
            daoMapeo.crear(m);
        } catch (SQLException ex) {
            // caso típico: UNIQUE (id_kit, tecla)
            String msg = (ex.getMessage() == null) ? "" : ex.getMessage().toUpperCase();
            if (msg.contains("UNIQUE") || msg.contains("CONSTRAINT")) {
                throw new IllegalArgumentException("La tecla '" + t + "' ya está asignada en este kit.");
            }
            throw ex;
        }

        GestorEventos.notificar(GestorEventos.KITS_CAMBIADOS);
    }

    public void borrarMapeo(int idMapeo) throws Exception {
        daoMapeo.borrarPorId(idMapeo);
        GestorEventos.notificar(GestorEventos.KITS_CAMBIADOS);
    }
}