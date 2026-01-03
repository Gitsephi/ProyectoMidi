package drumapp.modelo;

public class Evento {

    public enum TipoEvento {
        SONIDO, SILENCIO
    }

    private int idEvento;
    private int idComposicion; // FK -> T_Composicion (id_comp)
    private long tMs;
    private TipoEvento tipoEvento;

    private Integer idSonido;
    private String tecla;
    private Integer velocidad;

    private Sonido sonido;

    public Evento() {

    }

    public static Evento sonido(long tMs, int idComp, Sonido sonido, String tecla, Integer velocidad) {
        Evento e = new Evento();
        e.tMs = tMs;
        e.idComposicion = idComp;
        e.tipoEvento = TipoEvento.SONIDO;

        e.sonido = sonido;
        e.idSonido = (sonido != null ? sonido.getIdSonido() : null);

        
        e.tecla = (tecla != null && !tecla.isBlank()) ? tecla.substring(0, 1).toUpperCase() : null;

        e.velocidad = velocidad;
        return e;
    }

    public static Evento silencio(long tMs, int idComp) {
        Evento e = new Evento();
        e.tMs = tMs;
        e.idComposicion = idComp;
        e.tipoEvento = TipoEvento.SILENCIO;

        e.idSonido = null;
        e.tecla = null;
        e.velocidad = null;
        e.sonido = null;

        return e;
    }

    public int getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(int idEvento) {
        this.idEvento = idEvento;
    }

    public int getIdComposicion() {
        return idComposicion;
    }

    public void setIdComposicion(int idComposicion) {
        this.idComposicion = idComposicion;
    }

    public long gettMs() {
        return tMs;
    }

    public void settMs(long tMs) {
        this.tMs = tMs;
    }

    public TipoEvento getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(TipoEvento tipoEvento) {
        this.tipoEvento = tipoEvento;
    }

    public Integer getIdSonido() {
        return idSonido;
    }

    public void setIdSonido(Integer idSonido) {
        this.idSonido = idSonido;
    }

    public String getTecla() {
        return tecla;
    }

    public void setTecla(String tecla) {
        this.tecla = tecla;
    }

    public Integer getVelocidad() {
        return velocidad;
    }

    public void setVelocidad(Integer velocidad) {
        this.velocidad = velocidad;
    }

    public Sonido getSonido() {
        return sonido;
    }

    public void setSonido(Sonido sonido) {
        this.sonido = sonido;
        this.idSonido = (sonido != null ? sonido.getIdSonido() : null); // sincroniza FK
    }

    @Override
    public String toString() {
        return "Evento{" +
                "idEvento=" + idEvento +
                ", idComp=" + idComposicion +
                ", tMs=" + tMs +
                ", tipoEvento=" + tipoEvento +
                ", idSonido=" + idSonido +
                ", tecla='" + tecla + '\'' +
                ", velocidad=" + velocidad +
                '}';
    }
}
