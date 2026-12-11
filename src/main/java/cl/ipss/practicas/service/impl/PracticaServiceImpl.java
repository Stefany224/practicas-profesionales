package cl.ipss.practicas.service.impl;

import cl.ipss.practicas.audit.PracticaAuditadaEvent;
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
import cl.ipss.practicas.enums.AccionAuditoria;
import cl.ipss.practicas.enums.Carrera;
import cl.ipss.practicas.exception.DatoInvalidoException;
import cl.ipss.practicas.exception.PracticaModificadaException;
import cl.ipss.practicas.exception.RecursoNoEncontradoException;
import cl.ipss.practicas.mapper.PracticaMapper;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.EstudianteRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import cl.ipss.practicas.repository.PracticaRepository;
import cl.ipss.practicas.repository.ProfesorRepository;
import cl.ipss.practicas.security.UsuarioSesion;
import cl.ipss.practicas.service.PracticaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PracticaServiceImpl implements PracticaService {

    private static final Logger log = LoggerFactory.getLogger(PracticaServiceImpl.class);

    private final PracticaRepository practicaRepository;
    private final EstudianteRepository estudianteRepository;
    private final ProfesorRepository profesorRepository;
    private final EmpresaRepository empresaRepository;
    private final JefeDirectoRepository jefeDirectoRepository;
    private final PracticaMapper mapper;
    private final ApplicationEventPublisher eventos;

    public PracticaServiceImpl(PracticaRepository practicaRepository, EstudianteRepository estudianteRepository,
                               ProfesorRepository profesorRepository, EmpresaRepository empresaRepository,
                               JefeDirectoRepository jefeDirectoRepository, PracticaMapper mapper,
                               ApplicationEventPublisher eventos) {
        this.practicaRepository = practicaRepository;
        this.estudianteRepository = estudianteRepository;
        this.profesorRepository = profesorRepository;
        this.empresaRepository = empresaRepository;
        this.jefeDirectoRepository = jefeDirectoRepository;
        this.mapper = mapper;
        this.eventos = eventos;
    }

    @Override
    public List<PracticaResponse> listar(UsuarioSesion usuario, String texto, boolean soloMias) {
        List<Practica> practicas;
        if (usuario.esProfesor()) {
            String patron = texto == null || texto.isBlank() ? null : "%" + texto.trim().toLowerCase() + "%";
            practicas = practicaRepository.buscar(soloMias ? usuario.getId() : null, patron);
        } else {
            practicas = practicaRepository.findByEstudianteIdOrderByFechaInicioDesc(usuario.getId());
        }
        return practicas.stream().map(mapper::aRespuesta).toList();
    }

    @Override
    public PracticaResponse obtener(Long id, UsuarioSesion usuario) {
        Practica practica = buscar(id);
        if (!usuario.esProfesor() && !practica.getEstudiante().getId().equals(usuario.getId())) {
            throw new AccessDeniedException("El estudiante " + usuario.getUsername() + " pidio la practica " + id);
        }
        return mapper.aRespuesta(practica);
    }

    @Override
    @PreAuthorize("hasRole('PROFESOR')")
    public PracticaForm formularioEdicion(Long id) {
        return mapper.aFormulario(buscar(id));
    }

    @Override
    @Transactional
    public Long crear(PracticaForm form, UsuarioSesion usuario) {
        Practica practica = new Practica();
        Long estudianteId = usuario.esProfesor() ? form.getEstudianteId() : usuario.getId();
        practica.setEstudiante(buscarEstudiante(estudianteId));
        aplicarDatos(practica, form, usuario.esProfesor());
        Practica guardada = practicaRepository.save(practica);
        publicar(guardada, AccionAuditoria.CREAR, usuario, Map.of(), mapper.foto(guardada));
        log.info("Practica {} creada por {}", guardada.getId(), usuario.getUsername());
        return guardada.getId();
    }

    // Actualiza una practica, la version del formulario debe ser la misma que la de la base,
    // si no es asi otra persona la cambio mientras se editaba y no se pisa ese cambio
    @Override
    @Transactional
    @PreAuthorize("hasRole('PROFESOR')")
    public boolean actualizar(Long id, PracticaForm form, UsuarioSesion usuario) {
        Practica practica = buscar(id);
        if (form.getVersion() == null || !form.getVersion().equals(practica.getVersion())) {
            throw new PracticaModificadaException();
        }
        Map<String, String> antes = mapper.foto(practica);
        aplicarDatos(practica, form, true);
        try {
            // flush manda el update ahora para que un choque de versiones se detecte dentro del metodo
            practicaRepository.saveAndFlush(practica);
        } catch (OptimisticLockingFailureException ex) {
            throw new PracticaModificadaException();
        }
        Map<String, String> despues = mapper.foto(practica);
        if (antes.equals(despues)) {
            return false;
        }
        publicar(practica, AccionAuditoria.ACTUALIZAR, usuario, antes, despues);
        log.info("Practica {} actualizada por {}", id, usuario.getUsername());
        return true;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('PROFESOR')")
    public void eliminar(Long id, UsuarioSesion usuario) {
        Practica practica = buscar(id);
        Map<String, String> antes = mapper.foto(practica);
        String resumen = resumen(practica);
        practicaRepository.delete(practica);
        eventos.publishEvent(new PracticaAuditadaEvent(id, AccionAuditoria.ELIMINAR, usuario.getUsername(),
                usuario.getRol().name(), resumen, antes, Map.of()));
        log.info("Practica {} eliminada por {}", id, usuario.getUsername());
    }

    @Override
    public List<OpcionUsuario> estudiantes() {
        return estudianteRepository.findByActivoTrueOrderByApellidosAscNombresAsc().stream()
                .map(e -> mapper.aOpcion(e, e.getCarrera()))
                .toList();
    }

    @Override
    public List<OpcionUsuario> profesores(Carrera area) {
        List<Profesor> profesores = area == null
                ? profesorRepository.findByActivoTrueOrderByApellidosAscNombresAsc()
                : profesorRepository.findByActivoTrueAndDepartamentoOrderByApellidosAscNombresAsc(area);
        return profesores.stream().map(p -> mapper.aOpcion(p, p.getDepartamento())).toList();
    }

    @Override
    public Carrera carreraDe(Long estudianteId) {
        return estudianteRepository.findById(estudianteId).map(Estudiante::getCarrera).orElse(null);
    }

    private Estudiante buscarEstudiante(Long estudianteId) {
        if (estudianteId == null) {
            throw new DatoInvalidoException("estudianteId", "Elige el estudiante");
        }
        return estudianteRepository.findById(estudianteId)
                .filter(Estudiante::isActivo)
                .orElseThrow(() -> new DatoInvalidoException("estudianteId", "El estudiante elegido no existe o no está activo"));
    }

    // El estudiante no se cambia al editar porque la practica es suya, si se equivocaron se elimina y se registra de nuevo
    private void aplicarDatos(Practica practica, PracticaForm form, boolean puedeEditarEmpresa) {
        Profesor profesor = profesorRepository.findById(form.getProfesorId())
                .filter(Profesor::isActivo)
                .orElseThrow(() -> new DatoInvalidoException("profesorId", "El profesor elegido no existe o no está activo"));
        Carrera carrera = practica.getEstudiante().getCarrera();
        if (profesor.getDepartamento() != carrera) {
            throw new DatoInvalidoException("profesorId", "El profesor supervisor debe ser del área de " + carrera.getEtiqueta());
        }
        Empresa empresa = obtenerEmpresa(form.getEmpresa(), puedeEditarEmpresa);
        practica.setProfesor(profesor);
        practica.setEmpresa(empresa);
        practica.setJefeDirecto(obtenerJefe(empresa, form.getJefeDirecto(), puedeEditarEmpresa));
        practica.setFechaInicio(form.getFechaInicio());
        practica.setFechaTermino(form.getFechaTermino());
        practica.setDescripcion(form.getDescripcion());
    }

    // La empresa se identifica por su rut, si ya existe se reutiliza y solo un profesor puede actualizar sus datos
    // porque la comparten varias practicas y un estudiante solo puede agregar y leer
    private Empresa obtenerEmpresa(EmpresaForm form, boolean puedeEditar) {
        return empresaRepository.findByRut(form.getRut())
                .map(empresa -> {
                    if (puedeEditar) {
                        mapper.actualizarEmpresa(empresa, form);
                    }
                    return empresa;
                })
                .orElseGet(() -> {
                    Empresa nueva = new Empresa();
                    nueva.setRut(form.getRut());
                    mapper.actualizarEmpresa(nueva, form);
                    return empresaRepository.save(nueva);
                });
    }

    private JefeDirecto obtenerJefe(Empresa empresa, JefeDirectoForm form, boolean puedeEditar) {
        return jefeDirectoRepository.findByEmpresaIdAndEmailIgnoreCase(empresa.getId(), form.getEmail())
                .map(jefe -> {
                    if (puedeEditar) {
                        mapper.actualizarJefe(jefe, form);
                    }
                    return jefe;
                })
                .orElseGet(() -> {
                    JefeDirecto nuevo = new JefeDirecto();
                    nuevo.setEmpresa(empresa);
                    mapper.actualizarJefe(nuevo, form);
                    return jefeDirectoRepository.save(nuevo);
                });
    }

    private Practica buscar(Long id) {
        return practicaRepository.findWithRelacionesById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("la práctica", id));
    }

    private void publicar(Practica practica, AccionAuditoria accion, UsuarioSesion usuario,
                         Map<String, String> antes, Map<String, String> despues) {
        eventos.publishEvent(new PracticaAuditadaEvent(practica.getId(), accion, usuario.getUsername(),
                usuario.getRol().name(), resumen(practica), antes, despues));
    }

    private String resumen(Practica practica) {
        return practica.getEstudiante().getNombreCompleto() + " en " + practica.getEmpresa().getNombre();
    }
}
