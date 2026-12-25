package org.tiendaGUI.DTO;

import lombok.Getter;

@Getter
public class ProductoSimpleDTO {

    private String idProducto;
    private String nombre;
    private double precio;
    private int cantidad;
    private String unidadBase;

    public ProductoSimpleDTO(String idProducto,
                             String nombre,
                             double precio,
                             int cantidad) {
        this(idProducto, nombre, precio, cantidad, "unidad");
    }

    public ProductoSimpleDTO(String idProducto,
                             String nombre,
                             double precio,
                             int cantidad,
                             String unidadBase) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.unidadBase = unidadBase == null || unidadBase.isBlank() ? "unidad" : unidadBase;
    }

    public String getCantidadTexto() {
        return cantidad + " " + unidadBase;
    }

    public String getPrecioTexto() {
        return String.format("$%,.2f / %s", precio, unidadBase);
    }
}
