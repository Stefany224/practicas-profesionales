package cl.ipss.practicas.entity;

import cl.ipss.practicas.enums.Carrera;
import cl.ipss.practicas.enums.Rol;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "estudiante")
@DiscriminatorValue("ESTUDIANTE")
@PrimaryKeyJoinColumn(name = "id")
public class Estudiante extends Usuario {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Carrera carrera;

    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(nullable = false, length = 120)
    private String direccion;

    @Override
    public Rol getRol() {
        return Rol.ESTUDIANTE;
    }

    public Carrera getCarrera() { return carrera; }
    public void setCarrera(Carrera carrera) { this.carrera = carrera; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
