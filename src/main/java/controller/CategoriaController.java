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

    @GetMapping("/categoria/productos/{id}")
    public String productosPorCategoria(
            @PathVariable Integer id,
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false, defaultValue = "todos") String estado,
            Model model,
            HttpSession session) {

        Categoria categoria = categoriaService.buscarCategoria(id);

        if (categoria == null) {
            return "redirect:/categoria/listado";
        }

        String rol = (String) session.getAttribute("usuarioRol");

        boolean administrador
                = "Administrador".equals(rol) || "Moderador".equals(rol);

        java.util.List<domain.Producto> productos;

        if (administrador) {

            if (busqueda == null || busqueda.isBlank()) {

                switch (estado) {
                    case "activos":
                        productos = productoService.listarActivosPorCategoria(id);
                        break;

                    case "inactivos":
                        productos = productoService.listarInactivosPorCategoria(id);
                        break;

                    default:
                        estado = "todos";
                        productos = productoService.listarProductosPorCategoria(id);
                        break;
                }

            } else {

                switch (estado) {
                    case "activos":
                        productos = productoService.buscarActivosPorNombreYCategoria(id, busqueda);
                        break;

                    case "inactivos":
                        productos = productoService.buscarInactivosPorNombreYCategoria(id, busqueda);
                        break;

                    default:
                        estado = "todos";
                        productos = productoService.buscarPorNombreYCategoria(id, busqueda);
                        break;
                }
            }

        } else {

            estado = "activos";

            productos = (busqueda == null || busqueda.isBlank())
                    ? productoService.listarActivosPorCategoria(id)
                    : productoService.buscarActivosPorNombreYCategoria(id, busqueda);
        }

        model.addAttribute("productos", productos);
        model.addAttribute("categoriaSeleccionada", categoria);
        model.addAttribute("busqueda", busqueda);
        model.addAttribute("estado", estado);
        model.addAttribute("esAdministrador", administrador);

        return "producto/listado";
    }
}
