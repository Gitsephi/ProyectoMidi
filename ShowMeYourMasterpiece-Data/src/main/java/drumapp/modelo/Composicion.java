package drumapp.modelo;

import java.util.ArrayList;
import java.util.List;

public class Composicion {

	private int idComposicion; //PK
	private String nombre;
	private int tempo=120;
	private String fechaCreacion;
	private Integer idKit; //FK a T_Kit_Sonidos puede ser null
	
	private List <Evento>eventos= new ArrayList<>();
	
	public Composicion(String nombre, int tempoBpm, Integer idKit) {
        this.nombre = nombre;
        this.tempo = tempoBpm;
        this.idKit = idKit;
    }

	public int getIdComposicion() {
		return idComposicion;
	}

	public void setIdComposicion(int idComposicion) {
		this.idComposicion = idComposicion;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public int getTempo() {
		return tempo;
	}

	public void setTempo(int tempo) {
		this.tempo = tempo;
	}

	public String getFechaCreacion() {
		return fechaCreacion;
	}

	public void setFechaCreacion(String fechaCreacion) {
		this.fechaCreacion = fechaCreacion;
	}

	public Integer getIdKit() {
		return idKit;
	}

	public void setIdKit(Integer idKit) {
		this.idKit = idKit;
	}

	public List<Evento> getEventos() {
		return eventos;
	}

	public void setEventos(List<Evento> eventos) {
		this.eventos = eventos;
	}

	@Override
	public String toString() {
		return "Composicion [idComposicion=" + idComposicion + ", nombre=" + nombre + ", tempo=" + tempo
				+ ", fechaCreacion=" + fechaCreacion + ", idKit=" + idKit + ", eventos=" + eventos + "]";
	}
	
	
}
