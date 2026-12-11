package cl.ipss.practicas.mapper;

import cl.ipss.practicas.dto.EmpresaForm;
import cl.ipss.practicas.dto.JefeDirectoForm;
import cl.ipss.practicas.dto.OpcionUsuario;
import cl.ipss.practicas.dto.PracticaForm;
import cl.ipss.practicas.dto.PracticaResponse;
import cl.ipss.practicas.entity.Empresa;
import cl.ipss.practicas.entity.Estudiante;
import cl.ipss.practicas.entity.JefeDirecto;
import cl.ipss.practicas.entity.Practica;
import cl.ipss.practicas.entity.Profesor;
import cl.ipss.practicas.entity.Usuario;
import cl.ipss.practicas.enums.Carrera;
import cl.ipss.practicas.enums.EstadoPractica;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class PracticaMapper {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final Clock reloj;

    public PracticaMapper(Clock reloj) {
        this.reloj = reloj;
    }

    public PracticaResponse aRespuesta(Practica p) {
        Estudiante e = p.getEstudiante();
        Empresa em = p.getEmpresa();
        JefeDirecto j = p.getJefeDirecto();
        Profesor pr = p.getProfesor();
        return new PracticaResponse(p.getId(),
                e.getId(), e.getNombreCompleto(), e.getRut(), e.getCarrera().getEtiqueta(), e.getEmail(), e.getTelefono(),
                em.getNombre(), em.getRut(), em.getRubro(), em.getDireccion() + ", " + em.getComuna(), em.getTelefono(), em.getEmail(),
                j.getNombre(), j.getCargo(), j.getEmail(), j.getTelefono(),
                pr.getId(), pr.getNombreCompleto(), pr.getEmail(), pr.getDepartamento().getEtiqueta(),
                p.getFechaInicio(), p.getFechaTermino(), p.getDescripcion(),
                EstadoPractica.segun(p.getFechaInicio(), p.getFechaTermino(), LocalDate.now(reloj)),
                p.getCreadoPor(), p.getCreadoEn(), p.getModificadoPor(), p.getModificadoEn());
    }

    public PracticaForm aFormulario(Practica p) {
        PracticaForm form = new PracticaForm();
        form.setEstudianteId(p.getEstudiante().getId());
        form.setProfesorId(p.getProfesor().getId());
        form.setFechaInicio(p.getFechaInicio());
        form.setFechaTermino(p.getFechaTermino());
        form.setDescripcion(p.getDescripcion());
        form.setVersion(p.getVersion());
        Empresa em = p.getEmpresa();
        EmpresaForm empresa = form.getEmpresa();
        empresa.setRut(em.getRut());
        empresa.setNombre(em.getNombre());
        empresa.setRubro(em.getRubro());
        empresa.setDireccion(em.getDireccion());
        empresa.setComuna(em.getComuna());
        empresa.setTelefono(em.getTelefono());
        empresa.setEmail(em.getEmail());
        JefeDirecto j = p.getJefeDirecto();
        JefeDirectoForm jefe = form.getJefeDirecto();
        jefe.setNombre(j.getNombre());
        jefe.setCargo(j.getCargo());
        jefe.setEmail(j.getEmail());
        jefe.setTelefono(j.getTelefono());
        return form;
    }

    // Copia en la empresa los datos del formulario, el rut no se toca porque es lo que la identifica
    public void actualizarEmpresa(Empresa empresa, EmpresaForm form) {
        empresa.setNombre(form.getNombre());
        empresa.setRubro(form.getRubro());
        empresa.setDireccion(form.getDireccion());
        empresa.setComuna(form.getComuna());
        empresa.setTelefono(form.getTelefono());
        empresa.setEmail(form.getEmail());
    }

    public void actualizarJefe(JefeDirecto jefe, JefeDirectoForm form) {
        jefe.setNombre(form.getNombre());
        jefe.setCargo(form.getCargo());
        jefe.setEmail(form.getEmail());
        jefe.setTelefono(form.getTelefono());
    }

    public Map<String, String> foto(Practica p) {
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("estudiante", p.getEstudiante().getNombreCompleto());
        datos.put("empresa", p.getEmpresa().getNombre());
        datos.put("jefeDirecto", p.getJefeDirecto().getNombre() + ", " + p.getJefeDirecto().getCargo());
        datos.put("profesorSupervisor", p.getProfesor().getNombreCompleto());
        datos.put("fechaInicio", p.getFechaInicio().format(FECHA));
        datos.put("fechaTermino", p.getFechaTermino().format(FECHA));
        datos.put("descripcion", p.getDescripcion());
        return datos;
    }

    public OpcionUsuario aOpcion(Usuario u, Carrera area) {
        return new OpcionUsuario(u.getId(), u.getNombreCompleto() + " · " + area.getEtiqueta(), area.name());
    }
}
