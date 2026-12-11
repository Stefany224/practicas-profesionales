package cl.ipss.practicas.service;

import cl.ipss.practicas.dto.OpcionUsuario;
import cl.ipss.practicas.enums.Carrera;
import cl.ipss.practicas.dto.PracticaForm;
import cl.ipss.practicas.dto.PracticaResponse;
import cl.ipss.practicas.security.UsuarioSesion;

import java.util.List;

public interface PracticaService {

    List<PracticaResponse> listar(UsuarioSesion usuario, String texto, boolean soloMias);

    PracticaResponse obtener(Long id, UsuarioSesion usuario);

    PracticaForm formularioEdicion(Long id);

    Long crear(PracticaForm form, UsuarioSesion usuario);

    boolean actualizar(Long id, PracticaForm form, UsuarioSesion usuario);

    void eliminar(Long id, UsuarioSesion usuario);

    List<OpcionUsuario> estudiantes();

    List<OpcionUsuario> profesores(Carrera area);

    Carrera carreraDe(Long estudianteId);
}
