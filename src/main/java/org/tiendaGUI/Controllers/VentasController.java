package org.tiendaGUI.Controllers;

import LogicaTienda.Model.Productos;
import LogicaTienda.Model.PresentacionVenta;
import LogicaTienda.Services.ProductoService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import org.tiendaGUI.Controllers.loader.ViewLoader;
import org.tiendaGUI.DTO.CarritoDTO;
import org.tiendaGUI.DTO.ProductoSimpleDTO;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class VentasController implements Initializable {
    private static final Logger LOGGER = Logger.getLogger(VentasController.class.getName());

    @FXML private Button btnVolver;
    @FXML private Button btnVender;
    @FXML private Button btnActualizar;
    @FXML private Button btnIrCarrito;

    @FXML private TableView<ProductoSimpleDTO> tablaProductos;
    @FXML private TableColumn<ProductoSimpleDTO, String> columnaNombre;
    @FXML private TableColumn<ProductoSimpleDTO, String> columnaPrecio;
    @FXML private TableColumn<ProductoSimpleDTO, String> columnaCantidad;
    @FXML private TableColumn<ProductoSimpleDTO, String> columnaId;
    @FXML private TextField txtBusqueda;

    private ObservableList<ProductoSimpleDTO> productosDTO;

    private CarritoDTO carritoDTO;
    private boolean volverAlCarrito = false;

    public void setCarritoDTO(CarritoDTO carritoDTO) {
        this.carritoDTO = carritoDTO;
        if (carritoDTO != null && carritoDTO.getProductos() != null) {
            volverAlCarrito = true;
            // Actualizar la tabla con los productos del carrito si existe
            cargarProductos();
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("Inicializando controlador de ventas con H2");

        // Configurar columnas de la tabla
        columnaId.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaPrecio.setCellValueFactory(new PropertyValueFactory<>("precioTexto"));
        columnaCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidadTexto"));

        // Inicializar lista observable
        productosDTO = FXCollections.observableArrayList();
        tablaProductos.setItems(productosDTO);
        tablaProductos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Cargar productos desde MongoDB
        cargarProductosDesdeMongoDB();

        txtBusqueda.setOnKeyPressed(this::buscarProducto);
    }

    private void cargarProductos() {
        Thread thread = new Thread(() -> {
            try {
                List<Productos> productos = ProductoService.obtenerTodosLosProductos();
                Platform.runLater(() -> {
                    try {
                        if (productos != null && !productos.isEmpty()) {
                            // Convertir a DTOs y actualizar la tabla
                            List<ProductoSimpleDTO> listaProductos = new ArrayList<>();
                            for (Productos p : productos) {
                                ProductoSimpleDTO dto = new ProductoSimpleDTO(
                                    p.getIdProducto(),
                                    p.getNombre(),
                                    p.getPrecioParaVender(),
                                    p.getCantidad(),
                                    p.getUnidadBase()
                                );
                                listaProductos.add(dto);
                            }

                            productosDTO.setAll(listaProductos);
                            tablaProductos.refresh();
                            System.out.println(productos.size() + " productos cargados");
                        } else {
                            System.out.println("No se encontraron productos");
                        }
                    } catch (Exception e) {
                        mostrarAlerta("Error", "Error al procesar los productos: " + e.getMessage(), 
                                    Alert.AlertType.ERROR);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> 
                    mostrarAlerta("Error", "No se pudieron cargar los productos: " + e.getMessage(), 
                                Alert.AlertType.ERROR)
                );
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void cargarProductosDesdeMongoDB() {
        cargarProductos();
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Platform.runLater(() -> {
            Alert alerta = new Alert(tipo);
            alerta.setTitle(titulo);
            alerta.setHeaderText(null);
            alerta.setContentText(mensaje);
            alerta.showAndWait();
        });
    }



    @FXML
    private void btnVolverAction(ActionEvent event) {
        if (volverAlCarrito && carritoDTO != null) {
            volverAlCarrito(event);
            return;
        }

        System.out.println(" Volviendo al men principal...");

        if (carritoDTO != null && carritoDTO.getProductos() != null && !carritoDTO.getProductos().isEmpty()) {
            carritoDTO.getProductos().clear();
            carritoDTO.actualizarTotal();
        }

        cambiarVentana(event, "hello-view.fxml", "Men Principal");
    }

    private void volverAlCarrito(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/tiendaGUI/pedido-view.fxml"));
            Parent root = loader.load();
            PedidoController pedidoController = loader.getController();
            pedidoController.setCarritoDTO(carritoDTO);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Carrito");
            stage.show();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error al volver al carrito", e);
            mostrarAlerta("Error", "No se pudo regresar al carrito: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void btnActualizarAction(ActionEvent event) {
        cargarProductos();
    }

    @FXML
    private void buscarProducto(KeyEvent event) {
        if (event != null) {
            ejecutarBusqueda();
        }
    }

    @FXML
    private void restablecerBusqueda() {
        if (txtBusqueda != null) {
            txtBusqueda.clear();
        }
        cargarProductos();
    }

    private void ejecutarBusqueda() {
        String textoBusqueda = txtBusqueda.getText().trim().toLowerCase();
        if (textoBusqueda.isEmpty()) {
            cargarProductos();
            return;
        }

        Thread thread = new Thread(() -> {
            try {
                List<Productos> todosProductos = ProductoService.obtenerTodosLosProductos();
                List<ProductoSimpleDTO> productosFiltrados = new ArrayList<>();

                for (Productos producto : todosProductos) {
                    if ((producto.getNombre() != null && producto.getNombre().toLowerCase().contains(textoBusqueda)) ||
                        (producto.getIdProducto() != null && producto.getIdProducto().toLowerCase().contains(textoBusqueda))) {
                        ProductoSimpleDTO dto = new ProductoSimpleDTO(
                            producto.getIdProducto(),
                            producto.getNombre(),
                            producto.getPrecioParaVender(),
                            producto.getCantidad(),
                            producto.getUnidadBase()
                        );
                        productosFiltrados.add(dto);
                    }
                }

                Platform.runLater(() -> {
                    try {
                        productosDTO.setAll(productosFiltrados);
                        tablaProductos.refresh();
                    } catch (Exception e) {
                        mostrarAlerta("Error", "Error al actualizar la tabla: " + e.getMessage(), 
                                    Alert.AlertType.ERROR);
                    }
                });

            } catch (Exception e) {
                Platform.runLater(() -> 
                    mostrarAlerta("Error", "No se pudieron buscar los productos: " + e.getMessage(), 
                                Alert.AlertType.ERROR)
                );
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void btnVenderAction(ActionEvent event) {
        ProductoSimpleDTO seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Error", "Selecciona un producto para vender.", Alert.AlertType.ERROR);
            return;
        }

        // Obtener el producto directamente de MongoDB
        Productos producto = ProductoService.buscarProductoPorId(seleccionado.getIdProducto());

        if (producto == null) {
            mostrarAlerta("Error", "El producto seleccionado no existe o no está disponible.", Alert.AlertType.ERROR);
            return;
        }
        int cantidadDisponible = producto.getCantidad();
        List<PresentacionVenta> opciones = new ArrayList<>();
        opciones.add(new PresentacionVenta(producto.getUnidadBase(), 1, producto.getPrecioParaVender(), producto.getUnidadBase()));
        if (producto.getPresentaciones() != null) {
            opciones.addAll(producto.getPresentaciones());
        }
        ChoiceDialog<PresentacionVenta> dialogoPresentacion = new ChoiceDialog<>(opciones.get(0), opciones);
        dialogoPresentacion.setTitle("Presentación de venta");
        dialogoPresentacion.setHeaderText("Stock disponible: " + producto.getResumenExistencia());
        dialogoPresentacion.setContentText("Elige cómo vender " + producto.getNombre() + ":");
        Optional<PresentacionVenta> presentacionElegida = dialogoPresentacion.showAndWait();
        if (presentacionElegida.isEmpty()) {
            return;
        }
        PresentacionVenta presentacion = presentacionElegida.get();

        TextInputDialog dialogoCantidad = new TextInputDialog("1");
        dialogoCantidad.setTitle("Cantidad a Vender");
        dialogoCantidad.setHeaderText(String.format("Venta de producto: %s\nPresentación elegida: %s\nStock: %s",
                producto.getNombre(), presentacion.getNombre(), producto.getResumenExistencia()));
        dialogoCantidad.setContentText("Ingrese la cantidad de " + presentacion.getNombre() + " (entero):");

        dialogoCantidad.showAndWait().ifPresent(input -> {
            try {
                int cantidadDeseada = Integer.parseInt(input);
                if (cantidadDeseada <= 0) {
                    throw new NumberFormatException("La cantidad debe ser mayor a cero");
                }

                int reservadoEnCarrito = carritoDTO == null || carritoDTO.getProductos() == null ? 0 :
                        carritoDTO.getProductos().stream()
                                .filter(p -> seleccionado.getIdProducto().equals(p.getIdProducto()))
                                .mapToInt(Productos::getCantidadEnUnidadBase)
                                .sum();
                int cantidadBaseDeseada = Math.multiplyExact(cantidadDeseada, presentacion.getUnidadesBase());
                int disponibleParaAgregar = cantidadDisponible - reservadoEnCarrito;
                if (cantidadBaseDeseada > disponibleParaAgregar) {
                    String unidadBase = producto.getUnidadBase();
                    String detalle = String.format(
                        "Stock total: %d %s. Ya agregado al carrito: %d %s. Disponible: %d %s. " +
                            "Solicitas: %d %s (%d %s).",
                        cantidadDisponible, unidadBase, reservadoEnCarrito, unidadBase,
                        Math.max(0, disponibleParaAgregar), unidadBase,
                        cantidadDeseada, presentacion.getNombre(), cantidadBaseDeseada, unidadBase);
                    LOGGER.warning("Stock insuficiente para " + producto.getIdProducto() + ": " + detalle);
                    mostrarAlerta("Stock insuficiente", detalle, Alert.AlertType.ERROR);
                    return;
                }

                // Crear una copia del producto para el carrito
                Productos productoCarrito = new Productos(
                    producto.getIdProducto(),
                    producto.getNombre(),
                    producto.getPrecio(),
                    producto.getPrecioParaVender(),
                    producto.getPorcentajeGanancia(),
                    cantidadDeseada
                );
                productoCarrito.setPrecioParaVender(presentacion.getPrecioVenta());
                productoCarrito.setUnidadBase(producto.getUnidadBase());
                productoCarrito.setUnidadVenta(presentacion.getNombre());
                productoCarrito.setFactorConversion(presentacion.getUnidadesBase());

                // Actualizar el carrito DTO
                if (carritoDTO == null) {
                    carritoDTO = new CarritoDTO(new ArrayList<>(), 0);
                }
                carritoDTO.getProductos().add(productoCarrito);
                carritoDTO.actualizarTotal();

                mostrarAlerta("Éxito", "Producto agregado al carrito.", Alert.AlertType.INFORMATION);

            } catch (NumberFormatException e) {
                String mensaje = e.getMessage() != null && e.getMessage().contains("mayor a cero") 
                    ? "La cantidad debe ser un número mayor a cero" 
                    : "Ingrese un número válido.";
                mostrarAlerta("Error", mensaje, Alert.AlertType.ERROR);
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error al procesar la venta", e);
                mostrarAlerta("Error", "Ocurrió un error al procesar la venta: " + e.getMessage(), 
                            Alert.AlertType.ERROR);
            }
        });
    }

    @FXML
    private void btnIrCarritoAction(ActionEvent event) {
        if (carritoDTO == null || carritoDTO.getProductos().isEmpty()) {
            mostrarAlerta("Carrito Vacío", "No hay productos en el carrito.", Alert.AlertType.INFORMATION);
            return;
        }

        // Mostrar resumen antes de ir al carrito
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Resumen del Carrito");
        alert.setHeaderText("Resumen de productos en el carrito");

        StringBuilder contenido = new StringBuilder("Productos en el carrito:\n\n");
        double total = 0;

        for (Productos p : carritoDTO.getProductos()) {
            double subtotal = p.getPrecioParaVender() * p.getCantidad();
            contenido.append(String.format("%s x%d %s - $%,.2f\n",
                p.getNombre(), p.getCantidad(), p.getUnidadVenta(), subtotal));
            total += subtotal;
        }

        contenido.append(String.format("\nTotal: $%,.2f\n\n¿Desea proceder al pago?", total));
        alert.setContentText(contenido.toString());

        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO, ButtonType.CANCEL);
        Optional<ButtonType> resultado = alert.showAndWait();

        if (resultado.isPresent()) {
            if (resultado.get() == ButtonType.YES) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/tiendaGUI/pedido-view.fxml"));
                    Parent root = loader.load();

                    // Pasar el carrito al controlador de pedido
                    PedidoController pedidoController = loader.getController();
                    pedidoController.setCarritoDTO(carritoDTO);

                    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.show();

                } catch (IOException e) {
                    LOGGER.log(Level.SEVERE, "Error al cargar la vista de pedido", e);
                    mostrarAlerta("Error", "No se pudo cargar la vista de pedido: " + e.getMessage(), 
                                 Alert.AlertType.ERROR);
                }
            } else if (resultado.get() == ButtonType.NO || resultado.get() == ButtonType.CANCEL) {
                carritoDTO.getProductos().clear();
                carritoDTO.actualizarTotal();
                cargarProductos();
                mostrarAlerta("Operación cancelada", "Se vació el carrito; el inventario no se había descontado.", Alert.AlertType.INFORMATION);
            }
            // Si es CANCEL, no hacer nada
        }
    }

    private void cambiarVentana(ActionEvent event, String fxmlFile, String title) {
        ViewLoader.cargarVista(event, fxmlFile, title);
    }
}
