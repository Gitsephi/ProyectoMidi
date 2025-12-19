package drumapp.ui;

import drumapp.dao.impl.DrumKitDaoSqlite;
import drumapp.modelo.DrumKit;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class VistaSeleccionKit {

	private final DrumKitDaoSqlite drumkitdao = new DrumKitDaoSqlite();
	private final TableView<DrumKit> tablaDrumkit = new TableView<>();
	private final Stage stage;

	public VistaSeleccionKit(Stage stage) {
		this.stage = stage;

		Label lSelecKit = new Label("Selecciona un kit:");

		//Tabla 
		TableColumn<DrumKit, String> colNombre = new TableColumn<>("Nombre");
		colNombre.setPrefWidth(300);
		colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
		tablaDrumkit.getColumns().add(colNombre);

		cargarKits();

		//Botones 
		Button btnNuevo = new Button("Nuevo Kit");
		Button btnEditar = new Button("Editar Kit");
		Button btnEliminar = new Button("Eliminar Kit");
		Button btnTocar = new Button("Tocar Kit");
		Button btnSonidos = new Button("Sonidos");

		// Al inicio los deshabilito(Isidoro)
		btnEditar.setDisable(true);
		btnEliminar.setDisable(true);
		btnTocar.setDisable(true);

		// Deshabilito cuando es necesario
		tablaDrumkit.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
			boolean haySeleccion = (newSel != null);
			btnEditar.setDisable(!haySeleccion);
			btnEliminar.setDisable(!haySeleccion);
			btnTocar.setDisable(!haySeleccion);
		});

		// ACCIONES//

		btnNuevo.setOnAction(e -> crearKit());

		btnEditar.setOnAction(e -> {
			DrumKit kitSeleccionado = obtenerKitSeleccionado();
			if (kitSeleccionado == null)
				return;

			try {
				DrumKit completo = drumkitdao.obtener(kitSeleccionado.getIdKit());
				if (completo != null) {
					new VistaConfigurarKit(stage, completo);
				}
			} catch (Exception ex) {
				ex.printStackTrace();
				new Alert(Alert.AlertType.ERROR, "Error cargando el kit para editar.").showAndWait();
			}
		});

		btnEliminar.setOnAction(e -> {
			DrumKit kitSeleccionado = obtenerKitSeleccionado();
			if (kitSeleccionado == null)
				return;

			Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
			confirm.setTitle("Confirmar eliminación");
			confirm.setHeaderText("¿Eliminar el kit \"" + kitSeleccionado.getNombre() + "\"?");
			confirm.setContentText("Esta acción no se puede deshacer.");

			var res = confirm.showAndWait();
			if (res.isPresent() && res.get() == ButtonType.OK) {
				try {
					drumkitdao.borrar(kitSeleccionado.getIdKit());
					cargarKits();
					tablaDrumkit.getSelectionModel().clearSelection(); // evita selección fantasma
				} catch (Exception ex) {
					ex.printStackTrace();
					new Alert(Alert.AlertType.ERROR, "Error eliminando el kit.").showAndWait();
				}
			}
		});

		btnTocar.setOnAction(e -> {
			DrumKit kitSeleccionado = obtenerKitSeleccionado();
			if (kitSeleccionado == null)
				return;

			try {
				DrumKit completo = drumkitdao.obtener(kitSeleccionado.getIdKit());

				if (completo == null) {
					new Alert(Alert.AlertType.ERROR, "No se ha podido cargar el kit.").showAndWait();
					return;
				}

				if (completo.getMapeos() == null || completo.getMapeos().isEmpty()) {
					new Alert(Alert.AlertType.ERROR, "El kit no tiene teclas asignadas.").showAndWait();
					return;
				}

				new VistaTocar(stage, completo);

			} catch (Exception ex) {
				ex.printStackTrace();
				new Alert(Alert.AlertType.ERROR, "Error cargando el kit para tocar.").showAndWait();
			}
		});

		btnSonidos.setOnAction(e -> new VistaSonidos(stage));

		// LAYOUT
		HBox hbox = new HBox(10, btnNuevo, btnEditar, btnEliminar, btnTocar, btnSonidos);
		hbox.setPadding(new Insets(10));

		VBox root = new VBox(10, lSelecKit, tablaDrumkit, hbox);
		root.setPadding(new Insets(10));

		Scene scene = new Scene(root, 600, 400);
		stage.setScene(scene);
		stage.setTitle("Selección de Kit");
		stage.show();
	}

	private void crearKit() {
		TextInputDialog dialogo = new TextInputDialog();
		dialogo.setTitle("Nuevo Kit");
		dialogo.setHeaderText("Crear nuevo kit");
		dialogo.setContentText("Nombre del kit:");

		var res = dialogo.showAndWait();
		if (res.isEmpty())
			return;

		String nombre = res.get().trim();
		if (nombre.isEmpty())
			return;

		try {
			drumkitdao.crear(new DrumKit(nombre));
			cargarKits();
		} catch (Exception ex) {
			ex.printStackTrace();
			new Alert(Alert.AlertType.ERROR, "Error creando el kit.").showAndWait();
		}
	}

	private void cargarKits() {
		try {
			var listaKits = drumkitdao.listar();
			ObservableList<DrumKit> observableList = FXCollections.observableList(listaKits);
			tablaDrumkit.setItems(observableList);
		} catch (Exception e) {
			e.printStackTrace();
			new Alert(Alert.AlertType.ERROR, "Error cargando la lista de kits.").showAndWait();
		}
	}

	private DrumKit obtenerKitSeleccionado() {
		return tablaDrumkit.getSelectionModel().getSelectedItem();
	}
}
