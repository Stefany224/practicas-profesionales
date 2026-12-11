package cl.ipss.practicas.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/practicas";
    }

    @GetMapping("/login")
    public String login(Authentication auth) {
        return auth != null && auth.isAuthenticated() ? "redirect:/practicas" : "login";
    }

    @GetMapping("/error/403")
    public String accesoDenegado(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("titulo", "No tienes permiso");
        model.addAttribute("mensaje", "Tu perfil no permite entrar a esta página");
        return "error";
    }
}
