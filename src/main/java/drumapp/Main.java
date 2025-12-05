package drumapp;

import javafx.application.Application;
import javafx.stage.Stage;
import drumapp.ui.VistaSeleccionKit;

public class Main extends Application {

	@Override
	public void start(Stage primaryStage) {
		new VistaSeleccionKit(primaryStage);
	}

	public static void main(String[] args) {
		launch(args);
	}

}
