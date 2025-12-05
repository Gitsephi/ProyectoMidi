package drumapp.ui;

import drumapp.modelo.DrumKit;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import drumapp.dao.impl.DrumKitDaoSqlite;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.scene.layout.HBox;
import javafx.scene.control.Button;
import javafx.geometry.Insets;

import javafx.scene.control.TextInputDialog;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class VistaSeleccionKit {

	private DrumKitDaoSqlite drumkitdao = new DrumKitDaoSqlite();
	private TableView<DrumKit> tablaDrumkit = new TableView<>();
	private Stage stage;

	public VistaSeleccionKit(Stage stage) {
		this.stage = stage;
		Label lSelecKit = new Label("Selecciona un kit:");

		TableColumn<DrumKit, String> colNombre = new TableColumn<>("Nombre");
		colNombre.setPrefWidth(300);
		colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

		tablaDrumkit.getColumns().add(colNombre);

		cargarKits(); // Asi cargo los kits al iniciar la vista

		Button btnNuevo = new Button("Nuevo Kit");

		btnNuevo.setOnAction(e -> {

			TextInputDialog dialogo = new TextInputDialog();
			dialogo.setTitle("Nuevo Kit");
			dialogo.setHeaderText("Crear nuevo kit:");
			dialogo.setContentText("Nombre del kit:");

			var resultadoCrear = dialogo.showAndWait(); // mostramos el dialogo y esperamos la respuesta
			if (resultadoCrear.isPresent()) {
				String nombre = resultadoCrear.get();

				DrumKit nuevoKit = new DrumKit(nombre);

				if (!nombre.trim().isEmpty()) {
					try {
						drumkitdao.crear(nuevoKit);
						cargarKits();
					} catch (Exception en) {
						en.printStackTrace();
					}
				}
			}
		});

		Button btnEditar = new Button("Editar Kit");
		btnEditar.setOnAction(e -> {
			DrumKit kitSeleccionado = obtenerKitSeleccionado();
			if (kitSeleccionado == null) {
				Alert alerta = new Alert(Alert.AlertType.ERROR);
				alerta.setTitle("Editar Kit");
				alerta.setHeaderText("");
				alerta.setContentText("Selecciona un kit para editar.");
				alerta.showAndWait();
				return;
			}
			try {

				DrumKit completo = drumkitdao.obtener(kitSeleccionado.getIdKit());
				if (completo == null) {
					return;
				}
				new VistaConfigurarKit(this.stage, completo);

			} catch (Exception ep) {
				ep.printStackTrace();
			}

		});

		Button btnEliminar = new Button("Eliminar Kit");

		btnEliminar.setOnAction(e -> {
			DrumKit kitSeleccionado = obtenerKitSeleccionado();

			if (kitSeleccionado == null) {
				Alert alerta = new Alert(Alert.AlertType.ERROR);
				alerta.setTitle("Error");
				alerta.setHeaderText("No se ha seleccionado ningún kit");
				alerta.setContentText("Selecciona un kit para eliminar.");
				alerta.showAndWait();
				return;
			}

			Alert alertaConfirmacion = new Alert(Alert.AlertType.CONFIRMATION);
			alertaConfirmacion.setTitle("Confirmar eliminación");
			alertaConfirmacion.setHeaderText("¿Estás seguro de eliminar el kit " + kitSeleccionado.getNombre() + "?");
			alertaConfirmacion.setContentText("Esta acción no se puede deshacer.");

			var resultadoEliminar = alertaConfirmacion.showAndWait();
			if (resultadoEliminar.isPresent() && resultadoEliminar.get() == ButtonType.OK) {
				try {
					drumkitdao.borrar(kitSeleccionado.getIdKit());
					cargarKits();
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
		});

		Button btnTocar = new Button("Tocar Kit");
		btnTocar.setOnAction(e -> {
			DrumKit kitSeleccionado = obtenerKitSeleccionado();
			if (kitSeleccionado == null) {
				Alert alerta = new Alert(Alert.AlertType.ERROR);
				alerta.setTitle("Tocar Kit");
				alerta.setHeaderText("");
				alerta.setContentText("Selecciona un kit para tocar.");
				alerta.showAndWait();
				return;
			}
			try {
				DrumKit completo = drumkitdao.obtener(kitSeleccionado.getIdKit());

				if (completo == null) {
					Alert alerta = new Alert(Alert.AlertType.ERROR);
					alerta.setTitle("Tocar Kit");
					alerta.setHeaderText("No se ha cargado el kit");
					alerta.setContentText("Sigue sin cargarse el kit");
					alerta.showAndWait();
					return;
				}

				if (completo.getMapeos() == null || completo.getMapeos().isEmpty()) {
					Alert alerta = new Alert(Alert.AlertType.ERROR);
					alerta.setTitle("Tocar Kit");
					alerta.setHeaderText("El kit no tiene teclas asignadas");
					alerta.setContentText("Debes asignar teclas al kit");
					alerta.showAndWait();
					return;
				}
				new VistaTocar(this.stage, completo);
			} catch (Exception en) {
				en.printStackTrace();
			}

		});

		Button btnSonidos = new Button("Sonidos");
		btnSonidos.setOnAction(e -> new VistaSonidos(stage));

		HBox hbox = new HBox(10, btnNuevo, btnEditar, btnEliminar, btnTocar, btnSonidos);
		hbox.setPadding(new Insets(10));

		VBox vbox = new VBox(10, lSelecKit, tablaDrumkit, hbox);
		vbox.setPadding(new Insets(10));

		Scene scene = new Scene(vbox, 600, 400);
		stage.setScene(scene);
		stage.setTitle("Selección de Kit");
		stage.show();

	}

	private void cargarKits() {
		try {
			var listaKits = drumkitdao.listar();
			ObservableList<DrumKit> observableList = FXCollections.observableList(listaKits);
			tablaDrumkit.setItems(observableList);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private DrumKit obtenerKitSeleccionado() { // obtengo el kit
		return tablaDrumkit.getSelectionModel().getSelectedItem();
	}
}
