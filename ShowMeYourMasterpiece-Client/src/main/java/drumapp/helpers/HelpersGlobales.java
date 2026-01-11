package drumapp.helpers;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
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

	public static void estilizarBoton(Button b) {
		String estiloBase = "-fx-background-color: #333333; -fx-text-fill: white; -fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-background-radius: 5; -fx-cursor: hand;";
		String estiloHover = "-fx-background-color: #505050; -fx-text-fill: white; -fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-background-radius: 5; -fx-cursor: hand;";
		String estiloDisabled = "-fx-background-color: #cccccc; -fx-text-fill: #666666; -fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-background-radius: 5; -fx-cursor: default;";

		b.setStyle(b.isDisabled() ? estiloDisabled : estiloBase);
		b.setMinWidth(Region.USE_PREF_SIZE);

		b.disabledProperty().addListener((obs, oldVal, newVal) -> {
			b.setStyle(newVal ? estiloDisabled : estiloBase);
		});

		b.setOnMouseEntered(e -> {
			if (!b.isDisabled())
				b.setStyle(estiloHover);
		});
		b.setOnMouseExited(e -> {
			if (!b.isDisabled())
				b.setStyle(estiloBase);
			else
				b.setStyle(estiloDisabled);
		});
	}

	public static void estilizarLabelTitulo(Label l) {
		l.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: black;");
	}

	public static void estilizarLabelNormal(Label l) {
		l.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-text-fill: black;");
	}

	public static void aplicarFondoClaro(Region r) {
		r.setStyle("-fx-background-color: white;");
	}
}
