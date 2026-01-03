package drumapp.helpers;

import javafx.stage.Stage;
import drumapp.ui.*;
import drumapp.modelo.*;

public class Navegador {

	private Navegador() {

	}

	public static void irSeleccionKit(Stage stage) {
		new VistaSeleccionKit(stage);
	}

	public static void irSonidos(Stage stage) {
		new VistaSonidos(stage);
	}

	public static void irTocar(Stage stage, DrumKit kit) {
		new VistaTocar(stage, kit);
	}

	public static void irConfigurarKit(Stage stage, DrumKit kit) {
		new VistaConfigurarKit(stage, kit);
	}

	public static void irComposiciones(Stage stage) {
       new VistaComposiciones(stage);
	}
}
