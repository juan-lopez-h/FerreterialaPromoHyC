package org.tiendaGUI.Controllers;

import LogicaTienda.Model.Cliente;
import LogicaTienda.Services.ClienteService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ClientesController implements Initializable {
    private static final Logger LOGGER = Logger.getLogger(ClientesController.class.getName());
    private static final List<String> TIPOS_DOCUMENTO = List.of(
            "Cédula de ciudadanía", "Cédula de extranjería", "NIT", "Pasaporte", "Tarjeta de identidad"
    );

    @FXML private TextField txtBusqueda;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> columnaNombre;
    @FXML private TableColumn<Cliente, String> columnaTipoDocumento;
    @FXML private TableColumn<Cliente, String> columnaIdentificacion;
    @FXML private TableColumn<Cliente, String> columnaEmail;
    @FXML private TableColumn<Cliente, String> columnaTelefono;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> comboTipoDocumento;
    @FXML private TextField txtIdentificacion;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelefono;
    @FXML private javafx.scene.control.Button btnVolver;

    private String identificacionEnEdicion;
    private boolean modal;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaTipoDocumento.setCellValueFactory(new PropertyValueFactory<>("tipoDocumento"));
        columnaIdentificacion.setCellValueFactory(new PropertyValueFactory<>("identificacion"));
        columnaEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        columnaTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        comboTipoDocumento.setItems(FXCollections.observableArrayList(TIPOS_DOCUMENTO));
        comboTipoDocumento.setValue(TIPOS_DOCUMENTO.get(0));
        tablaClientes.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, cliente) -> cargarFormulario(cliente)
        );
        cargarClientes();
    }

    public void setModal(boolean modal) {
        this.modal = modal;
        if (modal) {
            btnVolver.setText("Cerrar");
        }
    }

    @FXML
    private void buscarClientes() {
        cargarClientes();
    }

    @FXML
    private void nuevoCliente() {
        identificacionEnEdicion = null;
        tablaClientes.getSelectionModel().clearSelection();
        txtNombre.clear();
        comboTipoDocumento.setValue(TIPOS_DOCUMENTO.get(0));
        txtIdentificacion.clear();
        txtEmail.clear();
        txtTelefono.clear();
    }

    @FXML
    private void guardarCliente() {
        try {
            Cliente cliente = new Cliente(
                    txtIdentificacion.getText(),
                    txtNombre.getText(),
                    comboTipoDocumento.getValue(),
                    txtEmail.getText(),
                    txtTelefono.getText()
            );
            if (identificacionEnEdicion == null) {
                ClienteService.registrarCliente(cliente);
                mostrarAlerta("Cliente registrado", "El cliente recurrente se guardó correctamente.", Alert.AlertType.INFORMATION);
            } else {
                ClienteService.actualizarCliente(identificacionEnEdicion, cliente);
                mostrarAlerta("Cliente actualizado", "Los datos del cliente se actualizaron correctamente.", Alert.AlertType.INFORMATION);
            }
            txtBusqueda.clear();
            cargarClientes();
            nuevoCliente();
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarAlerta("No se pudo guardar", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void volver() {
        Stage stage = (Stage) btnVolver.getScene().getWindow();
        if (modal) {
            stage.close();
            return;
        }
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/org/tiendaGUI/hello-view.fxml")
            );
            stage.setScene(new javafx.scene.Scene(loader.load()));
            stage.setTitle("Menú Principal");
            stage.show();
        } catch (java.io.IOException e) {
            LOGGER.log(Level.SEVERE, "No se pudo volver al menú principal", e);
            mostrarAlerta("Error", "No se pudo volver al menú principal: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = ClienteService.buscarClientes(txtBusqueda.getText());
            tablaClientes.setItems(FXCollections.observableArrayList(clientes));
        } catch (IllegalStateException e) {
            LOGGER.log(Level.SEVERE, "No se pudieron cargar los clientes", e);
            mostrarAlerta("Error", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void cargarFormulario(Cliente cliente) {
        if (cliente == null) {
            return;
        }
        identificacionEnEdicion = cliente.getIdentificacion();
        txtNombre.setText(cliente.getNombre());
        comboTipoDocumento.setValue(cliente.getTipoDocumento());
        txtIdentificacion.setText(cliente.getIdentificacion());
        txtEmail.setText(cliente.getEmail());
        txtTelefono.setText(cliente.getTelefono());
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
