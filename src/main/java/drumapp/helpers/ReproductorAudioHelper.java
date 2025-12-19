package drumapp.helpers;

import java.io.File;

import javafx.scene.media.AudioClip;

public class ReproductorAudioHelper {

    public static void reproducirAudio(String ruta) {

        try {
            File archivo = new File(ruta);
            AudioClip audioClip = new AudioClip(archivo.toURI().toString()); // AudioClip trabaja con URI, no con File,
                                                                             // por eso usamos toURI().toString()
            audioClip.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
