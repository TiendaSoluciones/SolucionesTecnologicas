package controller;

import domain.Pedido;
import domain.DetallePedido;
import domain.Usuario;
import service.PedidoService;
import service.DetallePedidoService;
import service.UsuarioService;
import service.CarritoService;
import service.ItemCarrito;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.springframework.mail.MailException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import domain.Producto;
import service.ProductoService;
import service.CorreoService;

@Controller
public class PedidoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private DetallePedidoService detallePedidoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private CorreoService correoService;

    private static final Logger logger = LoggerFactory.getLogger(PedidoController.class);

    @GetMapping("/pedido/listado")
    public String listado(
            HttpSession session,
            Model model) {

        Integer usuarioId = (Integer) session.getAttribute("usuarioId");

        if (usuarioId == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioService.buscarUsuario(usuarioId);

        if (usuario == null || usuario.getRol() == null) {
            session.invalidate();
            return "redirect:/login";
        }

        String rol = usuario.getRol().getNombre();

        if (!"Cliente".equals(rol)
                && !"Moderador".equals(rol)
                && !"Administrador".equals(rol)) {
            return "redirect:/";
        }

        List<Pedido> pedidos = pedidoService.listarPedidos();

        if ("Cliente".equals(rol)) {

            List<Pedido> pedidosCliente = new ArrayList<>();

            for (Pedido pedido : pedidos) {
                if (pedido.getCliente().getId().equals(usuarioId)) {
                    pedidosCliente.add(pedido);
                }
            }

            pedidos = pedidosCliente;
        }

        model.addAttribute("pedidos", pedidos);

        return "pedido/listado";
    }

    @GetMapping("/pedido/detalle/{id}")
    public String detalle(
            @PathVariable Integer id,
            HttpSession session,
            Model model) {

        Integer usuarioId = (Integer) session.getAttribute("usuarioId");

        if (usuarioId == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioService.buscarUsuario(usuarioId);

        if (usuario == null || usuario.getRol() == null) {
            session.invalidate();
            return "redirect:/login";
        }

        Pedido pedido = pedidoService.buscarPedido(id);

        if (pedido == null) {
            return "redirect:/pedido/listado";
        }

        String rol = usuario.getRol().getNombre();

        if ("Cliente".equals(rol)) {

            if (!pedido.getCliente().getId().equals(usuarioId)) {
                return "redirect:/pedido/listado";
            }

        } else if (!"Moderador".equals(rol)
                && !"Administrador".equals(rol)) {

            return "redirect:/";
        }

        List<DetallePedido> todosLosDetalles
                = detallePedidoService.listarDetalles();

        List<DetallePedido> detallesPedido = new ArrayList<>();

        for (DetallePedido detalle : todosLosDetalles) {

            if (detalle.getPedido().getId().equals(id)) {
                detallesPedido.add(detalle);
            }
        }

        model.addAttribute("pedido", pedido);
        model.addAttribute("detalles", detallesPedido);

        return "pedido/detalle";
    }

    @PostMapping("/pedido/finalizar")
    @Transactional
    public String finalizar(
            @RequestParam("correo") String correoCliente,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        correoCliente = correoCliente == null ? "" : correoCliente.trim();
        try {
            InternetAddress direccion = new InternetAddress(correoCliente);
            direccion.validate();
        } catch (AddressException ex) {
            redirectAttributes.addFlashAttribute(
                    "error", "Ingrese una dirección de correo válida.");
            return "redirect:/carrito/listado";
        }

        Integer usuarioId = (Integer) session.getAttribute("usuarioId");

        if (usuarioId == null) {
            return "redirect:/login";
        }

        Usuario cliente = usuarioService.buscarUsuario(usuarioId);

        if (cliente == null || cliente.getRol() == null) {
            session.invalidate();
            return "redirect:/login";
        }

        if (!"Cliente".equals(cliente.getRol().getNombre())) {
            return "redirect:/";
        }

        List<ItemCarrito> items
                = carritoService.obtenerItems(usuarioId);

        if (items.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "El carrito está vacío.");

            return "redirect:/carrito/listado";
        }

        List<Producto> productosActuales = new ArrayList<>();

        for (ItemCarrito item : items) {

            Producto productoActual = productoService.buscarProducto(
                    item.getProducto().getId());

            if (productoActual == null
                    || !productoActual.isActivo()
                    || productoActual.getExistencia() < item.getCantidad()) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Uno de los productos ya no tiene suficiente existencia.");

                return "redirect:/carrito/listado";
            }

            productosActuales.add(productoActual);
        }

        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);
        pedido.setFechaPedido(LocalDateTime.now());
        pedido.setTotal(carritoService.calcularTotal(usuarioId));
        pedido.setEstado("Pendiente");

        pedidoService.guardarPedido(pedido);

        List<DetallePedido> detallesFactura = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {

            ItemCarrito item = items.get(i);
            Producto productoActual = productosActuales.get(i);

            productoActual.setExistencia(
                    productoActual.getExistencia() - item.getCantidad());

            productoService.guardarProducto(productoActual);

            DetallePedido detalle = new DetallePedido();

            detalle.setPedido(pedido);
            detalle.setProducto(productoActual);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(productoActual.getPrecio());

            detallePedidoService.guardarDetalle(detalle);
            detallesFactura.add(detalle);
        }

        boolean facturaEnviada = false;
        try {
            correoService.enviarFactura(correoCliente, pedido, detallesFactura);
            facturaEnviada = true;
        } catch (MessagingException | MailException | IllegalStateException ex) {
            logger.error("El pedido #{} se registró, pero no se pudo enviar la factura a {}",
                    pedido.getId(), correoCliente, ex);
        }

        carritoService.vaciarCarrito(usuarioId);

        if (facturaEnviada) {
            redirectAttributes.addFlashAttribute(
                    "mensaje", "¡Tu pedido se registró correctamente y la factura fue enviada al correo indicado!");
        } else {
            redirectAttributes.addFlashAttribute(
                    "mensaje", "¡Tu pedido se registró correctamente!");
            redirectAttributes.addFlashAttribute(
                    "advertenciaCorreo", "No se pudo enviar la factura. El pedido quedó registrado; revise la configuración de Gmail o vuelva a intentarlo.");
        }

        return "redirect:/pedido/listado";
    }
}
