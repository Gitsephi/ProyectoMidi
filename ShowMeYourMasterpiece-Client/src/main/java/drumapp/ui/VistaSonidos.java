package drumapp.ui;

import drumapp.audio.MidiPlayer;

import drumapp.helpers.HelpersGlobales;
import drumapp.modelo.Sonido;
import drumapp.service.SonidoService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import drumapp.helpers.GestorEventos;
import drumapp.helpers.HelperDialogos;

import javax.sound.sampled.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sound.sampled.Clip;

public class VistaSonidos {

	private Stage stage;
	private SonidoService sonidoService = new SonidoService();
	private TableView<Sonido> tablaSonidos = new TableView<>();

	private final MidiPlayer midi = new MidiPlayer();
	private Clip clipActual; // para parar el anterior si vuelves a darle play

	private final Image imgReproducir = HelpersGlobales.cargarImagen("/Iconos/Reproductor.png");

	public VistaSonidos(Stage stage) {
		this.stage = stage;
		GestorEventos.alOcurrir(GestorEventos.SONIDOS_CAMBIADOS, this::cargarSonidos);

		Label titulo = new Label("Lista de sonidos");
		HelpersGlobales.estilizarLabelTitulo(titulo);

		TableColumn<Sonido, String> colNombre = new TableColumn<>("Nombre");
		TableColumn<Sonido, Sonido.TipoSonido> colTipo = new TableColumn<>("Tipo");
		TableColumn<Sonido, Integer> colNota = new TableColumn<>("Nota MIDI");
		TableColumn<Sonido, String> colRuta = new TableColumn<>("Ruta archivo");

		colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
		colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
		colNota.setCellValueFactory(new PropertyValueFactory<>("notaMidi"));
		colRuta.setCellValueFactory(new PropertyValueFactory<>("rutaArchivo"));

		colNombre.setPrefWidth(180);
		colTipo.setPrefWidth(90);
		colNota.setPrefWidth(90);
		colRuta.setPrefWidth(180);

		TableColumn<Sonido, Void> colPlay = new TableColumn<>("");
		colPlay.setPrefWidth(60);
		colPlay.setCellFactory(tc -> new TableCell<>() {

			private final ImageView imageView = new ImageView(imgReproducir);
			private final Button btnPlay = new Button();

			{
				imageView.setFitWidth(18);
				imageView.setFitHeight(18);
				imageView.setPreserveRatio(true);

				btnPlay.setGraphic(imageView);
				btnPlay.setStyle("-fx-background-color: transparent;");
				btnPlay.setFocusTraversable(false);

				btnPlay.setOnAction(e -> {
					Sonido s = getTableView().getItems().get(getIndex());
					reproducirSonido(s);
				});
			}

			@Override
			protected void updateItem(Void item, boolean empty) {
				super.updateItem(item, empty);

				if (empty) {
					setGraphic(null);
					return;
				}

				Sonido s = getTableView().getItems().get(getIndex());
				boolean disable = (s.getTipo() == Sonido.TipoSonido.ARCHIVO) &&
						(s.getRutaArchivo() == null || s.getRutaArchivo().isBlank());
				btnPlay.setDisable(disable);

				setGraphic(btnPlay);
			}
		});

		tablaSonidos.getColumns().addAll(colNombre, colTipo, colNota, colRuta, colPlay);
		tablaSonidos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		cargarSonidos();

		Button btnNuevoMidi = new Button("Nuevo Sonido MIDI");
		HelpersGlobales.estilizarBoton(btnNuevoMidi);
		btnNuevoMidi.setOnAction(e -> crearSonidoMidi());

		Button btnEliminar = new Button("Eliminar Sonido");
		HelpersGlobales.estilizarBoton(btnEliminar);
		btnEliminar.setOnAction(e -> eliminarSonido());

		Button btnImportar = new Button("Importar Sonido");
		HelpersGlobales.estilizarBoton(btnImportar);
		btnImportar.setOnAction(e -> importarSonido());

		Button btnVolver = HelpersGlobales.crearBotonVolver(stage, () -> {
			pararClip();
			midi.close();
		});
		HelpersGlobales.estilizarBoton(btnVolver);

		HBox botones = new HBox(10, btnNuevoMidi, btnEliminar, btnVolver, btnImportar);
		botones.setPadding(new Insets(10));

		VBox raiz = new VBox(10, titulo, tablaSonidos, botones);
		raiz.setPadding(new Insets(10));
		HelpersGlobales.aplicarFondoClaro(raiz);

		Scene escena = new Scene(raiz, 900, 500);
		stage.setTitle("Sonidos");
		stage.setScene(escena);
		stage.show();
	}

