package cl.ipss.practicas.controller;

import cl.ipss.practicas.dto.PracticaForm;
import cl.ipss.practicas.dto.PracticaResponse;
import cl.ipss.practicas.enums.Carrera;
import cl.ipss.practicas.exception.DatoInvalidoException;
import cl.ipss.practicas.exception.PracticaModificadaException;
import cl.ipss.practicas.security.UsuarioSesion;
import cl.ipss.practicas.service.PracticaService;
import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/practicas")
public class PracticaController {

    private static final String VISTA_FORMULARIO = "practicas/formulario";

    private final PracticaService practicaService;

    public PracticaController(PracticaService practicaService) {
        this.practicaService = practicaService;
    }

    @InitBinder
    public void recortarTextos(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping
    public String listar(@RequestParam(name = "texto", required = false) String texto,
                         @RequestParam(name = "soloMias", defaultValue = "false") boolean soloMias,
                         @AuthenticationPrincipal UsuarioSesion usuario, Model model) {
        model.addAttribute("practicas", practicaService.listar(usuario, texto, soloMias));
        model.addAttribute("texto", texto);
        model.addAttribute("soloMias", soloMias);
        return "practicas/lista";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable("id") Long id, @AuthenticationPrincipal UsuarioSesion usuario, Model model) {
        model.addAttribute("practica", practicaService.obtener(id, usuario));
        return "practicas/detalle";
    }

    @GetMapping("/nueva")
    public String nueva(@AuthenticationPrincipal UsuarioSesion usuario, Model model) {
        return mostrarFormulario(model, new PracticaForm(), null, usuario);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("practica") PracticaForm form, BindingResult resultado,
                        @AuthenticationPrincipal UsuarioSesion usuario, Model model, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return mostrarFormulario(model, form, null, usuario);
        }
        try {
            Long id = practicaService.crear(form, usuario);
            redirect.addFlashAttribute("exito", "Práctica registrada correctamente.");
            return "redirect:/practicas/" + id;
        } catch (DatoInvalidoException ex) {
            resultado.rejectValue(ex.getCampo(), "invalido", ex.getMessage());
            return mostrarFormulario(model, form, null, usuario);
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, @AuthenticationPrincipal UsuarioSesion usuario, Model model) {
        return mostrarFormulario(model, practicaService.formularioEdicion(id), id, usuario);
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable("id") Long id, @Valid @ModelAttribute("practica") PracticaForm form,
                             BindingResult resultado, @AuthenticationPrincipal UsuarioSesion usuario,
                             Model model, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return mostrarFormulario(model, form, id, usuario);
        }
        try {
            boolean huboCambios = practicaService.actualizar(id, form, usuario);
            redirect.addFlashAttribute("exito", huboCambios ? "Cambios guardados correctamente." : "No se modificó ningún dato.");
            return "redirect:/practicas/" + id;
        } catch (DatoInvalidoException ex) {
            resultado.rejectValue(ex.getCampo(), "invalido", ex.getMessage());
            return mostrarFormulario(model, form, id, usuario);
        } catch (PracticaModificadaException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/practicas/" + id;
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable("id") Long id, @AuthenticationPrincipal UsuarioSesion usuario,
                           RedirectAttributes redirect) {
        practicaService.eliminar(id, usuario);
        redirect.addFlashAttribute("exito", "Práctica eliminada. Su último estado quedó guardado en el historial.");
        return "redirect:/practicas";
    }

    private String mostrarFormulario(Model model, PracticaForm form, Long id, UsuarioSesion usuario) {
        model.addAttribute("practica", form);
        model.addAttribute("practicaId", id);
        model.addAttribute("editando", id != null);
        Carrera area = null;
        if (id != null) {
            PracticaResponse actual = practicaService.obtener(id, usuario);
            model.addAttribute("actual", actual);
            area = practicaService.carreraDe(actual.estudianteId());
        } else if (usuario.esProfesor()) {
            model.addAttribute("estudiantes", practicaService.estudiantes());
        } else {
            area = practicaService.carreraDe(usuario.getId());
        }
        model.addAttribute("profesores", practicaService.profesores(area));
        return VISTA_FORMULARIO;
    }
}
