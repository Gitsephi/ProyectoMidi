package drumapp.service;

import drumapp.dao.impl.ComposicionDaoSqlite;
import drumapp.dao.impl.EventoDaoSqlite;
import drumapp.helpers.GestorEventos;
import drumapp.modelo.Composicion;
import drumapp.modelo.Evento;

import java.util.List;

public class ComposicionService {

    private final ComposicionDaoSqlite composicionDao = new ComposicionDaoSqlite();
    private final EventoDaoSqlite eventoDao = new EventoDaoSqlite();

    public List<Composicion> listar() throws Exception {
        return composicionDao.listar();
    }

    public Composicion obtenerConEventos(int idComp, boolean cargarSonidos) throws Exception {
        return composicionDao.obtenerConEventos(idComp, cargarSonidos);
    }

    public int crearComposicion(Composicion c) throws Exception {
        int id = composicionDao.crear(c);
        GestorEventos.notificar(GestorEventos.COMPOSICIONES_CAMBIADAS);
        return id;
    }

    public void guardarEventos(int idComp, List<Evento> eventos) throws Exception {
        eventoDao.insertarEventos(idComp, eventos);
        GestorEventos.notificar(GestorEventos.EVENTOS_CAMBIADOS);
    }

    public void borrarComposicion(int idComp) throws Exception {
        composicionDao.borrar(idComp);
        GestorEventos.notificar(GestorEventos.COMPOSICIONES_CAMBIADAS);
    }
}
