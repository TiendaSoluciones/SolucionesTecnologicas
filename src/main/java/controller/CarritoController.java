
package controller;

import domain.Producto;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import service.CarritoService;
import service.ProductoService;

@Controller
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private ProductoService productoService;

    @GetMapping("/carrito/listado")
    public String listar(HttpSession session, Model model) {

        Integer usuarioId = (Integer) session.getAttribute("usuarioId");

        if (usuarioId == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "detalles",
                carritoService.obtenerItems(usuarioId)
        );

        model.addAttribute(
                "total",
                carritoService.calcularTotal(usuarioId)
        );

        model.addAttribute(
                "cantidadProductos",
                carritoService.calcularCantidadProductos(usuarioId)
        );

        return "carrito/listado";
    }

    @PostMapping("/carrito/agregar")
    public String agregar(
            @RequestParam Integer idProducto,
            HttpSession session) {

        Integer usuarioId = (Integer) session.getAttribute("usuarioId");

        if (usuarioId == null) {
            return "redirect:/login";
        }

        Producto producto = productoService.buscarProducto(idProducto);

        if (producto != null && producto.isActivo()
                && producto.getExistencia() > 0) {

            carritoService.agregarProducto(usuarioId, producto);
        }

        return "redirect:/carrito/listado";
    }

    @PostMapping("/carrito/eliminar")
    public String eliminar(
            @RequestParam Integer idProducto,
            HttpSession session) {

        Integer usuarioId = (Integer) session.getAttribute("usuarioId");

        if (usuarioId == null) {
            return "redirect:/login";
        }

        carritoService.eliminarProducto(usuarioId, idProducto);

        return "redirect:/carrito/listado";
    }

    @PostMapping("/carrito/actualizar")
    public String actualizar(
            @RequestParam Integer idProducto,
            @RequestParam int cantidad,
            HttpSession session) {

        Integer usuarioId = (Integer) session.getAttribute("usuarioId");

        if (usuarioId == null) {
            return "redirect:/login";
        }

        carritoService.actualizarCantidad(
                usuarioId,
                idProducto,
                cantidad
        );

        return "redirect:/carrito/listado";
    }
}
