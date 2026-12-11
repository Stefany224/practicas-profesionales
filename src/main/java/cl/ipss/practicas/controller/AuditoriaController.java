package cl.ipss.practicas.controller;

import cl.ipss.practicas.dto.RegistroAuditoriaResponse;
import cl.ipss.practicas.service.AuditoriaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.function.Supplier;

@Controller
@RequestMapping("/auditoria")
public class AuditoriaController {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaController.class);

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public String recientes(Model model) {
        return mostrar(model, null, auditoriaService::recientes);
    }

    @GetMapping("/practicas/{id}")
    public String historial(@PathVariable("id") Long id, Model model) {
        return mostrar(model, id, () -> auditoriaService.historialDe(id));
    }

    private String mostrar(Model model, Long practicaId, Supplier<List<RegistroAuditoriaResponse>> consulta) {
        List<RegistroAuditoriaResponse> registros = List.of();
        try {
            registros = consulta.get();
        } catch (DataAccessException ex) {
            log.error("No se pudo leer el historial desde MongoDB", ex);
            model.addAttribute("error", "No se pudo conectar con el historial en MongoDB, inténtalo en unos minutos.");
        }
        model.addAttribute("registros", registros);
        model.addAttribute("practicaId", practicaId);
        return "auditoria/historial";
    }
}
