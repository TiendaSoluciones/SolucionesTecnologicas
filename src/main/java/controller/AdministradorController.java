package controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import service.UsuarioService;

@Controller
public class AdministradorController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/administrador/inicio")
    public String inicio(HttpSession session, Model model) {

        String rol = (String) session.getAttribute("usuarioRol");

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/usuario/login";
        }

        if (!"Administrador".equals(rol)) {
            return "redirect:/";
        }

        model.addAttribute(
                "totalUsuarios",
                usuarioService.listarUsuarios().size()
        );

        model.addAttribute(
                "totalClientes",
                usuarioService.contarClientes()
        );

        model.addAttribute(
                "totalModeradores",
                usuarioService.contarModeradores()
        );

        return "administrador/inicio";
    }
}
