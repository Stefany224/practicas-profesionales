package cl.ipss.practicas.dto;

import cl.ipss.practicas.validation.Correo;
import cl.ipss.practicas.validation.Formatos;
import cl.ipss.practicas.validation.Nombre;
import cl.ipss.practicas.validation.Telefono;
import cl.ipss.practicas.validation.TextoLetras;
import jakarta.validation.constraints.Pattern;

public class JefeDirectoForm {

    @Nombre
    @Pattern(regexp = "^\\S+(?: \\S+)+$", message = "Escribe nombre y apellido")
    private String nombre;

    @TextoLetras
    private String cargo;

    @Correo
    private String email;

    @Telefono
    private String telefono;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = Formatos.correo(email); }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = Formatos.telefono(telefono); }
}
