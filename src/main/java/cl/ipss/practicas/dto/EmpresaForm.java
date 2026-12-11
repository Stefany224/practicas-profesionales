package cl.ipss.practicas.dto;

import cl.ipss.practicas.validation.Correo;
import cl.ipss.practicas.validation.Direccion;
import cl.ipss.practicas.validation.Formatos;
import cl.ipss.practicas.validation.NombreEmpresa;
import cl.ipss.practicas.validation.Rut;
import cl.ipss.practicas.validation.Telefono;
import cl.ipss.practicas.validation.TextoLetras;
import jakarta.validation.constraints.NotBlank;

public class EmpresaForm {

    @NotBlank(message = "El RUT de la empresa es obligatorio")
    @Rut
    private String rut;

    @NombreEmpresa
    private String nombre;

    @TextoLetras
    private String rubro;

    @Direccion
    private String direccion;

    @TextoLetras
    private String comuna;

    @Telefono
    private String telefono;

    @Correo
    private String email;

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = Formatos.rut(rut); }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getRubro() { return rubro; }
    public void setRubro(String rubro) { this.rubro = rubro; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getComuna() { return comuna; }
    public void setComuna(String comuna) { this.comuna = comuna; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = Formatos.telefono(telefono); }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = Formatos.correo(email); }
}
