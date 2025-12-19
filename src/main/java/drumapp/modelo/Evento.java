package drumapp.modelo;

public class Evento {

	public enum TipoEvento {
		SONIDO, SILENCIO
	}

	private int idEvento;
	private int idComposicion; // FK A T_COMPOSICION
	private long tMs; // tiempo desde inicio
	private TipoEvento tipoEvento;

	private Integer idSonido; // FK a T_Sonido (puede ser nulo)
	private String tecla; // opcional
	private Integer velocidad; // opcional

	private Sonido sonido;

	public Evento() {
	}

	// Constructor  para evento de sonido
	public static Evento sonido(long tMs, int idComp, Sonido sonido, String tecla, Integer velocidad) {
		Evento e = new Evento();
		e.tMs = tMs;
		e.idComposicion = idComp;
		e.tipoEvento = TipoEvento.SONIDO;
		e.sonido = sonido;
		e.idSonido = (sonido != null ? sonido.getIdSonido() : null);
		e.tecla = tecla;
		e.velocidad = velocidad;
		return e;
	}

	// Constructorpara silencio
	public static Evento silencio(long tMs, int idComp, long duracionMs) {
		Evento e = new Evento();
		e.tMs = tMs;
		e.idComposicion = idComp;
		e.tipoEvento = TipoEvento.SILENCIO;
		e.idSonido = null;
		e.tecla = null;
		e.velocidad = null;
		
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
	}

	@Override
	public String toString() {
		return "Evento{" + "idEvento=" + idEvento + ", idComp=" + idComposicion + ", tMs=" + tMs + ", tipoEvento=" + tipoEvento
				+ ", idSonido=" + idSonido + ", tecla='" + tecla + '\'' + ", velocidad=" + velocidad + '}';
	}
}