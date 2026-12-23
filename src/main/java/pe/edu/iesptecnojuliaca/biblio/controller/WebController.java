package pe.edu.iesptecnojuliaca.biblio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import pe.edu.iesptecnojuliaca.biblio.service.MotoService;

@Controller
public class WebController {

    private final MotoService motoService;

    public WebController(MotoService motoService) {
        this.motoService = motoService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("paginaActiva", "inicio");
        return "index";
    }

    @GetMapping("/moto/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("moto", motoService.obtener(id));
        model.addAttribute("paginaActiva", "inicio");
        return "detalle";
    }

    @GetMapping("/cotizar")
    public String cotizar(Model model) {
        model.addAttribute("paginaActiva", "cotizar");
        return "cotizar";
    }

    @GetMapping("/contacto")
    public String contacto(Model model) {
        model.addAttribute("paginaActiva", "contacto");
        return "contacto";
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        model.addAttribute("paginaActiva", "admin");
        return "admin";
    }
}
