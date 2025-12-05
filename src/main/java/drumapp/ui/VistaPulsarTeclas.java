package drumapp.ui;

import drumapp.audio.KitInicial;
import drumapp.audio.MidiPlayer;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class VistaPulsarTeclas {

	public static void mostrar(Stage stage, MidiPlayer midi, KitInicial kit, char keyCaja, char keyPlatillo,
			char keyBombo) {

		Label label = new Label("Pulsa tus teclas asignadas:\n" + keyCaja + " = Caja\n" + keyPlatillo + " = Platillo\n"
				+ keyBombo + " = Bombo");

		StackPane root = new StackPane(label);
		Scene escena = new Scene(root, 400, 200);

		escena.setOnKeyPressed(e -> {
			if (e.getText().isEmpty())
				return;

			char key = Character.toUpperCase(e.getText().charAt(0));

			if (key == Character.toUpperCase(keyCaja)) {
				kit.reproducirCaja(midi);
			} else if (key == Character.toUpperCase(keyPlatillo)) {
				kit.reproducirPlatillo(midi);
			} else if (key == Character.toUpperCase(keyBombo)) {
				kit.reproducirBombo(midi);
			}
		});

		stage.setScene(escena);
		stage.setTitle("DrumApp - Tocar");
		stage.show();
		root.requestFocus();
	}
}