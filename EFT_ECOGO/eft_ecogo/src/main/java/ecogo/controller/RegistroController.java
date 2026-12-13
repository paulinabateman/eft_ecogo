package ecogo.controller;

import ecogo.dao.PersistenciaException;
import ecogo.model.*;
import ecogo.repository.MaterialRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.Optional;


public class RegistroController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Label lblCliente;
    @FXML private ComboBox<String> cbSucursal;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<String> cbResina;
    @FXML private CheckBox chkLavado;
    @FXML private ComboBox<String> cbEnvase;
    @FXML private CheckBox chkCompactado;
    @FXML private ComboBox<String> cbColor;
    @FXML private CheckBox chkRetornable;
    @FXML private Label lblError;


    private MaterialRepository repository;
    private Material original;
    private Material resultado;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Material.TIPOS));
        cbSucursal.setItems(FXCollections.observableArrayList(Material.SUCURSALES));
        cbEstado.setItems(FXCollections.observableArrayList(Material.ESTADOS));

        cbResina.setItems(FXCollections.observableArrayList(Plastico.RESINAS));
        cbEnvase.setItems(FXCollections.observableArrayList(Aluminio.ENVASES));
        cbColor.setItems(FXCollections.observableArrayList(Vidrio.COLORES));

        cbEstado.setValue(Material.ESTADOS.get(0));
        cbEstado.setDisable(true);

        cbTipo.valueProperty().addListener(( obs, anterior, actual) -> actualizarCamposPorTipo());
        actualizarCamposPorTipo();

        txtRut.textProperty().addListener((obs, anterior, actual) -> {
            txtNombre.setDisable(false);
            txtTelefono.setDisable(false);
            lblCliente.setText("");
        });
    }

    public void inicializar(MaterialRepository repository, Material material) {
        this.repository = repository;
        this.original = material;
        if (material == null) {
            txtCodigo.setText("Se asigna al guardar");
            return;
        }
        txtCodigo.setText(material.getCodigo());
        cbTipo.setValue(material.getTipo());
        cbTipo.setDisable(true);
        mostrarCliente(material.getCliente());
        cbSucursal.setValue(material.getSucursal());
        txtPeso.setText(String.valueOf(material.getPesoGramos()));


        if (material.esModificable()) {
            cbEstado.setItems(FXCollections.observableArrayList(material.getEstado(), material.siguienteEstado()));
        } else {
            cbEstado.setItems(FXCollections.observableArrayList(material.getEstado()));
        }
        cbEstado.setValue(material.getEstado());
        cbEstado.setDisable(!material.esModificable());

        if (material instanceof Plastico plastico) {
            cbResina.setValue(plastico.getResina());
            chkLavado.setSelected(plastico.isLavado());
        } else if (material instanceof Aluminio aluminio) {
            cbEnvase.setValue(aluminio.getEnvase());
            chkCompactado.setSelected(aluminio.isCompactado());
        } else if (material instanceof Vidrio vidrio) {
            cbColor.setValue(vidrio.getColor());
            chkRetornable.setSelected(vidrio.isRetornable());
        }
    }

    public Optional<Material> getResultado() {
        return Optional.ofNullable(resultado);
    }

    @FXML
    private  void onBuscarCliente() {
        String rut = txtRut.getText().trim();
        try {
            Optional<Cliente> cliente = repository.buscarCliente(rut);
            if (cliente.isPresent()) {
                mostrarCliente(cliente.get());
            } else {
                txtNombre.clear();
                txtTelefono.clear();
                lblCliente.setText("Cliente nuevo: complete nombre y teléfono.");
            }
            lblError.setText("");
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            resultado = construirMaterial();
            cerrar();
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        resultado = null;
        cerrar();
    }

    private  Material construirMaterial() throws  PersistenciaException {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de material.");
        }
        Cliente cliente = obtenerCliente();
        String sucursal = cbSucursal.getValue();
        int peso = leerPeso();
        String estado = cbEstado.getValue();

        Material material;
        if(tipo.equals(Plastico.TIPO)) {
            material = new Plastico(cliente, sucursal, peso, cbResina.getValue(), chkLavado.isSelected());
        } else if (tipo.equals(Aluminio.TIPO)) {
            material = new Aluminio(cliente, sucursal, peso, cbEnvase.getValue(), chkCompactado.isSelected());
        } else {
            material = new Vidrio(cliente, sucursal, peso, cbColor.getValue(), chkRetornable.isSelected());
        }

        if(original != null) {
            material.setCodigo(original.getCodigo());
            material.setEstado(original.getEstado());
            material.cambiarEstado(estado);
        }
        return material;
    }

    private Cliente obtenerCliente() throws PersistenciaException {
        String rut = txtRut.getText().trim();
        Optional<Cliente> registrado = repository.buscarCliente(rut);
        return registrado.orElseGet(() -> new Cliente(rut, txtNombre.getText(), txtTelefono.getText()));
    }

    private int leerPeso() {
        try {
            return Integer.parseInt(txtPeso.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El peso debe ser un número entero en gramos, sin puntos (ej.: 2000).");
        }
    }

    private void mostrarCliente(Cliente cliente) {
        txtRut.setText(cliente.getRut());
        txtNombre.setText(cliente.getNombre());
        txtTelefono.setText(cliente.getTelefono());
        txtNombre.setDisable(true);
        txtTelefono.setDisable(true);
        lblCliente.setText("Cliente registrado.");
    }

    private  void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esPlastico = Plastico.TIPO.equals(tipo);
        boolean esAluminio = Aluminio.TIPO.equals(tipo);
        boolean esVidrio = Vidrio.TIPO.equals(tipo);
        cbResina.setDisable(!esPlastico);
        chkLavado.setDisable(!esPlastico);
        cbEnvase.setDisable(!esAluminio);
        chkCompactado.setDisable(!esAluminio);
        cbColor.setDisable(!esVidrio);
        chkRetornable.setDisable(!esVidrio);

    }

    private void cerrar() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }
}
