package drumapp.ui;

import drumapp.dao.ConfiguracionKit;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class VistaConfiguracionTeclas {
	public VistaConfiguracionTeclas(Stage ventana, ConfiguracionKit kit) {
		
		
		Label label1 = new Label("Tecla para la CAJA:");
		TextField txtCaja = new TextField();
		txtCaja.setMaxWidth(50);

		Label label2 = new Label("Tecla para el PLATILLO:");
		TextField txtPlatillo = new TextField();
		txtPlatillo.setMaxWidth(50);

		Label label3 = new Label("Tecla para el BOMBO:");
		TextField txtBombo = new TextField();
		txtBombo.setMaxWidth(50);

		Button btnAceptar = new Button("Aceptar");

		VBox config = new VBox(10, label1, txtCaja, label2, txtPlatillo, label3, txtBombo, btnAceptar);
		config.setPadding(new Insets(20));

		Scene configScene = new Scene(config, 400, 300);

		ventana.setScene(configScene);
		ventana.setTitle("Configurar DrumApp");
		ventana.show();

		btnAceptar.setOnAction(e -> {
			if (txtCaja.getText().isEmpty() || txtPlatillo.getText().isEmpty() || txtBombo.getText().isEmpty()) {
				return; 
			}

			char keyCaja = txtCaja.getText().charAt(0);
			char keyPlatillo = txtPlatillo.getText().charAt(0);
			char keyBombo = txtBombo.getText().charAt(0);

			
			kit.ConfiguracionBombosPlatillosCajas(keyCaja, keyPlatillo, keyBombo);
		});
	}
}