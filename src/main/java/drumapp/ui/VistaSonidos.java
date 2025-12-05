package drumapp.ui;

import drumapp.dao.impl.SonidoDaoSqlite;
import javafx.collections.FXCollections;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;
import drumapp.modelo.Sonido;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

public class VistaSonidos {

    private Stage stage;
    private SonidoDaoSqlite daoSonido = new SonidoDaoSqlite();
    private TableView<Sonido> tablaSonidos = new TableView<>();

    public VistaSonidos(Stage stage) {
        this.stage = stage;

        var colNombre = new javafx.scene.control.TableColumn<Sonido, String>("Nombre");
        var colTipo = new javafx.scene.control.TableColumn<Sonido, String>("Tipo");
        var colNota = new javafx.scene.control.TableColumn<Sonido, Integer>("Nota MIDI");
        var colRuta = new javafx.scene.control.TableColumn<Sonido, String>("Ruta archivo");

        colNombre.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("nombre"));
        colTipo.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("tipo"));
        colNota.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("notaMidi"));
        colRuta.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("rutaArchivo"));

        tablaSonidos.getColumns().addAll(colNombre, colTipo, colNota, colRuta);
        cargarSonidos();

        var titulo = new javafx.scene.control.Label("Lista de sonidos");
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button btnNuevo = new Button("Nuevo Sonido MIDI");

        btnNuevo.setOnAction(e -> {
            TextInputDialog dialogo = new TextInputDialog();
            dialogo.setTitle("Nuevo Sonido MIDI");
            dialogo.setHeaderText("Crear nuevo sonido MIDI:");
            dialogo.setContentText("Nombre del sonido:");

            var resNombre = dialogo.showAndWait(); // ESTO LO HAGO PARA VALIDAR ANTES DE CONTINUAR
            if (resNombre.isEmpty())
                return; // cancelado
            String nombre = resNombre.get().trim();
            if (nombre.isEmpty())
                return;

            TextInputDialog pedirNota = new TextInputDialog();
            pedirNota.setTitle("Nota midi");
            pedirNota.setHeaderText("Introduce valor entre 0 y 127");
            pedirNota.setContentText("Nota MIDI:");

            var resNota = pedirNota.showAndWait();
            if (resNota.isEmpty())
                return;

            int nota;
            try {
                nota = Integer.parseInt(resNota.get());
                if (nota < 0 || nota > 127)
                    throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                Alert a = new Alert(Alert.AlertType.ERROR, "La nota debe ser un número entre 0 y 127");
                a.showAndWait();
                return;
            }

            Sonido nuevoSonido = new Sonido(nombre, nota, false);
            try {
                daoSonido.crear(nuevoSonido);
                cargarSonidos();
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        });

        Button btnEditar = new Button("Editar Sonido MIDI");
        Button btnEliminar = new Button("Eliminar Sonido MIDI");
        Button btnVolver = new Button("Volver");

        HBox hboxBotones = new HBox(10, btnNuevo, btnEditar, btnEliminar, btnVolver);
        hboxBotones.setPadding(new javafx.geometry.Insets(10));

        var raiz = new javafx.scene.layout.VBox(titulo, hboxBotones, tablaSonidos);
        raiz.setSpacing(10);
        raiz.setPadding(new javafx.geometry.Insets(10));

        var escena = new javafx.scene.Scene(raiz, 600, 400);
        stage.setTitle("Lista de sonidos");
        stage.setScene(escena);
        stage.show();

    }

    public void cargarSonidos() {
        try {
            var listaSonidos = daoSonido.listar();
            tablaSonidos.setItems(FXCollections.observableList(listaSonidos));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
