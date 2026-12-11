package cl.ipss.practicas.service;

import cl.ipss.practicas.audit.PracticaAuditadaEvent;
import cl.ipss.practicas.dto.PracticaForm;
import cl.ipss.practicas.entity.Empresa;
import cl.ipss.practicas.entity.Estudiante;
import cl.ipss.practicas.entity.JefeDirecto;
import cl.ipss.practicas.entity.Practica;
import cl.ipss.practicas.entity.Profesor;
import cl.ipss.practicas.enums.AccionAuditoria;
import cl.ipss.practicas.enums.Carrera;
import cl.ipss.practicas.exception.DatoInvalidoException;
import cl.ipss.practicas.exception.PracticaModificadaException;
import cl.ipss.practicas.mapper.PracticaMapper;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.EstudianteRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import cl.ipss.practicas.repository.PracticaRepository;
import cl.ipss.practicas.repository.ProfesorRepository;
import cl.ipss.practicas.security.UsuarioSesion;
import cl.ipss.practicas.service.impl.PracticaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PracticaServiceImplTest {

    @Mock private PracticaRepository practicaRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @Mock private ProfesorRepository profesorRepository;
    @Mock private EmpresaRepository empresaRepository;
    @Mock private JefeDirectoRepository jefeDirectoRepository;
    @Mock private ApplicationEventPublisher eventos;

    private PracticaServiceImpl service;
    private Estudiante valentina;
    private Estudiante matias;
    private Profesor carolina;
    private Empresa empresa;
    private JefeDirecto jefe;

    @BeforeEach
    void preparar() {
        Clock reloj = Clock.fixed(LocalDate.of(2026, 12, 1).atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        service = new PracticaServiceImpl(practicaRepository, estudianteRepository, profesorRepository,
                empresaRepository, jefeDirectoRepository, new PracticaMapper(reloj), eventos);
        valentina = estudiante(3L, "Valentina", "Rojas");
        matias = estudiante(4L, "Matías", "González");
        carolina = new Profesor();
        carolina.setId(1L);
        carolina.setNombres("Carolina");
        carolina.setApellidos("Muñoz");
        carolina.setEmail("carolina.munoz@colegio.cl");
        carolina.setDepartamento(Carrera.PROGRAMACION);
        empresa = new Empresa();
        empresa.setId(10L);
        empresa.setRut("76123456-0");
        empresa.setNombre("Soluciones Digitales SpA");
        jefe = new JefeDirecto();
        jefe.setId(20L);
        jefe.setEmpresa(empresa);
        jefe.setNombre("Andrés Salinas");
        jefe.setEmail("asalinas@solucionesdigitales.cl");
    }

    @Test
    void estudianteCreaPracticaSiempreASuNombreAunqueMandeOtroId() {
        PracticaForm form = formulario();
        form.setEstudianteId(matias.getId());
        prepararGuardado();

        service.crear(form, sesion(valentina));

        ArgumentCaptor<Practica> guardada = ArgumentCaptor.forClass(Practica.class);
        verify(practicaRepository).save(guardada.capture());
        assertThat(guardada.getValue().getEstudiante()).isSameAs(valentina);
    }

    @Test
    void crearPublicaEventoDeAuditoria() {
        prepararGuardado();

        service.crear(formulario(), sesion(valentina));

        ArgumentCaptor<PracticaAuditadaEvent> evento = ArgumentCaptor.forClass(PracticaAuditadaEvent.class);
        verify(eventos).publishEvent(evento.capture());
        assertThat(evento.getValue().accion()).isEqualTo(AccionAuditoria.CREAR);
        assertThat(evento.getValue().usuario()).isEqualTo(valentina.getEmail());
        assertThat(evento.getValue().despues()).containsEntry("empresa", "Soluciones Digitales SpA");
    }

    @Test
    void estudianteReutilizaEmpresaExistenteSinCambiarSusDatos() {
        PracticaForm form = formulario();
        form.getEmpresa().setNombre("Nombre Cambiado SpA");
        prepararGuardado();

        service.crear(form, sesion(valentina));

        assertThat(empresa.getNombre()).isEqualTo("Soluciones Digitales SpA");
        verify(empresaRepository, never()).save(any());
    }

    @Test
    void profesorQueRegistraActualizaLosDatosDeLaEmpresa() {
        PracticaForm form = formulario();
        form.setEstudianteId(valentina.getId());
        form.getEmpresa().setNombre("Soluciones Digitales Chile SpA");
        prepararGuardado();

        service.crear(form, sesion(carolina));

        assertThat(empresa.getNombre()).isEqualTo("Soluciones Digitales Chile SpA");
    }

    @Test
    void profesorSupervisorDebeSerDeLaCarreraDelEstudiante() {
        matias.setCarrera(Carrera.ADMINISTRACION);
        when(estudianteRepository.findById(matias.getId())).thenReturn(Optional.of(matias));
        when(profesorRepository.findById(carolina.getId())).thenReturn(Optional.of(carolina));
        PracticaForm form = formulario();
        form.setEstudianteId(matias.getId());

        assertThatThrownBy(() -> service.crear(form, sesion(carolina)))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessageContaining("Administración")
                .extracting("campo").isEqualTo("profesorId");
        verify(practicaRepository, never()).save(any());
    }

    @Test
    void profesorDebeElegirElEstudiante() {
        PracticaForm form = formulario();
        form.setEstudianteId(null);

        assertThatThrownBy(() -> service.crear(form, sesion(carolina)))
                .isInstanceOf(DatoInvalidoException.class)
                .extracting("campo").isEqualTo("estudianteId");
    }

    @Test
    void estudianteNoPuedeVerLaPracticaDeOtro() {
        when(practicaRepository.findWithRelacionesById(5L)).thenReturn(Optional.of(practicaDe(matias)));

        assertThatThrownBy(() -> service.obtener(5L, sesion(valentina))).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void estudiantePuedeVerSuPropiaPractica() {
        when(practicaRepository.findWithRelacionesById(5L)).thenReturn(Optional.of(practicaDe(valentina)));

        assertThat(service.obtener(5L, sesion(valentina)).estudianteNombre()).isEqualTo("Valentina Rojas");
    }

    @Test
    void actualizarConVersionAntiguaNoPisaElCambioDeOtro() {
        Practica practica = practicaDe(valentina);
        practica.setVersion(3L);
        when(practicaRepository.findWithRelacionesById(5L)).thenReturn(Optional.of(practica));
        PracticaForm form = formulario();
        form.setVersion(2L);

        assertThatThrownBy(() -> service.actualizar(5L, form, sesion(carolina)))
                .isInstanceOf(PracticaModificadaException.class);
        verify(practicaRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizarRegistraQueCampoCambio() {
        Practica practica = practicaDe(valentina);
        practica.setVersion(1L);
        when(practicaRepository.findWithRelacionesById(5L)).thenReturn(Optional.of(practica));
        prepararReferencias();
        PracticaForm form = formulario();
        form.setEstudianteId(valentina.getId());
        form.setVersion(1L);
        form.setDescripcion("Desarrollo de reportes y mantención de la base de datos de clientes.");

        service.actualizar(5L, form, sesion(carolina));

        ArgumentCaptor<PracticaAuditadaEvent> evento = ArgumentCaptor.forClass(PracticaAuditadaEvent.class);
        verify(eventos).publishEvent(evento.capture());
        assertThat(evento.getValue().accion()).isEqualTo(AccionAuditoria.ACTUALIZAR);
        assertThat(evento.getValue().antes().get("descripcion")).isNotEqualTo(evento.getValue().despues().get("descripcion"));
    }

    @Test
    void actualizarNoCambiaElEstudianteDeLaPractica() {
        Practica practica = practicaDe(valentina);
        practica.setVersion(1L);
        when(practicaRepository.findWithRelacionesById(5L)).thenReturn(Optional.of(practica));
        prepararReferencias();
        PracticaForm form = formulario();
        form.setEstudianteId(matias.getId());
        form.setVersion(1L);

        service.actualizar(5L, form, sesion(carolina));

        assertThat(practica.getEstudiante()).isSameAs(valentina);
    }

    @Test
    void actualizarSinCambiosNoRegistraHistorial() {
        Practica practica = practicaDe(valentina);
        practica.setVersion(1L);
        when(practicaRepository.findWithRelacionesById(5L)).thenReturn(Optional.of(practica));
        prepararReferencias();
        PracticaForm form = new PracticaMapper(Clock.systemDefaultZone()).aFormulario(practica);

        assertThat(service.actualizar(5L, form, sesion(carolina))).isFalse();
        verify(eventos, never()).publishEvent(any());
    }

    @Test
    void eliminarGuardaLaUltimaFotoEnElHistorial() {
        when(practicaRepository.findWithRelacionesById(5L)).thenReturn(Optional.of(practicaDe(valentina)));

        service.eliminar(5L, sesion(carolina));

        verify(practicaRepository).delete(any(Practica.class));
        ArgumentCaptor<PracticaAuditadaEvent> evento = ArgumentCaptor.forClass(PracticaAuditadaEvent.class);
        verify(eventos).publishEvent(evento.capture());
        assertThat(evento.getValue().accion()).isEqualTo(AccionAuditoria.ELIMINAR);
        assertThat(evento.getValue().antes()).containsEntry("estudiante", "Valentina Rojas");
        assertThat(evento.getValue().despues()).isEmpty();
    }

    private void prepararReferencias() {
        lenient().when(estudianteRepository.findById(anyLong())).thenAnswer(i ->
                Optional.of(i.getArgument(0).equals(matias.getId()) ? matias : valentina));
        when(profesorRepository.findById(carolina.getId())).thenReturn(Optional.of(carolina));
        when(empresaRepository.findByRut(empresa.getRut())).thenReturn(Optional.of(empresa));
        when(jefeDirectoRepository.findByEmpresaIdAndEmailIgnoreCase(anyLong(), anyString())).thenReturn(Optional.of(jefe));
    }

    private void prepararGuardado() {
        prepararReferencias();
        when(practicaRepository.save(any(Practica.class))).thenAnswer(i -> {
            Practica p = i.getArgument(0);
            p.setId(5L);
            return p;
        });
    }

    private PracticaForm formulario() {
        PracticaForm form = new PracticaForm();
        form.setProfesorId(carolina.getId());
        form.setFechaInicio(LocalDate.of(2026, 12, 14));
        form.setFechaTermino(LocalDate.of(2027, 3, 12));
        form.setDescripcion("Apoyo en el desarrollo de una aplicación web interna.");
        form.getEmpresa().setRut("76123456-0");
        form.getEmpresa().setNombre("Soluciones Digitales SpA");
        form.getJefeDirecto().setEmail("asalinas@solucionesdigitales.cl");
        form.getJefeDirecto().setNombre("Andrés Salinas");
        return form;
    }

    private Practica practicaDe(Estudiante estudiante) {
        Practica p = new Practica();
        p.setId(5L);
        p.setEstudiante(estudiante);
        p.setEmpresa(empresa);
        p.setJefeDirecto(jefe);
        p.setProfesor(carolina);
        p.setFechaInicio(LocalDate.of(2026, 11, 2));
        p.setFechaTermino(LocalDate.of(2027, 1, 29));
        p.setDescripcion("Apoyo en el desarrollo de una aplicación web interna.");
        return p;
    }

    private static Estudiante estudiante(Long id, String nombres, String apellidos) {
        Estudiante e = new Estudiante();
        e.setId(id);
        e.setNombres(nombres);
        e.setApellidos(apellidos);
        e.setEmail(nombres.toLowerCase() + "@alumnos.cl");
        e.setCarrera(Carrera.PROGRAMACION);
        return e;
    }

    private static UsuarioSesion sesion(cl.ipss.practicas.entity.Usuario usuario) {
        return new UsuarioSesion(usuario);
    }
}
