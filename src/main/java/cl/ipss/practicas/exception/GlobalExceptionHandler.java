package cl.ipss.practicas.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrado(RecursoNoEncontradoException ex, Model model) {
        log.debug("Respuesta 404, {}", ex.getMessage());
        return error(model, 404, "No encontramos lo que buscas", ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accesoDenegado(AccessDeniedException ex, Model model) {
        log.warn("Acceso denegado, {}", ex.getMessage());
        return error(model, 403, "No tienes permiso", "Tu perfil no permite realizar esta acción");
    }

    @ExceptionHandler(ReglaNegocioException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String reglaNegocio(ReglaNegocioException ex, Model model) {
        log.debug("Respuesta 409, {}", ex.getMessage());
        return error(model, 409, "No se pudo completar la operación", ex.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String rutaInexistente(NoResourceFoundException ex, Model model) {
        return error(model, 404, "Página no encontrada", "La dirección que ingresaste no existe");
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String solicitudInvalida(Exception ex, Model model) {
        log.warn("Solicitud mal formada, {}", ex.getMessage());
        return error(model, 400, "Solicitud inválida", "Los datos de la dirección no son válidos");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String inesperado(Exception ex, Model model) {
        log.error("Error inesperado al procesar la solicitud", ex);
        return error(model, 500, "Algo salió mal", "Ocurrió un error inesperado, inténtalo nuevamente");
    }

    private String error(Model model, int status, String titulo, String mensaje) {
        model.addAttribute("status", status);
        model.addAttribute("titulo", titulo);
        model.addAttribute("mensaje", mensaje);
        return "error";
    }
}
