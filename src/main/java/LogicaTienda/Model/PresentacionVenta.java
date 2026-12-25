package LogicaTienda.Model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class PresentacionVenta implements Serializable {
    private String nombre;
    private int unidadesBase;
    private double precioVenta;
    private String unidadBase;

    public PresentacionVenta() {
        this("unidad", 1, 0.0, "unidad");
    }

    public PresentacionVenta(String nombre, int unidadesBase, double precioVenta) {
        this(nombre, unidadesBase, precioVenta, "unidad base");
    }

    public PresentacionVenta(String nombre, int unidadesBase, double precioVenta, String unidadBase) {
        this.nombre = nombre;
        this.unidadesBase = unidadesBase;
        this.precioVenta = precioVenta;
        this.unidadBase = unidadBase;
    }

    @Override
    public String toString() {
        return nombre + " (" + unidadesBase + " " + unidadBase + ") — $" + String.format("%,.2f", precioVenta);
    }
}