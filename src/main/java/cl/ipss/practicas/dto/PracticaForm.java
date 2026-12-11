package cl.ipss.practicas.dto;

import cl.ipss.practicas.validation.Descripcion;
import cl.ipss.practicas.validation.FechasPractica;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@FechasPractica
public class PracticaForm {

    // Solo se usa al crear, si quien registra es un estudiante el service lo ignora y usa su propio id
    private Long estudianteId;

    @NotNull(message = "Elige el profesor supervisor")
    private Long profesorId;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de término es obligatoria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaTermino;

    @Descripcion
    private String descripcion;

    @Valid
    private EmpresaForm empresa = new EmpresaForm();

    @Valid
    private JefeDirectoForm jefeDirecto = new JefeDirectoForm();

    // Version que tenia la practica al abrir el formulario, sirve para detectar si otro la cambio mientras tanto
    private Long version;

    public Long getEstudianteId() { return estudianteId; }
    public void setEstudianteId(Long estudianteId) { this.estudianteId = estudianteId; }
    public Long getProfesorId() { return profesorId; }
    public void setProfesorId(Long profesorId) { this.profesorId = profesorId; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaTermino() { return fechaTermino; }
    public void setFechaTermino(LocalDate fechaTermino) { this.fechaTermino = fechaTermino; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public EmpresaForm getEmpresa() { return empresa; }
    public void setEmpresa(EmpresaForm empresa) { this.empresa = empresa; }
    public JefeDirectoForm getJefeDirecto() { return jefeDirecto; }
    public void setJefeDirecto(JefeDirectoForm jefeDirecto) { this.jefeDirecto = jefeDirecto; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
