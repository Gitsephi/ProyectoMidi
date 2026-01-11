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
import javafx.scene.layout.StackPane;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import drumapp.helpers.ReproductorAudioHelper;
import java.util.ArrayList;
import drumapp.service.ComposicionService;

import javafx.scene.control.TextInputDialog;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Spinner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class VistaTocar {

	private MidiPlayer midi;
	private DrumKit kit;

	private boolean grabando = false;
	private long inicioGrabacion = 0;
	private List<Evento> eventosGrabados = new ArrayList<>();

	private Button btnGrabar;
	private Button btnParar;
	private Button btnGuardar;
	private Button btnSilenciar;
	private Spinner<Integer> spinnerTempo; // Selector de BPM
	private CheckBox checkMetronomo; // Checkbox para activar/desactivar sonido
	private ScheduledExecutorService scheduler; // Para el metrónomo

	private ComposicionService composicionService = new ComposicionService();

	public VistaTocar(Stage stage, DrumKit kit) {
		this.kit = kit;
		this.midi = new MidiPlayer();

		// Precargo todos los sonidos tipo ARCHIVO del kit para reducir latencia
		precargarSonidosDelKit();

		Label titulo = new Label("Tocando kit: " + kit.getNombre());
		HelpersGlobales.estilizarLabelTitulo(titulo);

		StringBuilder sb = new StringBuilder("Teclas asignadas:\n\n");

		for (MapeoTeclado m : kit.getMapeos()) {
			Sonido s = m.getSonido();
			sb.append(m.getTecla()).append("   →   ").append(s != null ? s.getNombre() : "Sin sonido").append("\n");
		}

		Label mapeos = new Label(sb.toString());
		mapeos.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 15px; -fx-text-fill: black;");

		// Configuración del Metrónomo (BPM)

		Label lblBpm = new Label("BPM:");
		HelpersGlobales.estilizarLabelNormal(lblBpm);
		lblBpm.setStyle(lblBpm.getStyle() + " -fx-font-weight: bold;");
		// logo
		spinnerTempo = new Spinner<>(30, 300, 120);
		spinnerTempo.setEditable(true);
		spinnerTempo.setStyle("-fx-font-family: 'Segoe UI';");

		checkMetronomo = new CheckBox("Metrónomo");
		checkMetronomo.setSelected(true); // Activado por defecto
		checkMetronomo.setStyle("-fx-text-fill: black; -fx-font-size: 14px; -fx-font-family: 'Segoe UI';");

		btnGrabar = new Button("Grabar");
		HelpersGlobales.estilizarBoton(btnGrabar);

		btnParar = new Button("Parar");
		HelpersGlobales.estilizarBoton(btnParar);

		btnGuardar = new Button("Guardar");
		HelpersGlobales.estilizarBoton(btnGuardar);

		btnSilenciar = new Button("Silenciar");
		HelpersGlobales.estilizarBoton(btnSilenciar);
		btnSilenciar.setOnAction(e -> ReproductorAudioHelper.detenerTodo());

		btnParar.setDisable(true);
		btnGuardar.setDisable(true);

		btnGrabar.setOnAction(e -> {
			grabando = true;
			eventosGrabados.clear();
			inicioGrabacion = System.currentTimeMillis();
			btnGrabar.setDisable(true);
			btnParar.setDisable(false);
			btnGuardar.setDisable(true);
			spinnerTempo.setDisable(true); // Bloquear cambios de tempo mientras graba

			iniciarMetronomo();

			HelperDialogos.informacion("Grabacion", "Grabando...");
		});

		btnParar.setOnAction(e -> {
			grabando = false;
			detenerMetronomo();
			ReproductorAudioHelper.detenerTodo();

			btnGrabar.setDisable(false);
			btnParar.setDisable(true);
			spinnerTempo.setDisable(false); // Desbloquear
			btnGuardar.setDisable(eventosGrabados.isEmpty()); // Habilito solo si hay eventos

			HelperDialogos.informacion("Grabacion", "Parada");
		});

		btnGuardar.setOnAction(e -> {
			guardarComposicion();
		});

		Button btnVolver = HelpersGlobales.crearBotonVolver(stage, () -> {
			grabando = false;
			detenerMetronomo();
			midi.close();
			ReproductorAudioHelper.detenerTodo();
			Navegador.irSeleccionKit(stage);
		});
		HelpersGlobales.estilizarBoton(btnVolver);

		HBox barraControl = new HBox(10, lblBpm, spinnerTempo, checkMetronomo, btnGrabar, btnParar, btnGuardar,
				btnSilenciar,
				btnVolver);
		barraControl.setPadding(new Insets(10));
		barraControl.setStyle("-fx-alignment: center-left;");

		VBox raizEscena = new VBox(15, titulo, mapeos, barraControl);
		raizEscena.setStyle("-fx-padding: 20; -fx-background-color: transparent;");
		raizEscena.setFocusTraversable(true);

		StackPane root = new StackPane();
		HelpersGlobales.aplicarFondoClaro(root);
		try {
			Image imagenLogo = new Image(getClass().getResourceAsStream("/drumapp/ui/logo.png"));
			ImageView vistaLogo = new ImageView(imagenLogo);

			vistaLogo.fitWidthProperty().bind(root.widthProperty());
			vistaLogo.fitHeightProperty().bind(root.heightProperty());

			vistaLogo.setPreserveRatio(false);

			vistaLogo.setOpacity(0.05);

			root.getChildren().add(vistaLogo);
		} catch (Exception e) {
			System.out.println("No se pudo cargar el logo de fondo");
		}

		root.getChildren().add(raizEscena);

		Scene scene = new Scene(root, 900, 550);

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
				long tMs = ahoraMs - inicioGrabacion; // calculo el tiempo

				Evento ev = Evento.sonido(tMs, 0, sonido, String.valueOf(tecla), null); // creo el evento de tiempo
				eventosGrabados.add(ev);
				btnGuardar.setDisable(false);

			}
		});

		stage.setScene(scene);
		stage.setTitle("Tocar kit");
		stage.show();

		raizEscena.requestFocus();
	}

	private void precargarSonidosDelKit() {
		for (MapeoTeclado m : kit.getMapeos()) {
			Sonido s = m.getSonido();
			if (s != null && s.getTipo() == Sonido.TipoSonido.ARCHIVO && s.getRutaArchivo() != null) {
				ReproductorAudioHelper.precargarAudio(s.getRutaArchivo());
			}
		}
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

	private void iniciarMetronomo() {
		int bpm = spinnerTempo.getValue();
		long intervaloMs = 60000 / bpm;

		scheduler = Executors.newSingleThreadScheduledExecutor();
		scheduler.scheduleAtFixedRate(() -> {

			if (checkMetronomo.isSelected()) {
				midi.reproducirInstrumento(37);
			}
		}, 0, intervaloMs, TimeUnit.MILLISECONDS);
	}

	private void detenerMetronomo() {
		if (scheduler != null && !scheduler.isShutdown()) {
			scheduler.shutdownNow();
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

		int tempo = spinnerTempo.getValue();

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
			spinnerTempo.setDisable(false);
			grabando = false;

		} catch (Exception ex) {
			ex.printStackTrace();
			HelperDialogos.error("Error", "No se pudo guardar la composición.");
		}
	}
}