	private void cargarSonidos() {
		try {
			var listaSonidos = sonidoService.listar();
			tablaSonidos.setItems(FXCollections.observableList(listaSonidos));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void crearSonidoMidi() {

		TextInputDialog dialogoNombre = new TextInputDialog();
		dialogoNombre.setTitle("Nuevo Sonido MIDI");
		dialogoNombre.setHeaderText("Crear nuevo sonido MIDI");
		dialogoNombre.setContentText("Nombre del sonido:");

		var resNombre = dialogoNombre.showAndWait();
		if (resNombre.isEmpty())
			return;

		String nombre = resNombre.get().trim();
		if (nombre.isEmpty())
			return;

		TextInputDialog dialogoNota = new TextInputDialog();
		dialogoNota.setTitle("Nota MIDI");
		dialogoNota.setHeaderText("Introduce una nota MIDI");
		dialogoNota.setContentText("Nota (0 - 127):");

		var resNota = dialogoNota.showAndWait();
		if (resNota.isEmpty())
			return;

		int nota;
		try {
			nota = Integer.parseInt(resNota.get());
			if (nota < 0 || nota > 127)
				throw new NumberFormatException();
		} catch (NumberFormatException ex) {
			HelperDialogos.error("Error", "La nota debe ser un número entre 0 y 127");
			return;
		}

		Sonido nuevo = new Sonido(nombre, nota, false);

		try {
			sonidoService.crear(nuevo);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void eliminarSonido() {
		Sonido seleccionado = tablaSonidos.getSelectionModel().getSelectedItem();

		if (seleccionado == null) {
			HelperDialogos.error("Error", "Selecciona un sonido para eliminar.");
			return;
		}

		boolean confirm = HelperDialogos.confirm("Eliminar sonido",
				"¿Eliminar el sonido \"" + seleccionado.getNombre() + "\"?");
		if (confirm) {
			try {
				sonidoService.borrar(seleccionado.getIdSonido());
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	private void importarSonido() {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Selecciona un archivo de sonido");
		fileChooser.getExtensionFilters().add(
				new FileChooser.ExtensionFilter("Archivos de sonido", "*.wav", "*.mp3"));

		File archivo = fileChooser.showOpenDialog(stage);
		if (archivo == null)
			return;

		try {
			TextInputDialog dialogo = new TextInputDialog();
			dialogo.setTitle("Nombre del sonido");
			dialogo.setHeaderText("Introduce un nombre para el sonido");
			dialogo.setContentText("Nombre:");

			var res = dialogo.showAndWait();
			if (res.isEmpty())
				return;

			String nombre = res.get().trim();
			if (nombre.isEmpty()) {
				HelperDialogos.error("Error", "El nombre no puede estar vacío");
				return;
			}

			Path carpetaSonidosPropios = Path.of("sonidosPropios");
			Files.createDirectories(carpetaSonidosPropios); // por si ya existe no falla
			String nombreFinal = System.currentTimeMillis() + "_" + archivo.getName();
			Path archivoFinal = carpetaSonidosPropios.resolve(nombreFinal);

			Files.copy(archivo.toPath(), archivoFinal);

			String rutaRelativa = "sonidosPropios/" + nombreFinal;
			Sonido nuevo = new Sonido(nombre, rutaRelativa, false);

			sonidoService.crear(nuevo);

			HelperDialogos.informacion("Información", "Sonido importado correctamente");

		} catch (Exception e) {
			e.printStackTrace();
			HelperDialogos.error("Error", "Error importando sonido: " + e.getMessage());
		}
	}

	private void reproducirSonido(Sonido s) {
		try {
			if (s == null)
				return;

			if (s.getTipo() == Sonido.TipoSonido.MIDI) {
				if (s.getNotaMidi() == null) {
					HelperDialogos.advertencia("Advertencia", "Este sonido MIDI no tiene nota asignada");
					return;
				}
				midi.reproducirInstrumento(s.getNotaMidi());
				return;
			}

			String ruta = s.getRutaArchivo();
			if (ruta == null || ruta.isBlank()) {
				HelperDialogos.advertencia("Advertencia", "Este sonido no tiene ruta de archivo");
				return;
			}

			reproducirWav(ruta);

		} catch (Exception ex) {
			ex.printStackTrace();
			HelperDialogos.error("Error", "No se pudo reproducir el sonido");
		}
	}

	private void reproducirWav(String rutaRelativa) throws Exception {
		pararClip();

		File archivo = new File(rutaRelativa);
		if (!archivo.exists()) {
			HelperDialogos.error("Error", "No existe el archivo:\n" + rutaRelativa);
			return;
		}

		AudioInputStream audio = AudioSystem.getAudioInputStream(archivo);
		clipActual = AudioSystem.getClip();
		clipActual.open(audio);
		clipActual.start();
	}

	private void pararClip() {
		try {
			if (clipActual != null) {
				clipActual.stop();
				clipActual.close();
				clipActual = null;
			}
		} catch (Exception ignored) {
		}
	}
}
