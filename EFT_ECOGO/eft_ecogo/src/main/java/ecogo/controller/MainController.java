package ecogo.controller;

import ecogo.model.Material;
import ecogo.repository.MaterialRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import java.util.Locale;

public class MainController {

    private final MaterialRepository repository = new MaterialRepository();
    private final ObservableList<Material> materiales = FXCollections.observableArrayList();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private Button btnRegistrar;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;
    @FXML private TableView<Material> tabla;
    @FXML private TableColumn<Material, String> colCodigo;
    @FXML private TableColumn<Material, String> colTipo;
    @FXML private TableColumn<Material, String> colRut;
    @FXML private TableColumn<Material, String> colCliente;
    @FXML private TableColumn<Material, String> colSucursal;
    @FXML private TableColumn<Material, Integer> colPeso;
    @FXML private TableColumn<Material, String> colDetalle;
    @FXML private TableColumn<Material, String> colEstado;
    @FXML private TableColumn<Material, Integer> colPuntos;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getRut()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colSucursal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSucursal()));
        colPeso.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPesoGramos()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPuntos.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularPuntos()));
        tabla.setItems(materiales);
        tabla.setPlaceholder(new Label("No hay materiales para mostrar."));

    }


}
