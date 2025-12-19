package drumapp.helpers;

import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import drumapp.ui.VistaSeleccionKit;

public class HelpersGlobales {

	public static Button crearBotonVolver(Stage stage, Runnable accion) { // accion es un Runnable que se ejecuta antes
																			// de volver
		Button botonVolver = new Button("Volver");
		botonVolver.setOnAction(event -> {
			if (accion != null) {
				accion.run();
				new VistaSeleccionKit(stage);
			}

		});
		return botonVolver;
	}

	public static Button crearBotonVolver(Stage stage) { // hago el boton volver sin accion
		return crearBotonVolver(stage, null);
	}

	public static Image cargarImagen(String ruta) {
		return new Image(HelpersGlobales.class.getResourceAsStream(ruta));
	}

}
