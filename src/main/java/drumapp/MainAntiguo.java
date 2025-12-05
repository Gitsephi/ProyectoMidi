package drumapp;

import drumapp.audio.KitInicial;
import drumapp.audio.MidiPlayer;
import drumapp.dao.ConfiguracionKit;
import drumapp.ui.VistaConfiguracionTeclas;
import drumapp.ui.VistaPulsarTeclas;
import javafx.application.Application;

import javafx.stage.Stage;

public class MainAntiguo extends Application implements ConfiguracionKit {

	private MidiPlayer midi;
	private KitInicial kit;
	private Stage primeraVentana;

	
	private char keyCaja;
	private char keyPlatillo;
	private char keyBombo;

	@Override
	public void start(Stage ventana) {
//		
//		this.primeraVentana = ventana;
//		
//		midi = new MidiPlayer();
//		kit = new KitInicial();
//
//	
//		new VistaConfiguracionTeclas(primeraVentana, this);
	}

	
	@Override
	public void ConfiguracionBombosPlatillosCajas(char keyCaja, char keyPlatillo, char keyBombo) {
		this.keyCaja = keyCaja;
		this.keyPlatillo = keyPlatillo;
		this.keyBombo = keyBombo;

		
		VistaPulsarTeclas.mostrar(primeraVentana, midi, kit, this.keyCaja, this.keyPlatillo, this.keyBombo);
	}

	@Override
	public void stop() {
		midi.close();
	}

	public static void main(String[] args) {
		launch(args);
	}
}