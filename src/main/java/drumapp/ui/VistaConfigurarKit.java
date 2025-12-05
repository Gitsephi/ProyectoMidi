package drumapp.ui;

import drumapp.dao.impl.MapeoTecladoDaoSqlite;
import drumapp.dao.impl.SonidoDaoSqlite;
import drumapp.modelo.DrumKit;
import drumapp.modelo.MapeoTeclado;
import drumapp.modelo.Sonido;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;

public class VistaConfigurarKit {

    private Stage stage;

    private DrumKit kit;
    private MapeoTecladoDaoSqlite mapeoDao = new MapeoTecladoDaoSqlite();
    private SonidoDaoSqlite sonidoDao = new SonidoDaoSqlite();

    private TableView<MapeoTeclado> tablaMapeos = new TableView<>();
    private ObservableList<MapeoTeclado> observableMapeos;

    public VistaConfigurarKit(Stage stage, DrumKit kit) {
        this.kit = kit;

        Label titulo = new Label("Configurar Kit: " + kit.getNombre());
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Mi tabla de mapeos:
        TableColumn<MapeoTeclado, String> colTecla = new TableColumn<>("Tecla");
        colTecla.setPrefWidth(80);
        colTecla.setCellValueFactory(
                cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getTecla())));

        TableColumn<MapeoTeclado, String> colSonido = new TableColumn<>("Sonido");
        colSonido.setPrefWidth(300);
        colSonido.setCellValueFactory(cellData -> {
            Sonido s = cellData.getValue().getSonido();
            return new SimpleStringProperty(s != null ? s.getNombre() : "");
        });

        tablaMapeos.getColumns().addAll(colTecla, colSonido);

        // Cargo los mapeos desde sqlite
        cargarMapeos();

        TextField txtTecla = new TextField();
        txtTecla.setPromptText("Tecla");
        txtTecla.setPrefWidth(60);

        // fuerzo a que solo haya un carácter
        txtTecla.textProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && newV.length() > 1) {
                txtTecla.setText(newV.substring(0, 1));
            }
        });

        ComboBox<Sonido> comboSonidos = new ComboBox<>();
        try {
            var listaSonidos = sonidoDao.listar();
            comboSonidos.setItems(FXCollections.observableList(listaSonidos));
        } catch (Exception e) {
            e.printStackTrace();
        }

        comboSonidos.setPromptText("Selecciona sonido");

        // para que muestre el nombre en la lista
        comboSonidos.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Sonido item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? "" : item.getNombre());
            }
        });
        comboSonidos.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Sonido item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? "" : item.getNombre());
            }
        });

        Button btnAnadir = new Button("Añadir");
        Button btnEliminar = new Button("Eliminar selección");

        // acciones de los botones

        btnAnadir.setOnAction(e -> {
            String textoTecla = txtTecla.getText();
            Sonido sonidoSel = comboSonidos.getValue();

            if (textoTecla == null || textoTecla.trim().isEmpty() || sonidoSel == null) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Debes introducir una tecla y seleccionar un sonido.");
                a.showAndWait();
                return;
            }

            char tecla = Character.toUpperCase(textoTecla.charAt(0));

            MapeoTeclado m = new MapeoTeclado(tecla, sonidoSel);
            m.setIdKit(kit.getIdKit());

            try {
                mapeoDao.crear(m);
                cargarMapeos(); // refrescar tabla
                txtTecla.clear();
                comboSonidos.getSelectionModel().clearSelection();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        btnEliminar.setOnAction(e -> {
            MapeoTeclado mSel = tablaMapeos.getSelectionModel().getSelectedItem();
            if (mSel == null) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Selecciona una fila para eliminar.");
                a.showAndWait();
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar la tecla " + mSel.getTecla() + "?",
                    ButtonType.OK, ButtonType.CANCEL);
            var res = confirm.showAndWait();
            if (res.isPresent() && res.get() == ButtonType.OK) {
                try {
                    mapeoDao.borrarPorId(mSel.getIdMapeo());
                    cargarMapeos();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        HBox hForm = new HBox(10, new Label("Tecla:"), txtTecla, new Label("Sonido:"), comboSonidos, btnAnadir,
                btnEliminar);
        hForm.setPadding(new Insets(10));

        Button btnVolver = new Button("Volver");
        btnVolver.setOnAction(e -> {
            new VistaSeleccionKit(stage);
        });

        VBox root = new VBox(10, titulo, tablaMapeos, hForm, btnVolver);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 650, 400);
        stage.setScene(scene);
        stage.setTitle("Configurar Kit");
        stage.show();
    }

    private void cargarMapeos() {
        try {
            var lista = mapeoDao.listarPorKit(kit.getIdKit());
            observableMapeos = FXCollections.observableList(lista);
            tablaMapeos.setItems(observableMapeos);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
