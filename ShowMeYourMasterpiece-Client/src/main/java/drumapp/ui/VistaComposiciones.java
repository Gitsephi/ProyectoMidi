package drumapp.ui;

import drumapp.helpers.GestorEventos;
import drumapp.helpers.HelperDialogos;
import drumapp.helpers.HelpersGlobales;
import drumapp.helpers.Navegador;
import drumapp.helpers.ReproductorComposicion;
import drumapp.modelo.Composicion;
import drumapp.service.ComposicionService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class VistaComposiciones {

    private final Stage stage;
    private final ComposicionService composicionService = new ComposicionService();
    private final TableView<Composicion> tabla = new TableView<>();
    private final ReproductorComposicion reproductor = new ReproductorComposicion();

    private final Button btnReproducir = new Button("Reproducir");
    private final Button btnParar = new Button("Parar");
    private final Button btnEliminar = new Button("Eliminar");
    private final Button btnVolver;

    public VistaComposiciones(Stage stage) {
        this.stage = stage;

        this.btnVolver = HelpersGlobales.crearBotonVolver(stage, () -> reproductor.parar());

        GestorEventos.alOcurrir(GestorEventos.COMPOSICIONES_CAMBIADAS, this::cargar);
        GestorEventos.alOcurrir(GestorEventos.EVENTOS_CAMBIADOS, this::cargar);

        Label titulo = new Label("Composiciones guardadas");
        HelpersGlobales.estilizarLabelTitulo(titulo);

        TableColumn<Composicion, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(240);

        TableColumn<Composicion, Integer> colTempo = new TableColumn<>("Tempo");
        colTempo.setCellValueFactory(new PropertyValueFactory<>("tempo"));
        colTempo.setPrefWidth(90);

        TableColumn<Composicion, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaCreacion"));
        colFecha.setPrefWidth(170);

        tabla.getColumns().addAll(colNombre, colTempo, colFecha);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        btnReproducir.setDisable(true);
        HelpersGlobales.estilizarBoton(btnReproducir);
        btnEliminar.setDisable(true);
        HelpersGlobales.estilizarBoton(btnEliminar);
        btnParar.setDisable(true);
        HelpersGlobales.estilizarBoton(btnParar);
        HelpersGlobales.estilizarBoton(btnVolver);

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            boolean hayAlgoSeleccionado = seleccionada != null;
            btnReproducir.setDisable(!hayAlgoSeleccionado);
            btnEliminar.setDisable(!hayAlgoSeleccionado);
        });

        btnReproducir.setOnAction(e -> {
            reproducirSeleccion();
            btnParar.setDisable(false);
        });

        btnParar.setOnAction(e -> {
            reproductor.parar();
            btnParar.setDisable(true);
        });

        btnEliminar.setOnAction(e -> eliminarSeleccion());

        HBox botones = new HBox(10, btnReproducir, btnParar, btnEliminar, btnVolver);
        botones.setPadding(new Insets(10));

        VBox root = new VBox(10, titulo, tabla, botones);
        root.setPadding(new Insets(10));
        HelpersGlobales.aplicarFondoClaro(root);

        stage.setScene(new Scene(root, 900, 500));
        stage.setTitle("Composiciones");
        stage.show();

        cargar();
    }

    private void cargar() {
        try {
            tabla.setItems(FXCollections.observableList(composicionService.listar()));
            tabla.getSelectionModel().clearSelection();

            reproductor.parar();
            btnParar.setDisable(true);

        } catch (Exception ex) {
            ex.printStackTrace();
            HelperDialogos.error("Error", "No se pudieron cargar las composiciones.");
        }
    }

    private void reproducirSeleccion() {
        Composicion sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null)
            return;

        try {
            Composicion completa = composicionService.obtenerConEventos(sel.getIdComposicion(), true);

            if (completa.getEventos() == null || completa.getEventos().isEmpty()) {
                HelperDialogos.advertencia("Aviso", "Esta composición no tiene eventos.");
                return;
            }
            btnReproducir.setDisable(true);
            btnParar.setDisable(false);

            reproductor.reproducir(completa.getEventos(), completa.getTempo(), () -> {
                btnParar.setDisable(true);
                btnReproducir.setDisable(false);
                HelperDialogos.informacion("Reproducción", "Reproducción finalizada");
            });

        } catch (Exception ex) {
            ex.printStackTrace();
            HelperDialogos.error("Error", "No se pudo cargar la composición para reproducir.");
        }
    }

    private void eliminarSeleccion() {
        Composicion sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null)
            return;

        boolean ok = HelperDialogos.confirm("Eliminar",
                "¿Eliminar la composición \"" + sel.getNombre() + "\"?");
        if (!ok)
            return;

        try {
            reproductor.parar();
            btnParar.setDisable(true);

            composicionService.borrarComposicion(sel.getIdComposicion());
            cargar();

        } catch (Exception ex) {
            ex.printStackTrace();
            HelperDialogos.error("Error", "No se pudo eliminar la composición.");
        }
    }
}
