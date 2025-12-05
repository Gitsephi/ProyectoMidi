package drumapp.modelo;

public class Sonido { 

	public enum TipoSonido {
		MIDI,
		ARCHIVO
	}

	private int idSonido;
	private String nombre;
	private TipoSonido tipo; // MIDI o ARCHIVO
	private Integer notaMidi; // Si es MIDI
	private String rutaArchivo; // Si es archivo
	private boolean esPredeterminado;

	public Sonido() {

	}

	// Constructor para sonidos MIDI
	public Sonido(String nombre, int notaMidi, boolean esPredeterminado) {
		this.nombre = nombre;
		this.tipo = TipoSonido.MIDI;
		this.notaMidi = notaMidi;
		this.esPredeterminado = esPredeterminado;
	}

	// Constructor para sonidos de archivo
	public Sonido(String nombre, String rutaArchivo, boolean esPredeterminado) {
		this.nombre = nombre;
		this.tipo = TipoSonido.ARCHIVO;
		this.rutaArchivo = rutaArchivo;
		this.esPredeterminado = esPredeterminado;
	}

	public int getIdSonido() {
		return idSonido;
	}

	public void setIdSonido(int idSonido) {
		this.idSonido = idSonido;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public TipoSonido getTipo() {
		return tipo;
	}

	public void setTipo(TipoSonido tipo) {
		this.tipo = tipo;
	}

	public Integer getNotaMidi() {
		return notaMidi;
	}

	public void setNotaMidi(Integer notaMidi) {
		this.notaMidi = notaMidi;
	}

	public String getRutaArchivo() {
		return rutaArchivo;
	}

	public void setRutaArchivo(String rutaArchivo) {
		this.rutaArchivo = rutaArchivo;
	}

	public boolean isEsPredeterminado() {
		return esPredeterminado;
	}

	public void setEsPredeterminado(boolean esPredeterminado) {
		this.esPredeterminado = esPredeterminado;
	}

	@Override
	public String toString() {
		return "Sonido{" +
				"idSonido=" + idSonido +
				", nombre='" + nombre + '\'' +
				", tipo=" + tipo +
				", notaMidi=" + notaMidi +
				", rutaArchivo='" + rutaArchivo + '\'' +
				", esPredeterminado=" + esPredeterminado +
				'}';
	}
}