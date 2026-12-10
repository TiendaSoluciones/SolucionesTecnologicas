package controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.beans.factory.annotation.Autowired;
import service.CategoriaService;

@Controller
public class HomeController {

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping("/")
    public String inicio(org.springframework.ui.Model model) {

        var categorias = categoriaService.listarCategorias();

        model.addAttribute("categorias", categorias);

        return "index";
    }
}
