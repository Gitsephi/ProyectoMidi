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

    public void reproducir(List<Evento> eventos, int tempo, Runnable r) {
        if (eventos == null || eventos.isEmpty())
            return;

        parar();

        timeline = new Timeline();
        reproduciendo = true;

        long duracionTotal = 0;

        for (Evento e : eventos) {
            if (e == null)
                continue;

            long momentoEvento = e.gettMs();
            if (momentoEvento > duracionTotal)
            	duracionTotal = momentoEvento;

            KeyFrame kf = new KeyFrame(Duration.millis(momentoEvento), ae -> ejecutarEvento(e)); // marca de tiempo
            timeline.getKeyFrames().add(kf);
        }

        KeyFrame finAccion = new KeyFrame(Duration.millis(duracionTotal + 30), ae -> {
            detenerReproduccion(false);
            if (r != null)
                Platform.runLater(r);
        });
        timeline.getKeyFrames().add(finAccion);

        timeline.playFromStart();
    }

    public void parar() {
        detenerReproduccion(true);
    }

    private void detenerReproduccion(boolean cortarAudio) {
        reproduciendo = false;

        if (timeline != null) {
            timeline.stop();
            timeline.getKeyFrames().clear();
            timeline = null;
        }

        if (cortarAudio) {
            ReproductorAudioHelper.detenerTodo();
        }
    }

    private void ejecutarEvento(Evento evento) {
        if (evento == null)
            return;

        if (evento.getTipoEvento() == Evento.TipoEvento.SILENCIO) {
            return;
        }

        Sonido s = evento.getSonido();
        if (s == null)
            return;

        if (s.getTipo() == Sonido.TipoSonido.MIDI) {
            Integer nota = s.getNotaMidi();
            if (nota == null)
                return;
            midi.reproducirInstrumento(nota);
            return;
        }

        if (s.getTipo() == Sonido.TipoSonido.ARCHIVO) {
            String ruta = s.getRutaArchivo();
            if (ruta == null || ruta.isBlank())
                return;
            ReproductorAudioHelper.reproducirAudio(ruta);
        }
    }

    public void close() {
        parar();
        midi.close();
    }
}
