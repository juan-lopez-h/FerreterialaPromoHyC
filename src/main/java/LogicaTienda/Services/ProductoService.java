package LogicaTienda.Services;

import LogicaTienda.Data.H2Database;
import LogicaTienda.Model.Productos;
import LogicaTienda.Model.PresentacionVenta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProductoService {
    private ProductoService() {
    }

    public static List<Productos> obtenerTodosLosProductos() {
        List<Productos> productos = new ArrayList<>();
        String sql = "SELECT id_producto, nombre, precio, precio_para_vender, porcentaje_ganancia, cantidad, unidad_base FROM productos ORDER BY nombre";

        try (Connection conn = H2Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                productos.add(mapProducto(rs, conn));
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener productos: " + e.getMessage());
        }

        return productos;
    }

    public static Productos buscarProductoPorId(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }

        String sql = "SELECT id_producto, nombre, precio, precio_para_vender, porcentaje_ganancia, cantidad, unidad_base FROM productos WHERE id_producto = ?";

        try (Connection conn = H2Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProducto(rs, conn);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar producto por ID: " + e.getMessage());
        }

        return null;
    }

    public static void guardarProducto(Productos producto) {
        if (producto == null) {
            return;
        }

        if (producto.getIdProducto() == null || producto.getIdProducto().isBlank()) {
            producto.setIdProducto(generarIdProductoUnico());
        }

        if (buscarProductoPorId(producto.getIdProducto()) != null) {
            actualizarProducto(producto);
            return;
        }

        String sql = "INSERT INTO productos (id_producto, nombre, precio, precio_para_vender, porcentaje_ganancia, cantidad, unidad_base) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = H2Database.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, producto.getIdProducto());
                ps.setString(2, producto.getNombre());
                ps.setDouble(3, producto.getPrecio());
                ps.setDouble(4, producto.getPrecioParaVender());
                ps.setDouble(5, producto.getPorcentajeGanancia());
                ps.setInt(6, producto.getCantidad());
                ps.setString(7, normalizarUnidadBase(producto.getUnidadBase()));
                ps.executeUpdate();
            }
            reemplazarPresentaciones(conn, producto);
            conn.commit();
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo guardar el producto: " + e.getMessage(), e);
        }
    }

    public static void actualizarProducto(Productos producto) {
        if (producto == null || producto.getIdProducto() == null || producto.getIdProducto().isBlank()) {
            return;
        }

        String sql = "UPDATE productos SET nombre = ?, precio = ?, precio_para_vender = ?, porcentaje_ganancia = ?, cantidad = ?, unidad_base = ? WHERE id_producto = ?";

        try (Connection conn = H2Database.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, producto.getNombre());
                ps.setDouble(2, producto.getPrecio());
                ps.setDouble(3, producto.getPrecioParaVender());
                ps.setDouble(4, producto.getPorcentajeGanancia());
                ps.setInt(5, producto.getCantidad());
                ps.setString(6, normalizarUnidadBase(producto.getUnidadBase()));
                ps.setString(7, producto.getIdProducto());
                ps.executeUpdate();
            }
            reemplazarPresentaciones(conn, producto);
            conn.commit();
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el producto: " + e.getMessage(), e);
        }
    }

    public static void eliminarProducto(String idProducto) {
        if (idProducto == null || idProducto.isBlank()) {
            return;
        }

        String sql = "DELETE FROM productos WHERE id_producto = ?";
        try (Connection conn = H2Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idProducto);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ No se pudo eliminar el producto: " + e.getMessage());
        }
    }

    public static void actualizarStock(String idProducto, int cantidad, boolean esVenta) {
        if (idProducto == null || idProducto.isBlank()) {
            System.err.println("Error: ID de producto no válido");
            return;
        }

        try (Connection conn = H2Database.getConnection()) {
            ajustarStock(conn, idProducto, cantidad, esVenta);
        } catch (SQLException e) {
            System.err.println("Error al actualizar la cantidad del producto " + idProducto + ": " + e.getMessage());
        }
    }

    static void ajustarStock(Connection conn, String idProducto, int cantidad, boolean esVenta) throws SQLException {
        if (idProducto == null || idProducto.isBlank()) {
            return;
        }

        String buscarSql = "SELECT cantidad FROM productos WHERE id_producto = ?";
        try (PreparedStatement buscar = conn.prepareStatement(buscarSql)) {
            buscar.setString(1, idProducto);
            try (ResultSet rs = buscar.executeQuery()) {
                if (!rs.next()) {
                    System.err.println("Producto no encontrado para actualizar la cantidad: " + idProducto);
                    return;
                }

                int cantidadActual = rs.getInt("cantidad");

                if (cantidad <= 0) {
                    throw new SQLException("La cantidad a ajustar debe ser mayor que cero.");
                }

                if (esVenta) {
                    if (cantidadActual < cantidad) {
                        throw new SQLException("Inventario insuficiente para el producto " + idProducto +
                                ": se requieren " + cantidad + " y hay " + cantidadActual + ".");
                    }
                    String updateSql = "UPDATE productos SET cantidad = cantidad - ? WHERE id_producto = ? AND cantidad >= ?";
                    try (PreparedStatement update = conn.prepareStatement(updateSql)) {
                        update.setInt(1, cantidad);
                        update.setString(2, idProducto);
                        update.setInt(3, cantidad);
                        if (update.executeUpdate() == 0) {
                            throw new SQLException("El inventario cambió y ya no alcanza para completar la venta.");
                        }
                    }
                } else {
                    String updateSql = "UPDATE productos SET cantidad = cantidad + ? WHERE id_producto = ?";
                    try (PreparedStatement update = conn.prepareStatement(updateSql)) {
                        update.setInt(1, cantidad);
                        update.setString(2, idProducto);
                        update.executeUpdate();
                    }
                }

                System.out.println("Cantidad actualizada para el producto " + idProducto +
                        ". Operación: " + (esVenta ? "Venta" : "Devolución") +
                        ", Cantidad solicitada: " + cantidad +
                        ", Cantidad previa: " + cantidadActual);
            }
        }
    }

    private static Productos mapProducto(ResultSet rs, Connection conn) throws SQLException {
        Productos producto = new Productos();
        producto.setIdProducto(rs.getString("id_producto"));
        producto.setNombre(rs.getString("nombre"));
        producto.setPrecio(rs.getDouble("precio"));
        producto.setPrecioParaVender(rs.getDouble("precio_para_vender"));
        producto.setPorcentajeGanancia(rs.getDouble("porcentaje_ganancia"));
        producto.setCantidad(rs.getInt("cantidad"));
        producto.setUnidadBase(rs.getString("unidad_base"));
        producto.setPresentaciones(obtenerPresentaciones(conn, producto.getIdProducto(), producto.getUnidadBase()));
        return producto;
    }

    private static List<PresentacionVenta> obtenerPresentaciones(Connection conn, String idProducto, String unidadBase) throws SQLException {
        List<PresentacionVenta> presentaciones = new ArrayList<>();
        String sql = "SELECT nombre, unidades_base, precio_venta FROM producto_presentaciones WHERE producto_id = ? ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                        presentaciones.add(new PresentacionVenta(
                            rs.getString("nombre"), rs.getInt("unidades_base"), rs.getDouble("precio_venta"), unidadBase));
                }
            }
        }
        return presentaciones;
    }

    private static void reemplazarPresentaciones(Connection conn, Productos producto) throws SQLException {
        try (PreparedStatement delete = conn.prepareStatement("DELETE FROM producto_presentaciones WHERE producto_id = ?")) {
            delete.setString(1, producto.getIdProducto());
            delete.executeUpdate();
        }

        if (producto.getPresentaciones() == null || producto.getPresentaciones().isEmpty()) {
            return;
        }

        String sql = "INSERT INTO producto_presentaciones (producto_id, nombre, unidades_base, precio_venta) VALUES (?, ?, ?, ?)";
        try (PreparedStatement insert = conn.prepareStatement(sql)) {
            for (PresentacionVenta presentacion : producto.getPresentaciones()) {
                if (presentacion == null || presentacion.getNombre() == null || presentacion.getNombre().isBlank() ||
                        presentacion.getUnidadesBase() <= 1 || !Double.isFinite(presentacion.getPrecioVenta()) ||
                        presentacion.getPrecioVenta() <= 0) {
                    throw new SQLException("Cada presentación debe tener nombre, equivalencia mayor a 1 y precio positivo.");
                }
                insert.setString(1, producto.getIdProducto());
                insert.setString(2, presentacion.getNombre().trim());
                insert.setInt(3, presentacion.getUnidadesBase());
                insert.setDouble(4, presentacion.getPrecioVenta());
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    private static String normalizarUnidadBase(String unidadBase) {
        return unidadBase == null || unidadBase.isBlank() ? "unidad" : unidadBase.trim();
    }

    private static String generarIdProductoUnico() {
        String id;
        do {
            id = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (buscarProductoPorId(id) != null);
        return id;
    }
}
