package drumapp.modelo;

public class Sonido {

	 public enum TipoSonido {
	        MIDI,
	        ARCHIVO
	    }

	    private int idSonido;             
	    private String nombre;           
	    private TipoSonido tipo;          // MIDI o ARCHIVO
	    private Integer notaMidi;         // Si es MIDI
	    private String rutaArchivo;       // Si es archivo
	    private boolean esPredeterminado; 
	    
	    
	    public Sonido() {
	    	
	    }
}
