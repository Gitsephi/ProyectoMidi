package drumapp;

import javafx.application.Application;
import javafx.stage.Stage;
import drumapp.util.InicializadorBD;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            InicializadorBD.crearTablasSiNoExisten();

            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/drumapp/ui/VistaPortada.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.scene.Scene scene = new javafx.scene.Scene(root, 900, 500);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Show Me Your Masterpiece");
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
