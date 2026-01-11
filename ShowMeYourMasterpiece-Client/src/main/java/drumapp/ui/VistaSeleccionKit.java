package drumapp.ui;

import drumapp.service.DrumkitService;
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
import drumapp.helpers.Navegador;
import drumapp.helpers.GestorEventos;
import drumapp.helpers.HelperDialogos;
import drumapp.helpers.HelpersGlobales;

public class VistaSeleccionKit {

	private final DrumkitService drumkitService = new DrumkitService();
	private final TableView<DrumKit> tablaDrumkit = new TableView<>();
	private final Stage stage;

	public VistaSeleccionKit(Stage stage) {
		this.stage = stage;
		GestorEventos.alOcurrir(GestorEventos.KITS_CAMBIADOS, this::cargarKits);

		Label lSelecKit = new Label("Selecciona un kit:");
		HelpersGlobales.estilizarLabelNormal(lSelecKit);

		TableColumn<DrumKit, String> colNombre = new TableColumn<>("Nombre");
		colNombre.setPrefWidth(300);
		colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
		tablaDrumkit.getColumns().add(colNombre);
		tablaDrumkit.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

		cargarKits();

		Button btnNuevo = new Button("Nuevo Kit");
		Button btnEditar = new Button("Editar Kit");
		Button btnEliminar = new Button("Eliminar Kit");
		Button btnTocar = new Button("Tocar Kit");
		Button btnSonidos = new Button("Sonidos");
		Button btnComposiciones = new Button("Composiciones");

		HelpersGlobales.estilizarBoton(btnNuevo);
		HelpersGlobales.estilizarBoton(btnEditar);
		HelpersGlobales.estilizarBoton(btnEliminar);
		HelpersGlobales.estilizarBoton(btnTocar);
		HelpersGlobales.estilizarBoton(btnSonidos);
		HelpersGlobales.estilizarBoton(btnComposiciones);

		btnEditar.setDisable(true);
		btnEliminar.setDisable(true);
		btnTocar.setDisable(true);

		tablaDrumkit.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
			boolean hayAlgoSeleccionado = (seleccionada != null);
			btnEditar.setDisable(!hayAlgoSeleccionado);
			btnEliminar.setDisable(!hayAlgoSeleccionado);
			btnTocar.setDisable(!hayAlgoSeleccionado);
		});

		btnNuevo.setOnAction(e -> crearKit());

		btnEditar.setOnAction(e -> {
			DrumKit kitSeleccionado = obtenerKitSeleccionado();
			if (kitSeleccionado == null)
				return;

			try {
				DrumKit completo = drumkitService.obtener(kitSeleccionado.getIdKit());
				if (completo != null) {
					Navegador.irConfigurarKit(stage, completo);
				}
			} catch (Exception ex) {
				ex.printStackTrace();
				HelperDialogos.error("Error", "Error cargando el kit para editar.");
			}
		});

		btnEliminar.setOnAction(e -> {
			DrumKit kitSeleccionado = obtenerKitSeleccionado();
			if (kitSeleccionado == null)
				return;

			boolean confirm = HelperDialogos.confirm("Confirmar",
					"¿Eliminar el kit \"" + kitSeleccionado.getNombre() + "\"?");
			if (confirm) {
				try {
					drumkitService.borrar(kitSeleccionado.getIdKit());

				} catch (Exception ex) {
					ex.printStackTrace();
					HelperDialogos.error("Error", "Error eliminando el kit.");
				}
			}
		});

		btnTocar.setOnAction(e -> {
			DrumKit kitSeleccionado = obtenerKitSeleccionado();
			if (kitSeleccionado == null)
				return;

			try {
				DrumKit completo = drumkitService.obtener(kitSeleccionado.getIdKit());

				if (completo == null) {
					HelperDialogos.error("Error", "No se ha podido cargar el kit.");
					return;
				}

				if (completo.getMapeos() == null || completo.getMapeos().isEmpty()) {
					HelperDialogos.error("Error", "El kit no tiene teclas asignadas.");
					return;
				}

				Navegador.irTocar(stage, completo);

			} catch (Exception ex) {
				ex.printStackTrace();
				HelperDialogos.error("Error", "Error cargando el kit para tocar.");
			}
		});

		btnSonidos.setOnAction(e -> Navegador.irSonidos(stage));
		btnComposiciones.setOnAction(e -> Navegador.irComposiciones(stage));

		HBox hbox = new HBox(10, btnNuevo, btnEditar, btnEliminar, btnTocar, btnSonidos, btnComposiciones);
		hbox.setPadding(new Insets(10));

		VBox root = new VBox(10, lSelecKit, tablaDrumkit, hbox);
		root.setPadding(new Insets(10));
		HelpersGlobales.aplicarFondoClaro(root);

		Scene scene = new Scene(root, 900, 500);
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
			drumkitService.crear(new DrumKit(nombre));

		} catch (Exception ex) {
			ex.printStackTrace();
			HelperDialogos.error("Error", "Error creando el kit.");
		}
	}

	private void cargarKits() {
		try {
			var listaKits = drumkitService.listar();
			ObservableList<DrumKit> observableList = FXCollections.observableList(listaKits);
			tablaDrumkit.setItems(observableList);
			tablaDrumkit.getSelectionModel().clearSelection();
		} catch (Exception e) {
			e.printStackTrace();
			HelperDialogos.error("Error", "Error cargando la lista de kits.");
		}
	}

	private DrumKit obtenerKitSeleccionado() {
		return tablaDrumkit.getSelectionModel().getSelectedItem();
	}
}
