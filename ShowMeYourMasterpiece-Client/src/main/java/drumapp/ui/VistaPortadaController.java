package drumapp.ui;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.event.ActionEvent;

public class VistaPortadaController {

	@FXML
	private ImageView imagenLogo;

	@FXML
	private Label lblTitulo;

	@FXML
	private Button btnEmpezar;

	@FXML
	private void initialize() {

		imagenLogo.setOpacity(0);
		lblTitulo.setOpacity(0);
		btnEmpezar.setOpacity(0);

		fadeIn(imagenLogo, 0, 4.2);

		fadeIn(lblTitulo, 0.1, 4.2);

		fadeIn(btnEmpezar, 0.1, 4.2);
	}

	private void fadeIn(Node node, double SegundosDelay, double DuracionSegundos) {
		FadeTransition ft = new FadeTransition(Duration.seconds(DuracionSegundos), node);
		ft.setFromValue(0);
		ft.setToValue(1);
		ft.setDelay(Duration.seconds(SegundosDelay));
		ft.play();
	}

	@FXML
	private void onEmpezarClick(ActionEvent e) {
		Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
		new VistaSeleccionKit(stage);
	}
}
