package drumapp.helpers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GestorEventos {

    private GestorEventos() {

    }

    public static final String SONIDOS_CAMBIADOS = "SONIDOS_CAMBIADOS";
    public static final String KITS_CAMBIADOS = "KITS_CAMBIADOS";
    public static final String COMPOSICIONES_CAMBIADAS = "COMPOSICIONES_CAMBIADAS";
    public static final String EVENTOS_CAMBIADOS = "EVENTOS_CAMBIADOS";

    private static final Map<String, List<Runnable>> listeners = new HashMap<>();

    public static void alOcurrir(String evento, Runnable accion) {
        listeners.computeIfAbsent(evento, e -> new ArrayList<>()).add(accion);
    }

    public static void notificar(String evento) {
        List<Runnable> acciones = listeners.get(evento);
        if (acciones == null)
            return;

        for (Runnable accion : acciones) {
            try {
                accion.run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
