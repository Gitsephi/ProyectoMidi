package drumapp.helpers;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.media.AudioClip;

public class ReproductorAudioHelper {

	private static final Map<String, AudioClip> cacheClips = new HashMap<>();

	public static void reproducirAudio(String ruta) {
		try {
			AudioClip clip = cacheClips.get(ruta);

			if (clip == null) {
				File archivo = new File(ruta);
				if (!archivo.exists()) {
					System.err.println("Archivo no encontrado: " + ruta);
					return;
				}
				clip = new AudioClip(archivo.toURI().toString());
				cacheClips.put(ruta, clip);
			}

			clip.play();

		} catch (Exception e) {
			System.err.println("Error al reproducir audio: " + ruta);
			e.printStackTrace();
		}
	}

	public static void detenerTodo() {
		for (AudioClip clip : cacheClips.values()) {
			if (clip.isPlaying()) {
				clip.stop();
			}
		}
	}

	public static void precargarAudio(String ruta) {
		if (ruta == null || cacheClips.containsKey(ruta)) {
			return;
		}
		try {
			File archivo = new File(ruta);
			if (archivo.exists()) {
				AudioClip clip = new AudioClip(archivo.toURI().toString());
				cacheClips.put(ruta, clip);
				System.out.println("Audio precargado: " + archivo.getName());
			}
		} catch (Exception e) {
			System.err.println("Error al precargar audio: " + ruta);
		}
	}
}