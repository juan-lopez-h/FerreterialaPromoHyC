package LogicaTienda.Model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Productos implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String idProducto;
    private String nombre;
    private double precio;
    private double precioParaVender;
    private double porcentajeGanancia;
    private int cantidad;
    private String unidadBase;
    private String unidadVenta;
    private int factorConversion;
    private List<PresentacionVenta> presentaciones;

    // No-arg constructor
    public Productos() {
        this.idProducto = "";
        this.nombre = "";
        this.precio = 0.0;
        this.precioParaVender = 0.0;
        this.porcentajeGanancia = 0.0;
        this.cantidad = 0;
        this.unidadBase = "unidad";
        this.unidadVenta = "unidad";
        this.factorConversion = 1;
        this.presentaciones = new ArrayList<>();
    }

    public Productos(String idProducto, String nombre, double precio, int cantidad) {
        this();
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.porcentajeGanancia = 0;
        this.precioParaVender = precio;
    }

    public Productos(String idProducto, String nombre, double precio, double porcentajeGanancia, int cantidad) {
        this();
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.precio = precio;
        this.porcentajeGanancia = porcentajeGanancia;
        this.cantidad = cantidad;
        calcularPrecioVenta();
    }

    public Productos(String idProducto, String nombre, double precio, double precioParaVender,
                     double porcentajeGanancia, int cantidad) {
        this();
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.precio = precio;
        this.precioParaVender = precioParaVender;
        this.porcentajeGanancia = porcentajeGanancia;
        this.cantidad = cantidad;
    }

    public void calcularPrecioVenta() {
        double precioConGanancia = this.precio * (1 + (this.porcentajeGanancia / 100));
        this.precioParaVender = Math.round(precioConGanancia);
    }

    /** Cantidad que esta línea de venta consume del inventario en unidad base. */
    public int getCantidadEnUnidadBase() {
        if (cantidad < 0 || factorConversion < 1) {
            throw new IllegalStateException("La cantidad y el factor de conversión deben ser válidos.");
        }
        return Math.multiplyExact(cantidad, factorConversion);
    }

    public String getResumenExistencia() {
        String unidad = unidadBase == null || unidadBase.isBlank() ? "unidad" : unidadBase;
        String base = cantidad + " " + unidad;
        if (presentaciones == null || presentaciones.isEmpty()) {
            return base;
        }

        StringBuilder resumen = new StringBuilder(base);
        for (PresentacionVenta presentacion : presentaciones) {
            if (presentacion == null || presentacion.getUnidadesBase() <= 1) {
                continue;
            }
            int cantidadPresentaciones = cantidad / presentacion.getUnidadesBase();
            if (cantidadPresentaciones > 0) {
                resumen.append(" (o ").append(cantidadPresentaciones).append(" ")
                        .append(presentacion.getNombre()).append(")");
            }
        }
        return resumen.toString();
    }

    @Override
    public String toString() {
        return "nombre del producto: " + this.nombre + " ID del producto: " + this.idProducto + " cantidad en almacen: " + this.cantidad + " el precio de costo: " + this.precio + " el precio de venta: " + this.precioParaVender;
    }
}
