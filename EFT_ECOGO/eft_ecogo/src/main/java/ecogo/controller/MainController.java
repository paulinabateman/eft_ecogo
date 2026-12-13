package ecogo.controller;

import ecogo.App;
import ecogo.dao.PersistenciaException;
import ecogo.model.Material;
import ecogo.repository.MaterialRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;



public class MainController {


    private static final List<String> ESTILOS_ESTADO = List.of(
            "-fx-background-color: #fff8e1;",
            "-fx-background-color: #e3f2fd;",
            "-fx-background-color: #e8f5e9; -fx-font-style: italic;");

    private static final String ESTILO_MENSAJE = "-fx-text-fill: #1b5e20;";
    private static final String ESTILO_ERROR = "-fx-text-fill: #c62828; -fx-font-weight: bold;";

    private static final NumberFormat FORMATO_NUMERO = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
    @FXML private TextField txtBuscar;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;
    @FXML
    private TableView<Material> tabla;
    @FXML
    private TableColumn<Material, String> colCodigo;
    @FXML
    private TableColumn<Material, String> colTipo;
    @FXML
    private TableColumn<Material, String> colRut;
    @FXML
    private TableColumn<Material, String> colCliente;
    @FXML
    private TableColumn<Material, String> colSucursal;
    @FXML
    private TableColumn<Material, Integer> colPeso;
    @FXML
    private TableColumn<Material, String> colDetalle;
    @FXML
    private TableColumn<Material, String> colEstado;
    @FXML
    private TableColumn<Material, Integer> colPuntos;
    @FXML private Label lblMensaje;

    private final ObservableList<Material> datos = FXCollections.observableArrayList();
    private MaterialRepository repository;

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

        tabla.setItems(datos);
        tabla.setPlaceholder(new Label("No hay materiales para mostrar."));

        tabla.setRowFactory(t -> {
            TableRow<Material> fila = new TableRow<>() {
                @Override
                protected void updateItem(Material material, boolean vacia) {
                    super.updateItem(material, vacia);
                    pintarFila(this);
                }
            };
            fila.selectedProperty().addListener((obs, antes, ahora) -> pintarFila(fila));
            return fila;
        });

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> actualizarBotones());
        actualizarBotones();

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> refrescarTabla());

    }


    public void setRepository(MaterialRepository repository) {
        this.repository = repository;
        try {
            repository.cargar();
            refrescarTabla();
            mostrarMensaje("Se caragaron " + repository.listar().size() + " materiales desde la bese de datos.");
        } catch (PersistenciaException e) {
            refrescarTabla();
            mostrarError(e.getMessage());
        }
    }
    //acciones-----66

    @FXML
    private void onRegistrar() {
        Optional<Material> nuevo = abrirFormulario(null);
        if (nuevo.isEmpty()) {
            return;
        }
        Material material = nuevo.get();
        try {
            repository.registrar(material);
            refrescarTabla();
            tabla.getSelectionModel().select(material);
            mostrarMensaje("Material " + material.getCodigo() + " registrado: "
                    + formatear(material.calcularPuntos()) + "puntos.");

        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());

        }
    }

    @FXML
    private void onEditar() {
        Material seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el material que desea editar.");
            return;
        }
        if (!seleccionado.esModificable()) {
            mostrarError("El material " + seleccionado.getCodigo() + " está " + seleccionado.getEstado()
                    + ": no puede editarse.");
            return;
        }
        Optional<Material> editado = abrirFormulario(seleccionado);
        if (editado.isEmpty()) {
            return;
        }
        Material material = editado.get();
        try {
            repository.actualizar(material);
            refrescarTabla();
            tabla.getSelectionModel().select(material);
            mostrarMensaje("Material " + material.getCodigo() + " actualizar:"
                    + formatear(material.calcularPuntos()) + " puntos.");
        } catch (IllegalStateException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Material seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el material que desea avanzar de estado");
            return;
        }
        try {
            repository.avanzarEstado(seleccionado);
            refrescarTabla();
            tabla.getSelectionModel().select(seleccionado);
            mostrarMensaje("Material " + seleccionado.getCodigo() + " pasó a " + seleccionado.getEstado() + ".");
        } catch (IllegalStateException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void OnEliminar() {
        Material seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el material que desea eliminar.");
            return;
        }
        if (!seleccionado.esModificable()) {
            mostrarError("El mensaje" + seleccionado.getCodigo() + " está " + seleccionado.getEstado()
                    + ": no puede eliminarse.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el material " + seleccionado.getCodigo() + " de "
                        + seleccionado.getCliente().getNombre() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            mostrarMensaje("Eliminación cancelada.");
            return;
        }
        try {
            repository.eliminar(seleccionado);
            refrescarTabla();
            mostrarMensaje("Material " + seleccionado.getCodigo() + " eliminado.");
        } catch (IllegalStateException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private Optional<Material> abrirFormulario(Material material) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/material-form.fxml"));
            Parent raiz = loader.load();
            RegistroController formulario = loader.getController();
            formulario.inicializar(repository, material);

            Stage ventana = new Stage();
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setTitle(material == null ? "Registrar material" : "Editar material " + material.getCodigo());
            Scene scene = new Scene(raiz);
            ventana.setScene(scene);
            ventana.showAndWait();

            return formulario.getResultado();
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario: " + e.getMessage());
            return Optional.empty();
        }
    }

    private void refrescarTabla() {
        if (repository == null) {
            return;
        }
        datos.setAll(repository.buscar(txtBuscar.getText()));
        tabla.refresh();
        actualizarBotones();
    }

    private void actualizarBotones() {
        Material seleccionado = tabla.getSelectionModel().getSelectedItem();
        boolean bloqueado = seleccionado == null || !seleccionado.esModificable();
        btnEditar.setDisable(bloqueado);
        btnAvanzar.setDisable(bloqueado);
        btnEliminar.setDisable(bloqueado);
    }

    private static void pintarFila(TableRow<Material> fila){
        Material material = fila.getItem();
        if ( fila.isEmpty() || material == null) {
            fila.setStyle("");
        } else if (fila.isSelected()) {
            fila.setStyle("-fx-background-color: #81c784;");
        } else {
            fila.setStyle(estiloDeEstado(material.getEstado()));
        }
    }

    private static String estiloDeEstado(String estado) {
        return ESTILOS_ESTADO.get(Material.ESTADOS.indexOf(estado));
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setStyle(ESTILO_MENSAJE);
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle(ESTILO_ERROR);
        lblMensaje.setText(mensaje);
    }
    private String formatear(int numero) {
        return FORMATO_NUMERO.format(numero);
    }


}