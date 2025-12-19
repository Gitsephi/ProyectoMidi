package drumapp.ui;

import drumapp.audio.MidiPlayer;
import drumapp.helpers.HelpersGlobales;
import drumapp.modelo.DrumKit;
import drumapp.modelo.MapeoTeclado;
import drumapp.modelo.Sonido;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import drumapp.helpers.ReproductorAudioHelper;

public class VistaTocar {

    private MidiPlayer midi;
    private DrumKit kit;

    public VistaTocar(Stage stage, DrumKit kit) {
        this.kit = kit;
        this.midi = new MidiPlayer();

        Label titulo = new Label("Tocando kit: " + kit.getNombre());
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        StringBuilder sb = new StringBuilder("Teclas asignadas:\n\n");

        for (MapeoTeclado m : kit.getMapeos()) {
            Sonido s = m.getSonido();
            sb.append(m.getTecla())
                    .append(" ---> ")
                    .append(s != null ? s.getNombre() : "Sin sonido")
                    .append("\n");
        }

        Label mapeos = new Label(sb.toString());

        Button btnVolver = HelpersGlobales.crearBotonVolver(stage, () -> {
            midi.close();
        });

        VBox raizEscena = new VBox(15, titulo, mapeos, btnVolver);
        raizEscena.setStyle("-fx-padding: 20;");
        raizEscena.setFocusTraversable(true);

        Scene scene = new Scene(raizEscena, 600, 400);

        
        scene.setOnKeyPressed(e -> {
            String textoTecla = e.getText();
            if (textoTecla == null || textoTecla.isEmpty())
                return;

            char tecla = Character.toUpperCase(textoTecla.charAt(0));
            Sonido sonido = kit.obtenerSonidoPorTecla(tecla);

            if (sonido == null) {
                System.out.println("No hay sonido para la tecla: " + tecla);
                return;
            }

            if (sonido.getTipo() == Sonido.TipoSonido.MIDI && sonido.getNotaMidi() != null) {
                midi.reproducirInstrumento(sonido.getNotaMidi());
            } else if (sonido.getTipo() == Sonido.TipoSonido.ARCHIVO && sonido.getRutaArchivo() != null) {
                ReproductorAudioHelper.reproducirAudio(sonido.getRutaArchivo());
            }
        });

        stage.setScene(scene);
        stage.setTitle("DrumApp - Tocar kit");
        stage.show();

        raizEscena.requestFocus(); 
    }
}
