package drumapp.modelo;

import java.util.ArrayList;
import java.util.List;

public class DrumKit {

    private int idKit; // PK en T_Kit_Sonidos
    private String nombre; // Nombre del kit
    private List<MapeoTeclado> mapeos; // Asignaciones tecla -> sonido

    public DrumKit() {
        this.mapeos = new ArrayList<>();
    }

    public DrumKit(String nombre) {
        this();
        this.nombre = nombre;
    }

    public int getIdKit() {
        return idKit;
    }

    public void setIdKit(int idKit) {
        this.idKit = idKit;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<MapeoTeclado> getMapeos() {
        return mapeos;
    }

    public void setMapeos(List<MapeoTeclado> mapeos) {
        this.mapeos = mapeos;
    }

    public void agregarMapeo(MapeoTeclado mapeo) {
        if (mapeos == null) {
            mapeos = new ArrayList<>();
        }
        mapeos.add(mapeo);
    }

    /**
     * Devuelve el sonido asociado a una tecla en este kit, o null si no hay.
     */
    public Sonido obtenerSonidoPorTecla(char tecla) {
        if (mapeos == null)
            return null;

        char t = Character.toUpperCase(tecla);
        for (MapeoTeclado m : mapeos) {
            if (m.getTecla() == t) {
                return m.getSonido();
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "DrumKit{" +
                "idKit=" + idKit +
                ", nombre='" + nombre + '\'' +
                ", mapeos=" + mapeos +
                '}';
    }
}
