package drumapp.ui;

import drumapp.audio.MidiPlayer;
import drumapp.dao.impl.SonidoDaoSqlite;
import drumapp.helpers.HelpersGlobales;
import drumapp.modelo.Sonido;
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

import javax.sound.sampled.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sound.sampled.Clip;

public class VistaSonidos {

	private Stage stage;
	private SonidoDaoSqlite daoSonido = new SonidoDaoSqlite();
	private TableView<Sonido> tablaSonidos = new TableView<>();

	
	private final MidiPlayer midi = new MidiPlayer();
	private Clip clipActual; // para parar el anterior si vuelves a darle play

	
	private final Image imgReproducir = HelpersGlobales.cargarImagen("/Iconos/Reproductor.png");

	 public VistaSonidos(Stage stage) {
	        this.stage = stage;

	        Label titulo = new Label("Lista de sonidos");
	        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

	        // Columnas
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

	        // Columna PLAY (icono por fila)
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

	                // Opcional.. deshabilitar play si es ARCHIVO y no hay ruta
	                Sonido s = getTableView().getItems().get(getIndex());
	                boolean disable = (s.getTipo() == Sonido.TipoSonido.ARCHIVO) &&
	                        (s.getRutaArchivo() == null || s.getRutaArchivo().isBlank());
	                btnPlay.setDisable(disable);

	                setGraphic(btnPlay);
	            }
	        });

	        tablaSonidos.getColumns().addAll(colNombre, colTipo, colNota, colRuta, colPlay);
	        cargarSonidos();

	        // Botones
	        Button btnNuevoMidi = new Button("Nuevo Sonido MIDI");
	        btnNuevoMidi.setOnAction(e -> crearSonidoMidi());

	        Button btnEliminar = new Button("Eliminar Sonido");
	        btnEliminar.setOnAction(e -> eliminarSonido());

	        Button btnImportar = new Button("Importar Sonido");
	        btnImportar.setOnAction(e -> importarSonido());

	        // Con el helper
	        
	        Button btnVolver = HelpersGlobales.crearBotonVolver(stage, () -> {
	            pararClip();
	            midi.close();
	        });

	        HBox botones = new HBox(10, btnNuevoMidi, btnEliminar, btnVolver, btnImportar);
	        botones.setPadding(new Insets(10));

	        VBox raiz = new VBox(10, titulo, tablaSonidos, botones);
	        raiz.setPadding(new Insets(10));

	        Scene escena = new Scene(raiz, 700, 450);
	        stage.setTitle("DrumApp - Sonidos");
	        stage.setScene(escena);
	        stage.show();
	    }

	 //metodos

	private void cargarSonidos() {
		try {
			var listaSonidos = daoSonido.listar();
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
			new Alert(Alert.AlertType.ERROR, "La nota debe ser un número entre 0 y 127").showAndWait();
			return;
		}

		Sonido nuevo = new Sonido(nombre, nota, false);

		try {
			daoSonido.crear(nuevo);
			cargarSonidos();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void eliminarSonido() {
		Sonido seleccionado = tablaSonidos.getSelectionModel().getSelectedItem();

		if (seleccionado == null) {
			new Alert(Alert.AlertType.ERROR, "Selecciona un sonido para eliminar.").showAndWait();
			return;
		}

		Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
		confirm.setTitle("Eliminar sonido");
		confirm.setHeaderText("¿Eliminar el sonido \"" + seleccionado.getNombre() + "\"?");
		confirm.setContentText("Esta acción no se puede deshacer.");

		var res = confirm.showAndWait();
		if (res.isPresent() && res.get() == ButtonType.OK) {
			try {
				daoSonido.borrar(seleccionado.getIdSonido());
				cargarSonidos();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	private void importarSonido() { // mi metodo para sonidos locales
	    FileChooser fileChooser = new FileChooser();
	    fileChooser.setTitle("Selecciona un archivo de sonido");
	    fileChooser.getExtensionFilters().add(
	        new FileChooser.ExtensionFilter("Archivos de sonido", "*.wav", "*.mp3")
	    );

	    File archivo = fileChooser.showOpenDialog(stage);
	    if (archivo == null) return;

	    try {
	        TextInputDialog dialogo = new TextInputDialog();
	        dialogo.setTitle("Nombre del sonido");
	        dialogo.setHeaderText("Introduce un nombre para el sonido");
	        dialogo.setContentText("Nombre:");

	        var res = dialogo.showAndWait();
	        if (res.isEmpty()) return; // canceló

	        String nombre = res.get().trim();
	        if (nombre.isEmpty()) {
	            new Alert(Alert.AlertType.ERROR, "El nombre no puede estar vacío").showAndWait();
	            return;
	        }

	        Path carpetaSonidosPropios = Path.of("sonidosPropios");
	        Files.createDirectories(carpetaSonidosPropios); // por si ya existe no falla
	        String nombreFinal = System.currentTimeMillis() + "_" + archivo.getName();
	        Path archivoFinal = carpetaSonidosPropios.resolve(nombreFinal);

	        Files.copy(archivo.toPath(), archivoFinal); 

	        String rutaRelativa = "sonidosPropios/" + nombreFinal;
	        Sonido nuevo = new Sonido(nombre, rutaRelativa, false);

	        daoSonido.crear(nuevo);
	        cargarSonidos();

	        new Alert(Alert.AlertType.INFORMATION, "Sonido importado correctamente").showAndWait();

	    } catch (Exception e) {
	        e.printStackTrace();
	        new Alert(Alert.AlertType.ERROR, "Error importando sonido: " + e.getMessage()).showAndWait();
	    }
	}

	
	 private void reproducirSonido(Sonido s) {
	        try {
	            if (s == null) return;

	            if (s.getTipo() == Sonido.TipoSonido.MIDI) {
	                if (s.getNotaMidi() == null) {
	                    new Alert(Alert.AlertType.WARNING, "Este sonido MIDI no tiene nota asignada").showAndWait();
	                    return;
	                }
	                midi.reproducirInstrumento(s.getNotaMidi());
	                return;
	            }

	            // ARCHIVO
	            String ruta = s.getRutaArchivo();
	            if (ruta == null || ruta.isBlank()) {
	                new Alert(Alert.AlertType.WARNING, "Este sonido no tiene ruta de archivo").showAndWait();
	                return;
	            }

	            reproducirWav(ruta);

	        } catch (Exception ex) {
	            ex.printStackTrace();
	            new Alert(Alert.AlertType.ERROR, "No se pudo reproducir el sonido").showAndWait();
	        }
	    }

	    private void reproducirWav(String rutaRelativa) throws Exception {
	        pararClip();

	        File archivo = new File(rutaRelativa);
	        if (!archivo.exists()) {
	            new Alert(Alert.AlertType.ERROR, "No existe el archivo:\n" + rutaRelativa).showAndWait();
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
	
	

