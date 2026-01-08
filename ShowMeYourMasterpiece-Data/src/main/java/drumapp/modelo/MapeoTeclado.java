package drumapp.modelo;

public class MapeoTeclado {

	private int idMapeo; // PK en T_Mapeo_Teclado
	private int idKit; // FK a T_Kit_Sonidos (opcional, útil para BD)
	private char tecla; // Tecla del teclado del PC
	private Integer velocidad; // Intensidad (opcional)
	private Sonido sonido; // Sonido asociado a esta tecla

	public MapeoTeclado() {
	}

	public MapeoTeclado(char tecla, Sonido sonido) {
		this.tecla = Character.toUpperCase(tecla);
		this.sonido = sonido;
	}

	public int getIdMapeo() {
		return idMapeo;
	}

	public void setIdMapeo(int idMapeo) {
		this.idMapeo = idMapeo;
	}

	public int getIdKit() {
		return idKit;
	}

	public void setIdKit(int idKit) {
		this.idKit = idKit;
	}

	public char getTecla() {
		return tecla;
	}

	public void setTecla(char tecla) {
		this.tecla = Character.toUpperCase(tecla);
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
		return "MapeoTeclado{" +
				"idMapeo=" + idMapeo +
				", idKit=" + idKit +
				", tecla=" + tecla +
				", velocidad=" + velocidad +
				", sonido=" + sonido +
				'}';
	}
}
