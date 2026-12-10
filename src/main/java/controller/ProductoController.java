package controller;

import domain.Producto;
import service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import service.CategoriaService;
import jakarta.servlet.http.HttpSession;

@Controller
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaService categoriaService;

    private String validarAcceso(HttpSession session) {

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/usuario/login";
        }

        String rol = (String) session.getAttribute("usuarioRol");

        if ("Moderador".equals(rol) || "Administrador".equals(rol)) {
            return null;
        }

        return "redirect:/";
    }

    @GetMapping("/producto/listado")
    public String listado(
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false, defaultValue = "todos") String estado,
            Model model,
            HttpSession session) {

        String rol = (String) session.getAttribute("usuarioRol");

        boolean administrador
                = "Administrador".equals(rol) || "Moderador".equals(rol);

        java.util.List<Producto> productos;

        if (administrador) {

            if (busqueda == null || busqueda.isBlank()) {

                switch (estado) {
                    case "activos":
                        productos = productoService.listarProductosActivos();
                        break;

                    case "inactivos":
                        productos = productoService.listarProductosInactivos();
                        break;

                    default:
                        estado = "todos";
                        productos = productoService.listarProductos();
                        break;
                }

            } else {

                switch (estado) {
                    case "activos":
                        productos = productoService.buscarActivosPorNombre(busqueda);
                        break;

                    case "inactivos":
                        productos = productoService.buscarInactivosPorNombre(busqueda);
                        break;

                    default:
                        estado = "todos";
                        productos = productoService.buscarPorNombre(busqueda);
                        break;
                }
            }

        } else {

            estado = "activos";

            productos = (busqueda == null || busqueda.isBlank())
                    ? productoService.listarProductosActivos()
                    : productoService.buscarActivosPorNombre(busqueda);

        }

        model.addAttribute("productos", productos);
        model.addAttribute("busqueda", busqueda);
        model.addAttribute("estado", estado);
        model.addAttribute("esAdministrador", administrador);

        return "producto/listado";
    }

    @GetMapping("/producto/detalle/{id}")
    public String detalle(
            @PathVariable Integer id,
            Model model,
            HttpSession session) {

        Producto producto = productoService.buscarProducto(id);

        if (producto == null) {
            return "redirect:/producto/listado";
        }

        String rol = (String) session.getAttribute("usuarioRol");
        boolean administrador
                = "Administrador".equals(rol) || "Moderador".equals(rol);

        if (!producto.isActivo() && !administrador) {
            return "redirect:/producto/listado";
        }

        model.addAttribute("producto", producto);

        return "producto/detalle";
    }

    @GetMapping("/producto/nuevo")
    public String nuevo(
            Producto producto,
            @RequestParam(required = false) Integer categoriaId,
            Model model,
            HttpSession session) {

        String acceso = validarAcceso(session);

        if (acceso != null) {
            return acceso;
        }

        model.addAttribute("categorias", categoriaService.listarCategorias());
        model.addAttribute("categoriaId", categoriaId);

        return "producto/modifica";
    }

    @PostMapping("/producto/guardar")
    public String guardar(
            Producto producto,
            @RequestParam(required = false) Integer categoriaId,
            HttpSession session) {

        String acceso = validarAcceso(session);

        if (acceso != null) {
            return acceso;
        }

        productoService.guardarProducto(producto);

        if (categoriaId != null) {
            return "redirect:/categoria/productos/" + categoriaId;
        }

        return "redirect:/producto/listado";
    }

    @GetMapping("/producto/modificar/{id}")
    public String modificar(
            @PathVariable Integer id,
            @RequestParam(required = false) Integer categoriaId,
            Model model,
            HttpSession session) {

        String acceso = validarAcceso(session);

        if (acceso != null) {
            return acceso;
        }

        Producto producto = productoService.buscarProducto(id);

        if (producto == null) {
            return "redirect:/producto/listado";
        }

        model.addAttribute("producto", producto);
        model.addAttribute("categorias", categoriaService.listarCategorias());
        model.addAttribute("categoriaId", categoriaId);

        return "producto/modifica";
    }

    @GetMapping("/producto/eliminar/{id}")
    public String eliminar(
            @PathVariable Integer id,
            @RequestParam(required = false) Integer categoriaId,
            HttpSession session) {

        String acceso = validarAcceso(session);

        if (acceso != null) {
            return acceso;
        }

        productoService.eliminarProducto(id);

        if (categoriaId != null) {
            return "redirect:/categoria/productos/" + categoriaId;
        }

        return "redirect:/producto/listado";
    }
}
