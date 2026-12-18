package controller;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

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
    private MessageSource messageSource;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private ProductoService productoService;

    private boolean validarAcceso(HttpSession session) {
        String rol = (String) session.getAttribute("usuarioRol");

        return "Administrador".equals(rol);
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

    @GetMapping("/administrador/categorias")
    public String administrarCategorias(
            Model model,
            HttpSession session) {

        if (!validarAcceso(session)) {
            return "redirect:/producto/listado";
        }

        var categorias = categoriaService.listarCategorias();

        model.addAttribute("categorias", categorias);
        model.addAttribute("totalCategorias", categorias.size());

        return "administrador/categorias/listado";
    }

    @GetMapping("/categoria/nuevo")
    public String nuevo(
            Categoria categoria,
            @RequestParam(required = false, defaultValue = "false") boolean desdeAdmin,
            Model model,
            HttpSession session) {

        if (!validarAcceso(session)) {
            return "redirect:/producto/listado";
        }

        model.addAttribute("desdeAdmin", desdeAdmin);

        return "categoria/modifica";
    }

    @PostMapping("/categoria/guardar")
    public String guardar(
            Categoria categoria,
            @RequestParam(required = false, defaultValue = "false") boolean desdeAdmin,
            HttpSession session) {

        if (!validarAcceso(session)) {
            return "redirect:/producto/listado";
        }

        categoriaService.guardarCategoria(categoria);

        if (desdeAdmin) {
            return "redirect:/administrador/categorias";
        }

        return "redirect:/categoria/listado";
    }

    @GetMapping("/categoria/modificar/{id}")
    public String modificar(
            @PathVariable Integer id,
            @RequestParam(required = false, defaultValue = "false") boolean desdeAdmin,
            Model model,
            HttpSession session) {

        if (!validarAcceso(session)) {
            return "redirect:/producto/listado";
        }

        Categoria categoria = categoriaService.buscarCategoria(id);

        if (categoria == null) {
            return desdeAdmin
                    ? "redirect:/administrador/categorias"
                    : "redirect:/categoria/listado";
        }

        model.addAttribute("categoria", categoria);
        model.addAttribute("desdeAdmin", desdeAdmin);

        return "categoria/modifica";
    }

    @PostMapping("/categoria/eliminar/{id}")
    public String eliminar(
            @PathVariable Integer id,
            @RequestParam(required = false, defaultValue = "false") boolean desdeAdmin,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!validarAcceso(session)) {
            return "redirect:/producto/listado";
        }

        Categoria categoria = categoriaService.buscarCategoria(id);

        if (categoria == null) {

            redirectAttributes.addFlashAttribute(
                    "errorCategoria",
                    mensaje("categoria.error.no.existe"));

        } else if (productoService.tieneProductosEnCategoria(id)) {

            redirectAttributes.addFlashAttribute(
                    "errorCategoria",
                    mensaje("categoria.error.tiene.productos"));

        } else {

            categoriaService.eliminarCategoria(id);

            redirectAttributes.addFlashAttribute(
                    "mensajeCategoria",
                    mensaje("categoria.exito.eliminada"));
        }

        if (desdeAdmin) {
            return "redirect:/administrador/categorias";
        }

        return "redirect:/categoria/listado";
    }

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

    private String mensaje(String clave) {
        return messageSource.getMessage(clave, null, LocaleContextHolder.getLocale());
    }
}
