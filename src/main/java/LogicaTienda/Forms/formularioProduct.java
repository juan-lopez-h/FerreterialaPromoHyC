package LogicaTienda.Forms;

import LogicaTienda.Model.Productos;
import LogicaTienda.Model.PresentacionVenta;
import LogicaTienda.Services.ProductoService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class formularioProduct extends Stage {
    private TextField idProductoField, nombreField, precioField, precioVentaField, porcentajeGananciaField, cantidadField;
    private TextField unidadBaseField, presentacionNombreField, presentacionFactorField, presentacionPrecioField;
    private TextField reposicionCantidadField;
    private ComboBox<PresentacionVenta> reposicionPresentacionCombo;
    private Label cantidadLabel;
    private Label precioVentaLabel;
    private TableView<PresentacionVenta> tablaPresentaciones;
    private final ObservableList<PresentacionVenta> presentaciones = FXCollections.observableArrayList();
    private Button submitButton;
    private final ObservableList<Productos> productos;
    private static final Logger LOGGER = Logger.getLogger(formularioProduct.class.getName());

    public formularioProduct(String titulo, ObservableList<Productos> productos, boolean esEliminacion, Object unused, Productos producto) {
        this.productos = productos;
        setTitle(titulo);
        initModality(Modality.APPLICATION_MODAL);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setHgap(10);
        grid.setVgap(10);

        idProductoField = new TextField();
        nombreField = new TextField();
        precioField = new TextField();
        precioVentaField = new TextField();
        porcentajeGananciaField = new TextField();
        cantidadField = new TextField();
        unidadBaseField = new TextField("unidad");
        precioVentaLabel = new Label("Precio de venta por unidad base (unidad):");
        presentacionNombreField = new TextField();
        presentacionFactorField = new TextField();
        presentacionPrecioField = new TextField();
        cantidadLabel = new Label("Existencia en unidad base:");

        int row = 0;
        boolean esNuevo = producto == null && !esEliminacion;

        if (esNuevo) {
            Label infoId = new Label("El ID se generará automáticamente al guardar.");
            grid.add(infoId, 0, row++, 2, 1);
        } else {
            grid.add(new Label("ID Producto:"), 0, row);
            grid.add(idProductoField, 1, row++);
        }

        grid.add(new Label("Nombre:"), 0, row);
        grid.add(nombreField, 1, row++);

        if (!esEliminacion) {
            grid.add(new Label("Precio de ingreso (costo por unidad base):"), 0, row);
            grid.add(precioField, 1, row++);
            grid.add(precioVentaLabel, 0, row);
            grid.add(precioVentaField, 1, row++);
            Label porcentajeLabel = new Label("% Ganancia (opcional):");
            porcentajeLabel.setTooltip(new Tooltip("Dato opcional; no modifica el precio de venta."));
            grid.add(porcentajeLabel, 0, row);
            grid.add(porcentajeGananciaField, 1, row++);
            grid.add(new Label("Unidad base (kg, unidad, etc.):"), 0, row);
            grid.add(unidadBaseField, 1, row++);
            grid.add(cantidadLabel, 0, row);
            grid.add(cantidadField, 1, row++);

            grid.add(new Label("Presentación adicional (ej. bulto):"), 0, row);
            grid.add(presentacionNombreField, 1, row++);
            grid.add(new Label("Equivalencia en unidad base:"), 0, row);
            grid.add(presentacionFactorField, 1, row++);
            grid.add(new Label("Precio de esa presentación:"), 0, row);
            grid.add(presentacionPrecioField, 1, row++);

            Button agregarPresentacion = new Button("Agregar presentación");
            agregarPresentacion.setOnAction(event -> agregarPresentacion());
            grid.add(agregarPresentacion, 1, row++);

            tablaPresentaciones = crearTablaPresentaciones();
            grid.add(tablaPresentaciones, 0, row++, 2, 1);
            Button quitarPresentacion = new Button("Quitar presentación seleccionada");
            quitarPresentacion.setOnAction(event -> {
                PresentacionVenta seleccionada = tablaPresentaciones.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    presentaciones.remove(seleccionada);
                }
            });
            grid.add(quitarPresentacion, 1, row++);

            grid.add(new Label("Reponer inventario por presentación:"), 0, row);
            reposicionPresentacionCombo = new ComboBox<>();
            reposicionCantidadField = new TextField();
            reposicionCantidadField.setPromptText("Cantidad entera");
            Button sumarReposicion = new Button("Sumar al stock");
            sumarReposicion.setOnAction(event -> sumarReposicion());
            GridPane filaReposicion = new GridPane();
            filaReposicion.setHgap(8);
            filaReposicion.add(reposicionPresentacionCombo, 0, 0);
            filaReposicion.add(reposicionCantidadField, 1, 0);
            filaReposicion.add(sumarReposicion, 2, 0);
            grid.add(filaReposicion, 1, row++);
        }

        submitButton = new Button(esEliminacion ? "Eliminar" : "Guardar");
        grid.add(submitButton, 1, row);

        // Modo edición: mostrar ID, pero no permitir modificarlo.
        if (producto != null) {
            idProductoField.setText(producto.getIdProducto());
            nombreField.setText(producto.getNombre());
            precioField.setText(String.valueOf(producto.getPrecio()));
            precioVentaField.setText(String.valueOf(producto.getPrecioParaVender()));
            porcentajeGananciaField.setText(String.valueOf(producto.getPorcentajeGanancia()));
            cantidadField.setText(String.valueOf(producto.getCantidad()));
            unidadBaseField.setText(producto.getUnidadBase() == null ? "unidad" : producto.getUnidadBase());
            if (producto.getPresentaciones() != null) {
                presentaciones.setAll(producto.getPresentaciones());
            }
            idProductoField.setEditable(false);
            idProductoField.setDisable(true);
        }
        unidadBaseField.textProperty().addListener((observable, oldValue, newValue) -> {
            String unidad = newValue == null || newValue.isBlank() ? "unidad base" : newValue.trim();
            cantidadLabel.setText("Existencia en " + unidad + ":");
            precioVentaLabel.setText("Precio de venta por " + unidad + ":");
        });
        if (tablaPresentaciones != null) {
            tablaPresentaciones.setItems(presentaciones);
        }
        if (reposicionPresentacionCombo != null) {
            actualizarOpcionesReposicion();
            presentaciones.addListener((javafx.collections.ListChangeListener<PresentacionVenta>) change -> actualizarOpcionesReposicion());
            unidadBaseField.textProperty().addListener((observable, oldValue, newValue) -> actualizarOpcionesReposicion());
        }

        // Si se está eliminando sin producto cargado, solo permitir editar el ID.
        if (esEliminacion) {
            nombreField.setDisable(true);
            precioField.setDisable(true);
            precioVentaField.setDisable(true);
            porcentajeGananciaField.setDisable(true);
            cantidadField.setDisable(true);
            if (idProductoField != null) {
                idProductoField.setEditable(true);
                idProductoField.setDisable(false);
            }
        }

        submitButton.setOnAction(e -> {
            try {
                boolean cambiosRealizados = esEliminacion ? eliminarProducto() : actualizarOAgregarProducto(producto);
                if (cambiosRealizados) {
                    mostrarAlerta("Éxito", "Operación realizada correctamente.", Alert.AlertType.INFORMATION);
                    close();
                }
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Error en la operación del formulario", ex);
                mostrarAlerta("Error", "Ocurrió un error: " + ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        // Aumentamos un poco la altura del formulario para que quede más cómodo (aprox +30%)
        setScene(new Scene(grid, 720, esEliminacion ? 280 : 680));
    }

    private TableView<PresentacionVenta> crearTablaPresentaciones() {
        TableView<PresentacionVenta> tabla = new TableView<>();
        TableColumn<PresentacionVenta, String> nombre = new TableColumn<>("Presentación");
        nombre.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("nombre"));
        TableColumn<PresentacionVenta, Integer> equivalencia = new TableColumn<>("Unidades base");
        equivalencia.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("unidadesBase"));
        TableColumn<PresentacionVenta, Double> precio = new TableColumn<>("Precio venta");
        precio.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("precioVenta"));
        tabla.getColumns().add(nombre);
        tabla.getColumns().add(equivalencia);
        tabla.getColumns().add(precio);
        tabla.setItems(presentaciones);
        tabla.setPrefHeight(125);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        return tabla;
    }

    private void agregarPresentacion() {
        String nombre = presentacionNombreField.getText().trim();
        try {
            int factor = Integer.parseInt(presentacionFactorField.getText().trim());
            double precio = Double.parseDouble(presentacionPrecioField.getText().trim());
            if (nombre.isEmpty() || factor <= 1 || !Double.isFinite(precio) || precio <= 0) {
                mostrarAlerta("Datos inválidos", "Indica un nombre, una equivalencia mayor a 1 y un precio positivo.", Alert.AlertType.WARNING);
                return;
            }
            boolean repetida = presentaciones.stream().anyMatch(p -> p.getNombre().equalsIgnoreCase(nombre));
            if (repetida) {
                mostrarAlerta("Presentación repetida", "Ya existe una presentación con ese nombre.", Alert.AlertType.WARNING);
                return;
            }
            presentaciones.add(new PresentacionVenta(nombre, factor, precio, unidadBaseField.getText().trim()));
            presentacionNombreField.clear();
            presentacionFactorField.clear();
            presentacionPrecioField.clear();
        } catch (NumberFormatException e) {
            mostrarAlerta("Datos inválidos", "La equivalencia debe ser un entero y el precio debe ser numérico.", Alert.AlertType.WARNING);
        }
    }

    private void actualizarOpcionesReposicion() {
        if (reposicionPresentacionCombo == null) {
            return;
        }
        ObservableList<PresentacionVenta> opciones = FXCollections.observableArrayList();
        String unidad = unidadBaseField.getText() == null || unidadBaseField.getText().isBlank()
                ? "unidad" : unidadBaseField.getText().trim();
        double precioBase = 0;
        try {
            precioBase = Double.parseDouble(precioVentaField.getText().trim());
        } catch (NumberFormatException ignored) {
            // El precio se validará al guardar el formulario.
        }
        opciones.add(new PresentacionVenta(unidad, 1, precioBase, unidad));
        presentaciones.forEach(presentacion -> presentacion.setUnidadBase(unidad));
        opciones.addAll(presentaciones);
        PresentacionVenta seleccionAnterior = reposicionPresentacionCombo.getValue();
        reposicionPresentacionCombo.setItems(opciones);
        reposicionPresentacionCombo.setValue(seleccionAnterior != null && opciones.contains(seleccionAnterior)
                ? seleccionAnterior : opciones.get(0));
    }

    private void sumarReposicion() {
        PresentacionVenta presentacion = reposicionPresentacionCombo.getValue();
        try {
            int cantidadARecibir = Integer.parseInt(reposicionCantidadField.getText().trim());
            int stockActual = Integer.parseInt(cantidadField.getText().trim());
            if (presentacion == null || cantidadARecibir <= 0 || stockActual < 0) {
                mostrarAlerta("Datos inválidos", "Indica una cantidad positiva y un stock actual válido.", Alert.AlertType.WARNING);
                return;
            }
            int cantidadBase = Math.multiplyExact(cantidadARecibir, presentacion.getUnidadesBase());
            cantidadField.setText(String.valueOf(Math.addExact(stockActual, cantidadBase)));
            reposicionCantidadField.clear();
        } catch (NumberFormatException | ArithmeticException e) {
            mostrarAlerta("Datos inválidos", "La reposición debe ser un entero válido y no exceder el límite del inventario.", Alert.AlertType.WARNING);
        }
    }

    private boolean actualizarOAgregarProducto(Productos productoExistente) {
        String nombre = nombreField.getText().trim();
        if (nombre.isEmpty()) {
            return mostrarError("El nombre no puede estar vacío.");
        }
        if (unidadBaseField.getText().trim().isEmpty()) {
            return mostrarError("La unidad base no puede estar vacía.");
        }

        if (!validarCamposNumericos(precioField, precioVentaField, cantidadField)) {
            return false;
        }

        double precio = Double.parseDouble(precioField.getText().trim());
        double precioVenta = Double.parseDouble(precioVentaField.getText().trim());
        double porcentajeGanancia = 0.0;
        String porcentajeText = porcentajeGananciaField.getText().trim();
        if (!porcentajeText.isEmpty()) {
            try {
                porcentajeGanancia = Double.parseDouble(porcentajeText);
                if (porcentajeGanancia < 0) {
                    return mostrarError("El porcentaje de ganancia no puede ser negativo.");
                }
            } catch (NumberFormatException e) {
                return mostrarError("El porcentaje de ganancia debe ser un número válido.");
            }
        }

        int cantidad = Integer.parseInt(cantidadField.getText().trim());

        try {
            if (productoExistente != null) {
                productoExistente.setNombre(nombre);
                productoExistente.setPrecio(precio);
                productoExistente.setPrecioParaVender(precioVenta);
                productoExistente.setPorcentajeGanancia(porcentajeGanancia);
                productoExistente.setCantidad(cantidad);
                productoExistente.setUnidadBase(unidadBaseField.getText().trim());
                productoExistente.setPresentaciones(new java.util.ArrayList<>(presentaciones));

                try {
                    ProductoService.actualizarProducto(productoExistente);
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Error al actualizar el producto", e);
                    return mostrarError("No se pudo actualizar el producto en la base de datos: " + e.getMessage());
                }
            } else {
                Productos nuevoProducto = new Productos("", nombre, precio, precioVenta,
                    porcentajeGanancia, cantidad);
                nuevoProducto.setUnidadBase(unidadBaseField.getText().trim());
                nuevoProducto.setPresentaciones(new java.util.ArrayList<>(presentaciones));

                try {
                    ProductoService.guardarProducto(nuevoProducto);
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Error al guardar el producto", e);
                    return mostrarError("No se pudo guardar el producto en la base de datos: " + e.getMessage());
                }

                if (productos != null) {
                    productos.add(nuevoProducto);
                }
            }
            return true;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al guardar el producto", e);
            return mostrarError("Error al guardar el producto: " + e.getMessage());
        }
    }

    private boolean eliminarProducto() {
        String idProducto = idProductoField != null ? idProductoField.getText().trim() : "";
        if (idProducto.isEmpty()) {
            return mostrarError("Debes ingresar un ID de producto válido.");
        }

        try {
            if (ProductoService.buscarProductoPorId(idProducto) == null) {
                return mostrarError("No se encontró un producto con ese ID.");
            }

            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar eliminación");
            confirmacion.setHeaderText("¿Está seguro de eliminar este producto?");
            confirmacion.setContentText("Esta acción no se puede deshacer.");

            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                ProductoService.eliminarProducto(idProducto);
                if (productos != null) {
                    productos.removeIf(p -> p.getIdProducto().equals(idProducto));
                }
                return true;
            }
            return false;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al eliminar el producto", e);
            return mostrarError("Error al eliminar el producto: " + e.getMessage());
        }
    }

    private boolean validarCamposNumericos(TextField precioField, TextField precioVentaField,
                                           TextField cantidadField) {
        try {
            if (precioField.getText().trim().isEmpty() ||
                precioVentaField.getText().trim().isEmpty() ||
                cantidadField.getText().trim().isEmpty()) {
                return mostrarError("El precio de ingreso, el precio de venta y la cantidad son obligatorios.");
            }

            double precio = Double.parseDouble(precioField.getText().trim());
            double precioVenta = Double.parseDouble(precioVentaField.getText().trim());
            double porcentajeGanancia = 0;
            if (!porcentajeGananciaField.getText().trim().isEmpty()) {
                porcentajeGanancia = Double.parseDouble(porcentajeGananciaField.getText().trim());
            }
            int cantidad = Integer.parseInt(cantidadField.getText().trim());

            if (!Double.isFinite(precio) || !Double.isFinite(precioVenta) ||
                !Double.isFinite(porcentajeGanancia) || precio < 0 || precioVenta <= 0 ||
                porcentajeGanancia < 0 || cantidad < 0) {
                return mostrarError("Los precios deben ser válidos (el precio de venta debe ser mayor que cero) y la cantidad y el porcentaje no pueden ser negativos.");
            }
            return true;
        } catch (NumberFormatException e) {
            return mostrarError("Datos inválidos. Verifica los valores numéricos.");
        }
    }

    private boolean mostrarError(String mensaje) {
        mostrarAlerta("Error", mensaje, Alert.AlertType.ERROR);
        return false;
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        mostrarAlerta(titulo, mensaje, Alert.AlertType.INFORMATION);
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        try {
            Alert alerta = new Alert(tipo);
            alerta.setTitle(titulo);
            alerta.setHeaderText(null);
            alerta.setContentText(mensaje);
            alerta.showAndWait();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al mostrar la alerta", e);
            System.err.println(titulo + ": " + mensaje);
        }
    }
}
