package drumapp.pruebas;

import java.util.List;

import drumapp.dao.impl.SonidoDaoSqlite;
import drumapp.modelo.Sonido;

public class TestSonidoDao {

    public static void main(String[] args) {
        try {
            SonidoDaoSqlite dao = new SonidoDaoSqlite();

            Sonido bombo = new Sonido("Bombo GM", 36, true);
            Sonido caja = new Sonido("Caja GM", 38, true);
            Sonido platillo = new Sonido("Platillo GM", 49, true);

            dao.crear(bombo);
            dao.crear(caja);
            dao.crear(platillo);

            System.out.println("Sonidos base insertados.");

            List<Sonido> sonidos = dao.listar();
            System.out.println("Listado de sonidos en BD:");
            for (Sonido s : sonidos) {
                System.out.println(s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}