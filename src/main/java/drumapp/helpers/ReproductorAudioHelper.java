package drumapp.helpers;

import java.io.File;

import javafx.scene.media.AudioClip;

public class ReproductorAudioHelper {

	private static AudioClip clipActual; // guardamos el clip en una variable estatica y reutilizamos, asi evitamos que
											// se pisen los sonidos o que se congele

	public static void reproducirAudio(String ruta) {
		try {
			if (clipActual != null) {
				clipActual.stop();
			}

			File archivo = new File(ruta);
			clipActual = new AudioClip(archivo.toURI().toString());
			clipActual.play();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}