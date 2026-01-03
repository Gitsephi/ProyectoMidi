package drumapp.helpers;

import java.util.List;

import drumapp.audio.MidiPlayer;
import drumapp.modelo.Evento;
import drumapp.modelo.Sonido;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.util.Duration;

public class ReproductorComposicion {

    private Timeline timeline;
    private final MidiPlayer midi = new MidiPlayer();
    private boolean reproduciendo = false;

    public boolean isReproduciendo() {
        return reproduciendo;
    }

    
    public void reproducir(List<Evento> eventos, int tempo, Runnable onFinish) {
        if (eventos == null || eventos.isEmpty()) return;

        parar();

        timeline = new Timeline();
        reproduciendo = true;

        long maxT = 0;

        for (Evento e : eventos) {
            if (e == null) continue;

            long t = e.gettMs();
            if (t > maxT) maxT = t;

            KeyFrame kf = new KeyFrame(Duration.millis(t), ae -> ejecutarEvento(e));
            timeline.getKeyFrames().add(kf);
        }

        KeyFrame fin = new KeyFrame(Duration.millis(maxT + 30), ae -> {
            parar();
            if (onFinish != null) Platform.runLater(onFinish);
        });
        timeline.getKeyFrames().add(fin);

        timeline.playFromStart();
    }

    public void parar() {
        reproduciendo = false;

        if (timeline != null) {
            timeline.stop();
            timeline.getKeyFrames().clear();
            timeline = null;
        }
    }

    private void ejecutarEvento(Evento evento) {
        if (evento == null) return;

        if (evento.getTipoEvento() == Evento.TipoEvento.SILENCIO) {
            return;
        }

        Sonido s = evento.getSonido();
        if (s == null) return;

        if (s.getTipo() == Sonido.TipoSonido.MIDI) {
            Integer nota = s.getNotaMidi();
            if (nota == null) return;
            midi.reproducirInstrumento(nota);
            return;
        }

        if (s.getTipo() == Sonido.TipoSonido.ARCHIVO) {
            String ruta = s.getRutaArchivo();
            if (ruta == null || ruta.isBlank()) return;
            ReproductorAudioHelper.reproducirAudio(ruta);
        }
    }

    public void close() {
        parar();
        midi.close();
    }
}
