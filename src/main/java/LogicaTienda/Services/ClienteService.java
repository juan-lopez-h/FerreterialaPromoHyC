package LogicaTienda.Services;

import LogicaTienda.Data.H2Database;
import LogicaTienda.Model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ClienteService {
    private ClienteService() {
    }

    public static List<Cliente> buscarClientes(String filtro) {
        String texto = filtro == null ? "" : filtro.trim().toLowerCase(Locale.ROOT);
        String sql = "SELECT identificacion, nombre, tipo_documento, email, telefono FROM clientes "
                + (texto.isEmpty() ? "" : "WHERE LOWER(nombre) LIKE ? OR LOWER(identificacion) LIKE ? ")
                + "ORDER BY nombre";
        List<Cliente> clientes = new ArrayList<>();

        try (Connection connection = H2Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (!texto.isEmpty()) {
                String patron = "%" + texto + "%";
                statement.setString(1, patron);
                statement.setString(2, patron);
            }
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    clientes.add(new Cliente(
                            results.getString("identificacion"),
                            results.getString("nombre"),
                            results.getString("tipo_documento"),
                            results.getString("email"),
                            results.getString("telefono")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar los clientes", e);
        }

        return clientes;
    }

    public static void registrarCliente(Cliente cliente) {
        validar(cliente);
        String sql = "INSERT INTO clientes (identificacion, nombre, tipo_documento, email, telefono) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = H2Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            asignarDatos(statement, cliente);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo registrar el cliente. Verifique que su documento no esté repetido.", e);
        }
    }

    public static void actualizarCliente(String identificacionOriginal, Cliente cliente) {
        validar(cliente);
        String sql = "UPDATE clientes SET identificacion = ?, nombre = ?, tipo_documento = ?, email = ?, telefono = ? "
                + "WHERE identificacion = ?";
        try (Connection connection = H2Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            asignarDatos(statement, cliente);
            statement.setString(6, identificacionOriginal);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("El cliente que intenta actualizar ya no existe.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el cliente. Verifique que su documento no esté repetido.", e);
        }
    }

    private static void asignarDatos(PreparedStatement statement, Cliente cliente) throws SQLException {
        statement.setString(1, cliente.getIdentificacion().trim());
        statement.setString(2, cliente.getNombre().trim());
        statement.setString(3, cliente.getTipoDocumento().trim());
        statement.setString(4, valorOpcional(cliente.getEmail()));
        statement.setString(5, valorOpcional(cliente.getTelefono()));
    }

    private static String valorOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private static void validar(Cliente cliente) {
        if (cliente == null || cliente.getIdentificacion() == null || cliente.getIdentificacion().isBlank()
                || cliente.getNombre() == null || cliente.getNombre().isBlank()
                || cliente.getTipoDocumento() == null || cliente.getTipoDocumento().isBlank()) {
            throw new IllegalArgumentException("Nombre, tipo de documento e identificación son obligatorios.");
        }
        if (!cliente.getIdentificacion().trim().matches("^[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("La identificación solo puede contener letras, números, puntos o guiones.");
        }
    }
}
