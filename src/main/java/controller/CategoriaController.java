package controller;

import domain.Categoria;
import jakarta.servlet.http.HttpSession;
import service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import service.ProductoService;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private ProductoService productoService;

    private boolean validarAcceso(HttpSession session) {
        String rol = (String) session.getAttribute("usuarioRol");

        return "Administrador".equals(rol)
                || "Moderador".equals(rol);
    }

    @GetMapping("/categoria/listado")
    public String listado(Model model, HttpSession session) {

        String rol = (String) session.getAttribute("usuarioRol");

        if (rol == null || "Cliente".equals(rol)) {
            var categorias = categoriaService.listarCategorias();
            model.addAttribute("categorias", categorias);
            return "categoria/cliente";
        }

        var categorias = categoriaService.listarCategorias();
        model.addAttribute("categorias", categorias);

        if (validarAcceso(session)) {
            return "categoria/listado";
        }

        if ("Cliente".equals(rol)) {
            return "categoria/cliente";
        }

        return "redirect:/producto/listado";
    }

    @GetMapping("/categoria/nuevo")
    public String nuevo(Categoria categoria, HttpSession session) {
        if (!validarAcceso(session)) {
            return "redirect:/producto/listado";
        }
        return "categoria/modifica";
    }

    @PostMapping("/categoria/guardar")
    public String guardar(Categoria categoria, HttpSession session) {
        if (!validarAcceso(session)) {
            return "redirect:/producto/listado";
        }
        categoriaService.guardarCategoria(categoria);
        return "redirect:/categoria/listado";
    }

    @GetMapping("/categoria/modificar/{id}")
    public String modificar(
            @PathVariable Integer id,
            Model model,
            HttpSession session) {

        if (!validarAcceso(session)) {
            return "redirect:/producto/listado";
        }
        Categoria categoria = categoriaService.buscarCategoria(id);
        model.addAttribute("categoria", categoria);
        return "categoria/modifica";
    }

    @GetMapping("/categoria/eliminar/{id}")
    public String eliminar(
            @PathVariable Integer id,
            HttpSession session) {

        if (!validarAcceso(session)) {
            return "redirect:/producto/listado";
        }
        categoriaService.eliminarCategoria(id);
        return "redirect:/categoria/listado";
    }

    /**
     * El catálogo por categoría usa el mismo listado con filtros,
     * dejando la categoría preseleccionada.
     */
    @GetMapping("/categoria/productos/{id}")
    public String productosPorCategoria(
            @PathVariable Integer id,
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false) String estado,
            RedirectAttributes redirectAttributes) {

        if (categoriaService.buscarCategoria(id) == null) {
            return "redirect:/categoria/listado";
        }

        redirectAttributes.addAttribute("categoriaId", id);

        if (busqueda != null && !busqueda.isBlank()) {
            redirectAttributes.addAttribute("busqueda", busqueda);
        }
        if (estado != null && !estado.isBlank()) {
            redirectAttributes.addAttribute("estado", estado);
        }

        return "redirect:/producto/listado";
    }
}
