package LogicaTienda.Logic;

import LogicaTienda.Model.Productos;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LogicaEstadisticaTest {

    @Test
    void valorInventarioSeCalculaConPrecioDeIngreso() {
        Productos producto = new Productos("P1", "Martillo", 1000.0, 1750.0, 0.0, 3);

        double valorInventario = new LogicaEstadistica(List.of(producto)).calcularValorTotalInventario();

        assertEquals(3000.0, valorInventario);
    }

    @Test
    void precioVentaManualNoDependeDelPorcentajeOpcional() {
        Productos producto = new Productos("P1", "Martillo", 1000.0, 1750.0, 0.0, 1);

        assertEquals(1000.0, producto.getPrecio());
        assertEquals(1750.0, producto.getPrecioParaVender());
        assertEquals(0.0, producto.getPorcentajeGanancia());
    }
}
