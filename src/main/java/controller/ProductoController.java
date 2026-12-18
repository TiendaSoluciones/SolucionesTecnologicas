package controller;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import domain.Categoria;
import domain.Producto;
import java.util.List;
import service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import service.CategoriaService;
import jakarta.servlet.http.HttpSession;

@Controller
public class ProductoController {

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaService categoriaService;

    private String validarAcceso(HttpSession session) {

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/usuario/login";
        }

        String rol = (String) session.getAttribute("usuarioRol");

        if ("Administrador".equals(rol)) {
            return null;
        }

        return "redirect:/";
    }

    @GetMapping("/producto/listado")
    public String listado(
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false, defaultValue = "todos") String estado,
            @RequestParam(required = false) Integer categoriaId,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(required = false, defaultValue = "todos") String disponibilidad,
            @RequestParam(required = false, defaultValue = "recientes") String orden,
            Model model,
            HttpSession session) {

        String rol = (String) session.getAttribute("usuarioRol");

        if ("Técnico".equals(rol)) {
            return "redirect:/";
        }

        boolean administrador = "Administrador".equals(rol);

        // Los clientes solo pueden ver productos activos
        if (!administrador) {
            estado = "activos";
        } else if (!"activos".equals(estado) && !"inactivos".equals(estado)) {
            estado = "todos";
        }

        if (!"disponibles".equals(disponibilidad) && !"agotados".equals(disponibilidad)) {
            disponibilidad = "todos";
        }

        // Valores negativos no tienen sentido; si vienen invertidos se intercambian
        if (precioMin != null && precioMin.compareTo(BigDecimal.ZERO) < 0) {
            precioMin = null;
        }

        if (precioMax != null && precioMax.compareTo(BigDecimal.ZERO) < 0) {
            precioMax = null;
        }

        if (precioMin != null && precioMax != null
                && precioMin.compareTo(precioMax) > 0) {

            BigDecimal temp = precioMin;
            precioMin = precioMax;
            precioMax = temp;
        }

        Categoria categoriaSeleccionada = null;
        if (categoriaId != null) {
            categoriaSeleccionada = categoriaService.buscarCategoria(categoriaId);
            if (categoriaSeleccionada == null) {
                categoriaId = null;
            }
        }

        List<Producto> productos = productoService.filtrarProductos(
                busqueda, estado, categoriaId, precioMin, precioMax, disponibilidad, orden);

        boolean filtrosActivos = (busqueda != null && !busqueda.isBlank())
                || categoriaId != null
                || precioMin != null
                || precioMax != null
                || !"todos".equals(disponibilidad)
                || (administrador && !"todos".equals(estado))
                || !"recientes".equals(orden);

        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categoriaService.listarCategorias());
        model.addAttribute("categoriaSeleccionada", categoriaSeleccionada);
        model.addAttribute("categoriaId", categoriaId);
        model.addAttribute("busqueda", busqueda);
        model.addAttribute("estado", estado);
        model.addAttribute("precioMin", precioMin);
        model.addAttribute("precioMax", precioMax);
        model.addAttribute("disponibilidad", disponibilidad);
        model.addAttribute("orden", orden);
        model.addAttribute("filtrosActivos", filtrosActivos);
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

        if ("Técnico".equals(rol)) {
            return "redirect:/";
        }

        boolean administrador = "Administrador".equals(rol);

        if (!producto.isActivo() && !administrador) {
            return "redirect:/producto/listado";
        }

        model.addAttribute("producto", producto);

        return "producto/detalle";
    }

    @GetMapping("/administrador/productos")
    public String administrarProductos(
            Model model,
            HttpSession session) {

        String acceso = validarAcceso(session);

        if (acceso != null) {
            return acceso;
        }

        List<Producto> productos = productoService.listarProductos();

        model.addAttribute("productos", productos);
        model.addAttribute("totalProductos", productos.size());

        model.addAttribute(
                "productosActivos",
                productos.stream().filter(Producto::isActivo).count()
        );

        model.addAttribute(
                "productosInactivos",
                productos.stream().filter(p -> !p.isActivo()).count()
        );

        return "administrador/productos/listado";
    }

    @GetMapping("/producto/nuevo")
    public String nuevo(
            @RequestParam(required = false) Boolean desdeAdmin,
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
        model.addAttribute("desdeAdmin", Boolean.TRUE.equals(desdeAdmin));

        return "producto/modifica";
    }

    @PostMapping("/producto/guardar")
    public String guardar(
            @RequestParam(required = false) Boolean desdeAdmin,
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

        if (Boolean.TRUE.equals(desdeAdmin)) {
            return "redirect:/administrador/productos";
        }

        return "redirect:/producto/listado";
    }

    @GetMapping("/producto/modificar/{id}")
    public String modificar(
            @RequestParam(required = false) Boolean desdeAdmin,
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
        model.addAttribute("desdeAdmin", Boolean.TRUE.equals(desdeAdmin));

        return "producto/modifica";
    }

    @PostMapping("/producto/eliminar/{id}")
    public String eliminar(
            @PathVariable Integer id,
            @RequestParam(required = false) Integer categoriaId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String acceso = validarAcceso(session);

        if (acceso != null) {
            return acceso;
        }

        Producto producto = productoService.buscarProducto(id);

        if (producto == null) {
            redirectAttributes.addFlashAttribute(
                    "errorProducto", mensaje("producto.error.no.existe"));
        } else if (productoService.tienePedidos(id)) {
            redirectAttributes.addFlashAttribute(
                    "errorProducto",
                    mensaje("producto.error.en.pedidos"));
        } else {
            productoService.eliminarProducto(id);

            redirectAttributes.addFlashAttribute(
                    "mensajeProducto", mensaje("producto.exito.eliminado"));
        }

        if (categoriaId != null) {
            return "redirect:/categoria/productos/" + categoriaId;
        }

        return "redirect:/producto/listado";
    }

    private String mensaje(String clave) {
        return messageSource.getMessage(clave, null, LocaleContextHolder.getLocale());
    }
}
