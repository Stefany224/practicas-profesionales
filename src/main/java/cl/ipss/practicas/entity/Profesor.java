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

@Entity
@Table(name = "profesor")
@DiscriminatorValue("PROFESOR")
@PrimaryKeyJoinColumn(name = "id")
public class Profesor extends Usuario {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Carrera departamento;

    @Override
    public Rol getRol() {
        return Rol.PROFESOR;
    }

    public Carrera getDepartamento() { return departamento; }
    public void setDepartamento(Carrera departamento) { this.departamento = departamento; }
}
