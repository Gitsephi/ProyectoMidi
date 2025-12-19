package drumapp;

import javafx.application.Application;
import javafx.stage.Stage;
import drumapp.ui.VistaSeleccionKit;
import drumapp.util.InicializadorBD;

public class Main extends Application {

	@Override
	public void start(Stage primaryStage) {
		try {
			InicializadorBD.crearTablasSiNoExisten();
		} catch (Exception e) {
			e.printStackTrace();
			return; 
		}
		new VistaSeleccionKit(primaryStage);
	}

	public static void main(String[] args) {
		launch(args);
	}

}
