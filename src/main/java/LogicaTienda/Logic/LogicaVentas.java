package LogicaTienda.Logic;

import LogicaTienda.Model.Productos;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class LogicaVentas {
    private List<Productos> listaProductos;

    public LogicaVentas() {
        this.listaProductos = new ArrayList<>(); // Se inicializa la lista
    }

    public boolean vender(Productos productoVenta, int cantidad) {
        if (productoVenta == null || cantidad <= 0 || productoVenta.getFactorConversion() < 1) {
            return false;
        }

        int ubicacion = listaProductos.indexOf(productoVenta);
        Productos producto = ubicacion >= 0 ? listaProductos.get(ubicacion) : productoVenta;
        int cantidadEnUnidadBase;
        try {
            cantidadEnUnidadBase = Math.multiplyExact(cantidad, productoVenta.getFactorConversion());
        } catch (ArithmeticException e) {
            return false;
        }
        if (producto.getCantidad() >= cantidadEnUnidadBase) {
            producto.setCantidad(producto.getCantidad() - cantidadEnUnidadBase);
            return true;
        }
        return false;
    }

    public boolean actualizarTodosPrecios(double porcentajeCambio) {
        if (listaProductos.isEmpty()) return false;

        for (Productos producto : listaProductos) {
            double nuevoPrecio = producto.getPrecio() * (1 + porcentajeCambio / 100);
            producto.setPrecio(nuevoPrecio);
        }
        return true;
    }

    public boolean actualizarListaProductos(List<Productos> nuevaLista) {
        if (nuevaLista == null || nuevaLista.isEmpty()) return false;

        listaProductos.clear();
        listaProductos.addAll(nuevaLista);
        return true;
    }

    public boolean limpiarListaProductos() {
        if (listaProductos.isEmpty()) return false;

        listaProductos.clear();
        return true;
    }

}
