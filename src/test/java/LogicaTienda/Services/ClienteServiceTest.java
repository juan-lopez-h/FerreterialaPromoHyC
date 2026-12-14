package LogicaTienda.Services;

import LogicaTienda.Model.Cliente;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClienteServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void registraBuscaYActualizaClientes() {
        String homeOriginal = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toString());
        try {
            ClienteService.registrarCliente(new Cliente(
                    "123456", "Ana Pérez", "Cédula de ciudadanía", "ana@example.com", "3001234567"
            ));

            assertEquals(1, ClienteService.buscarClientes("ana").size());
            assertEquals(1, ClienteService.buscarClientes("123").size());

            ClienteService.actualizarCliente("123456", new Cliente(
                    "654321", "Ana Gómez", "Cédula de ciudadanía", "ana.gomez@example.com", "3007654321"
            ));

            assertTrue(ClienteService.buscarClientes("123456").isEmpty());
            Cliente actualizado = ClienteService.buscarClientes("654321").get(0);
            assertEquals("Ana Gómez", actualizado.getNombre());
            assertEquals("ana.gomez@example.com", actualizado.getEmail());
        } finally {
            if (homeOriginal == null) {
                System.clearProperty("user.home");
            } else {
                System.setProperty("user.home", homeOriginal);
            }
        }
    }
}
