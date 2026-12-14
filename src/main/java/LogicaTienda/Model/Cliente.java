package LogicaTienda.Model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Cliente {
    private String identificacion;
    private String nombre;
    private String tipoDocumento;
    private String email;
    private String telefono;

    public Cliente() {
    }

    public Cliente(String identificacion, String nombre, String tipoDocumento, String email, String telefono) {
        this.identificacion = identificacion;
        this.nombre = nombre;
        this.tipoDocumento = tipoDocumento;
        this.email = email;
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return nombre + " (" + identificacion + ")";
    }
}
