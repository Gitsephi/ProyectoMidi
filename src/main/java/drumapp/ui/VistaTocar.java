package drumapp.ui;

import java.util.List;

import drumapp.audio.MidiPlayer;
import drumapp.helpers.HelperDialogos;
import drumapp.helpers.HelpersGlobales;
import drumapp.helpers.Navegador;
import drumapp.modelo.Composicion;
import drumapp.modelo.DrumKit;
import drumapp.modelo.Evento;
import drumapp.modelo.MapeoTeclado;
import drumapp.modelo.Sonido;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import drumapp.helpers.ReproductorAudioHelper;
import java.util.ArrayList;
import drumapp.service.ComposicionService;

import javafx.scene.control.TextInputDialog;

public class VistaTocar {

    private MidiPlayer midi;
    private DrumKit kit;

    private boolean grabando = false;
    private long inicioGrabacion = 0;
    private List<Evento> eventosGrabados = new ArrayList<>();

    private Button btnGrabar;
    private Button btnParar;
    private Button btnGuardar;

    private ComposicionService composicionService = new ComposicionService();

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

        btnGrabar = new Button("Grabar");
        btnParar = new Button("Parar");
        btnGuardar = new Button("Guardar");

        btnParar.setDisable(true);
        btnGuardar.setDisable(true);

        btnGrabar.setOnAction(e -> {
            grabando = true;
            eventosGrabados.clear(); 
            inicioGrabacion = System.currentTimeMillis();
            btnGrabar.setDisable(true);
            btnParar.setDisable(false);
            btnGuardar.setDisable(true);

            HelperDialogos.informacion("Grabacion", "Grabando...");
        });

        btnParar.setOnAction(e -> {
            grabando = false;
            btnGrabar.setDisable(false);
            btnParar.setDisable(true);
            btnGuardar.setDisable(eventosGrabados.isEmpty()); // Habilito solo si hay eventos

            HelperDialogos.informacion("Grabacion", "Parada");
        });

        btnGuardar.setOnAction(e -> {
            guardarComposicion();
        });

        Button btnVolver = HelpersGlobales.crearBotonVolver(stage, () -> {
            grabando = false;
            midi.close();
            Navegador.irSeleccionKit(stage);
        });

        HBox barraGrabacion = new HBox(10, btnGrabar, btnParar, btnGuardar, btnVolver);
        barraGrabacion.setPadding(new Insets(10));

        VBox raizEscena = new VBox(15, titulo, mapeos, barraGrabacion);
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

            reproducir(sonido);

            
            if (grabando) {
                long ahoraMs = System.currentTimeMillis();
                long tMs = ahoraMs - inicioGrabacion;

                
                Evento ev = Evento.sonido(tMs, 0, sonido, String.valueOf(tecla), null);
                eventosGrabados.add(ev);
                btnGuardar.setDisable(false);

            }
        });

        stage.setScene(scene);
        stage.setTitle("DrumApp - Tocar kit");
        stage.show();

        raizEscena.requestFocus();
    }

    private void reproducir(Sonido sonido) {
        if (sonido.getTipo() == Sonido.TipoSonido.MIDI && sonido.getNotaMidi() != null) {
            midi.reproducirInstrumento(sonido.getNotaMidi());
            return;
        }

        if (sonido.getTipo() == Sonido.TipoSonido.ARCHIVO && sonido.getRutaArchivo() != null) {
            ReproductorAudioHelper.reproducirAudio(sonido.getRutaArchivo());
        }
    }

    private void guardarComposicion() {
        if (eventosGrabados.isEmpty()) {
            HelperDialogos.advertencia("Aviso", "No hay eventos grabados para guardar.");
            return;
        }

        
        TextInputDialog dNombre = new TextInputDialog();
        dNombre.setTitle("Guardar composición");
        dNombre.setHeaderText("Nombre de la composición");
        dNombre.setContentText("Nombre:");

        var resNombre = dNombre.showAndWait();
        if (resNombre.isEmpty())
            return;

        String nombre = resNombre.get().trim();
        if (nombre.isEmpty()) {
            HelperDialogos.error("Error", "El nombre no puede estar vacío.");
            return;
        }

        
        TextInputDialog dTempo = new TextInputDialog("120");
        dTempo.setTitle("Guardar composición");
        dTempo.setHeaderText("Tempo (BPM)");
        dTempo.setContentText("Tempo (ej. 120):");

        var resTempo = dTempo.showAndWait();
        if (resTempo.isEmpty())
            return;

        int tempo;
        try {
            tempo = Integer.parseInt(resTempo.get().trim());
            if (tempo < 30 || tempo > 300)
                throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            HelperDialogos.error("Error", "Tempo inválido. Usa un número entre 30 y 300.");
            return;
        }

        try {
           
            Integer idKit = kit != null ? kit.getIdKit() : null;
            Composicion comp = new Composicion(nombre, tempo, idKit);
            int idComp = composicionService.crearComposicion(comp);

            
            for (Evento ev : eventosGrabados) {
                ev.setIdComposicion(idComp);
            }
            composicionService.guardarEventos(idComp, eventosGrabados);

            HelperDialogos.informacion("OK", "Composición guardada con " + eventosGrabados.size() + " eventos.");

           
            eventosGrabados.clear();

            btnGuardar.setDisable(true);
            btnParar.setDisable(true);
            btnGrabar.setDisable(false);
            grabando = false;

        } catch (Exception ex) {
            ex.printStackTrace();
            HelperDialogos.error("Error", "No se pudo guardar la composición.");
        }
    }
}