package drumapp.service;

import drumapp.dao.impl.SonidoDaoSqlite;
import drumapp.helpers.GestorEventos;
import java.util.List;
import drumapp.modelo.Sonido;

public class SonidoService {

    private final SonidoDaoSqlite sonidoDao = new SonidoDaoSqlite();

    public List<Sonido> listar() throws Exception {
        return sonidoDao.listar();
    }

    public Sonido buscarPorId(int id) throws Exception {
        return sonidoDao.obtener(id);

    }

    public void crear(Sonido sonido) throws Exception {
        sonidoDao.crear(sonido);
        GestorEventos.notificar(GestorEventos.SONIDOS_CAMBIADOS);
    }

    public void borrar(int id) throws Exception {
        sonidoDao.borrar(id);
        GestorEventos.notificar(GestorEventos.SONIDOS_CAMBIADOS);
    }
}
