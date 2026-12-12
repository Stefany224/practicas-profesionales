package cl.ipss.practicas.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class InicioController {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/practicas";
    }

    @GetMapping("/login")
    public String login(Authentication auth, @RequestParam(required = false) String expirada) {
        if (auth == null || !auth.isAuthenticated()) {
            return "login";
        }
        return expirada != null ? "redirect:/practicas?expirada" : "redirect:/practicas";
    }

    // Spring Security reenvia aqui con el metodo original, por eso acepta GET y POST
    @RequestMapping("/error/403")
    public String accesoDenegado(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("titulo", "No tienes permiso");
        model.addAttribute("mensaje", "Tu perfil no permite entrar a esta página");
        return "error";
    }
}
