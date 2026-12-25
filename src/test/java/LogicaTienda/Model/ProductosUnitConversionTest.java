package LogicaTienda.Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductosUnitConversionTest {
    @Test
    void convertsSacksToBaseKilograms() {
        Productos line = new Productos();
        line.setCantidad(3);
        line.setUnidadVenta("bulto");
        line.setFactorConversion(50);

        assertEquals(150, line.getCantidadEnUnidadBase());
    }

    @Test
    void rejectsInvalidConversionFactor() {
        Productos line = new Productos();
        line.setCantidad(1);
        line.setFactorConversion(0);

        assertThrows(IllegalStateException.class, line::getCantidadEnUnidadBase);
    }

    @Test
    void detectsConversionOverflow() {
        Productos line = new Productos();
        line.setCantidad(Integer.MAX_VALUE);
        line.setFactorConversion(2);

        assertThrows(ArithmeticException.class, line::getCantidadEnUnidadBase);
    }

    @Test
    void showsKilogramsAndBulkPresentationFromSameStock() {
        Productos producto = new Productos();
        producto.setUnidadBase("kilo");
        producto.setCantidad(250);
        producto.setPresentaciones(java.util.List.of(
                new PresentacionVenta("bulto", 50, 36000.0, "kilo")
        ));

        assertEquals("250 kilo (o 5 bulto)", producto.getResumenExistencia());
    }
}