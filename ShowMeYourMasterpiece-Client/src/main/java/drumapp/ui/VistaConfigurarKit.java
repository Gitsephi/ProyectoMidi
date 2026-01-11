package drumapp.ui;

import drumapp.helpers.Navegador;
import drumapp.helpers.HelperDialogos;
import drumapp.helpers.HelpersGlobales;
import drumapp.helpers.GestorEventos;
import drumapp.modelo.DrumKit;
import drumapp.modelo.MapeoTeclado;
import drumapp.modelo.Sonido;
import drumapp.service.DrumkitService;
import drumapp.service.SonidoService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class VistaConfigurarKit {

    private final Stage stage;
    private final DrumKit kit;

    private final DrumkitService drumkitService = new DrumkitService();
    private final SonidoService sonidoService = new SonidoService();

    private final TableView<MapeoTeclado> tablaMapeos = new TableView<>();
    private ObservableList<MapeoTeclado> observableMapeos;

    private final ComboBox<Sonido> comboSonidos = new ComboBox<>();

    public VistaConfigurarKit(Stage stage, DrumKit kit) {
        this.stage = stage;
        this.kit = kit;

        GestorEventos.alOcurrir(GestorEventos.KITS_CAMBIADOS, this::cargarMapeos);
        GestorEventos.alOcurrir(GestorEventos.SONIDOS_CAMBIADOS, () -> cargarComboSonidos(comboSonidos));

        Label titulo = new Label("Configurar Kit: " + kit.getNombre());
        HelpersGlobales.estilizarLabelTitulo(titulo);

        TableColumn<MapeoTeclado, String> colTecla = new TableColumn<>("Tecla");
        colTecla.setPrefWidth(80);
        colTecla.setCellValueFactory(cd -> new SimpleStringProperty(String.valueOf(cd.getValue().getTecla())));

        TableColumn<MapeoTeclado, String> colSonido = new TableColumn<>("Sonido");
        colSonido.setPrefWidth(340);
        colSonido.setCellValueFactory(cd -> {
            Sonido s = cd.getValue().getSonido();
            return new SimpleStringProperty(s != null ? s.getNombre() : "");
        });

        tablaMapeos.getColumns().addAll(colTecla, colSonido);
        cargarMapeos();

        TextField txtTecla = new TextField();
        txtTecla.setPromptText("Tecla");
        txtTecla.setPrefWidth(60);

        txtTecla.textProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null && seleccionada.length() > 1) {
                txtTecla.setText(seleccionada.substring(0, 1));
            }
        });

        comboSonidos.setPromptText("Selecciona sonido");
        cargarComboSonidos(comboSonidos);

        comboSonidos.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Sonido item, boolean vacio) {
                super.updateItem(item, vacio);
                setText((vacio || item == null) ? "" : item.getNombre());
            }
        });
        comboSonidos.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Sonido item, boolean vacio) {
                super.updateItem(item, vacio);
                setText((vacio || item == null) ? "" : item.getNombre());
            }
        });

        Button btnAnadir = new Button("Añadir");
        HelpersGlobales.estilizarBoton(btnAnadir);
        Button btnEliminar = new Button("Eliminar selección");
        HelpersGlobales.estilizarBoton(btnEliminar);
        btnEliminar.setDisable(true);

        tablaMapeos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            boolean hayAlgoSeleccionado = (seleccionada != null);
            btnEliminar.setDisable(!hayAlgoSeleccionado);
        });

        btnAnadir.setOnAction(e -> {
            String textoTecla = txtTecla.getText();
            Sonido sonidoSel = comboSonidos.getValue();

            if (textoTecla == null || textoTecla.trim().isEmpty() || sonidoSel == null) {
                HelperDialogos.error("Error", "Debes introducir una tecla y seleccionar un sonido.");
                return;
            }

            char tecla = Character.toUpperCase(textoTecla.trim().charAt(0));

            try {
                drumkitService.anadirMapeo(kit.getIdKit(), tecla, sonidoSel, null);
                cargarMapeos();
                txtTecla.clear();
                comboSonidos.getSelectionModel().clearSelection();
            } catch (IllegalArgumentException ex) {
                HelperDialogos.error("Error", ex.getMessage());
            } catch (Exception ex) {
                ex.printStackTrace();
                HelperDialogos.error("Error", "No se pudo añadir el mapeo.");
            }
        });

        btnEliminar.setOnAction(e -> {
            MapeoTeclado mSel = tablaMapeos.getSelectionModel().getSelectedItem();
            if (mSel == null)
                return;

            boolean confirm = HelperDialogos.confirm("Confirmar", "¿Eliminar la tecla " + mSel.getTecla() + "?");
            if (!confirm)
                return;

            try {
                drumkitService.borrarMapeo(mSel.getIdMapeo());
                cargarMapeos();
            } catch (Exception ex) {
                ex.printStackTrace();
                HelperDialogos.error("Error", "No se pudo eliminar el mapeo.");
            }
        });

        Label lblTecla = new Label("Tecla:");
        HelpersGlobales.estilizarLabelNormal(lblTecla);
        Label lblSonido = new Label("Sonido:");
        HelpersGlobales.estilizarLabelNormal(lblSonido);

        HBox hForm = new HBox(10,
                lblTecla, txtTecla,
                lblSonido, comboSonidos,
                btnAnadir, btnEliminar);
        hForm.setPadding(new Insets(10));

        Button btnVolver = new Button("Volver");
        HelpersGlobales.estilizarBoton(btnVolver);
        btnVolver.setOnAction(e -> Navegador.irSeleccionKit(stage));

        VBox root = new VBox(10, titulo, tablaMapeos, hForm, btnVolver);
        root.setPadding(new Insets(10));
        HelpersGlobales.aplicarFondoClaro(root);

        Scene scene = new Scene(root, 900, 500);
        stage.setScene(scene);
        stage.setTitle("Configurar Kit");
        stage.show();
    }

    private void cargarMapeos() {
        try {
            var lista = drumkitService.listarMapeos(kit.getIdKit());
            observableMapeos = FXCollections.observableList(lista);
            tablaMapeos.setItems(observableMapeos);
        } catch (Exception e) {
            HelperDialogos.error("Error", "Error al cargar los mapeos");
            e.printStackTrace();
        }
    }

    private void cargarComboSonidos(ComboBox<Sonido> combo) {
        try {
            var lista = sonidoService.listar();
            combo.setItems(FXCollections.observableList(lista));
        } catch (Exception e) {
            e.printStackTrace();
            HelperDialogos.error("Error", "Error al cargar los sonidos.");
        }
    }
}
