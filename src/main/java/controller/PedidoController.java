package controller;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import domain.Pedido;
import domain.DetallePedido;
import domain.Usuario;
import domain.Producto;
import service.PedidoService;
import service.DetallePedidoService;
import service.UsuarioService;
import service.CarritoService;
import service.ItemCarrito;
import service.ProductoService;
import service.CorreoService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PedidoController {

    @Autowired
    private MessageSource messageSource;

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

    private static final Logger logger
            = LoggerFactory.getLogger(PedidoController.class);

    @GetMapping("/pedido/listado")
    public String listado(
            HttpSession session,
            Model model) {

        Integer usuarioId
                = (Integer) session.getAttribute("usuarioId");

        if (usuarioId == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioService.buscarUsuario(usuarioId);

        if (usuario == null || usuario.getRol() == null) {
            session.invalidate();
            return "redirect:/login";
        }

        String rol = usuario.getRol().getNombre();

        if ("Cliente".equals(rol)) {

            model.addAttribute(
                    "pedidos",
                    pedidoService.listarPedidosPorCliente(usuarioId)
            );

        } else if ("Administrador".equals(rol)) {

            model.addAttribute(
                    "pedidos",
                    pedidoService.listarPedidos()
            );

        } else {

            return "redirect:/";
        }

        return "pedido/listado";
    }

    @GetMapping("/pedido/detalle/{id}")
    public String detalle(
            @PathVariable Integer id,
            HttpSession session,
            Model model) {

        Integer usuarioId
                = (Integer) session.getAttribute("usuarioId");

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

            if (pedido.getCliente() == null
                    || !pedido.getCliente().getId().equals(usuarioId)) {

                return "redirect:/pedido/listado";
            }

        } else if (!"Administrador".equals(rol)) {

            return "redirect:/";
        }

        List<DetallePedido> detallesPedido
                = detallePedidoService.listarDetallesPorPedido(id);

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

        correoCliente = correoCliente == null
                ? ""
                : correoCliente.trim();

        try {

            InternetAddress direccion
                    = new InternetAddress(correoCliente);

            direccion.validate();

        } catch (AddressException ex) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    mensaje("pedido.error.correo")
            );

            return "redirect:/carrito/listado";
        }

        Integer usuarioId
                = (Integer) session.getAttribute("usuarioId");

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
                    "error",
                    mensaje("pedido.error.carrito.vacio")
            );

            return "redirect:/carrito/listado";
        }

        List<Producto> productosActuales = new ArrayList<>();

        boolean preciosActualizados = false;

        for (ItemCarrito item : items) {

            Producto productoActual
                    = productoService.buscarProducto(
                            item.getProducto().getId()
                    );

            if (productoActual == null
                    || !productoActual.isActivo()
                    || productoActual.getExistencia() < item.getCantidad()) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        mensaje("pedido.error.stock")
                );

                return "redirect:/carrito/listado";
            }

            if (item.getProducto().getPrecio().compareTo(
                    productoActual.getPrecio()) != 0) {

                preciosActualizados = true;
            }

            item.setProducto(productoActual);

            productosActuales.add(productoActual);
        }

        if (preciosActualizados) {

            redirectAttributes.addFlashAttribute(
                    "advertenciaPrecio",
                    mensaje("pedido.advertencia.precio")
            );

            return "redirect:/carrito/listado";
        }

        BigDecimal totalPedido = BigDecimal.ZERO;

        for (int i = 0; i < items.size(); i++) {

            ItemCarrito item = items.get(i);
            Producto productoActual = productosActuales.get(i);

            BigDecimal subtotal = productoActual.getPrecio()
                    .multiply(BigDecimal.valueOf(item.getCantidad()));

            totalPedido = totalPedido.add(subtotal);
        }

        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);
        pedido.setFechaPedido(LocalDateTime.now());
        pedido.setTotal(totalPedido);
        pedido.setEstado("Pendiente");

        pedidoService.guardarPedido(pedido);

        List<DetallePedido> detallesFactura = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {

            ItemCarrito item = items.get(i);
            Producto productoActual = productosActuales.get(i);

            productoActual.setExistencia(
                    productoActual.getExistencia() - item.getCantidad()
            );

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

            correoService.enviarFactura(
                    correoCliente,
                    pedido,
                    detallesFactura
            );

            facturaEnviada = true;

        } catch (MessagingException
                | MailException
                | IllegalStateException ex) {

            logger.error(
                    "El pedido #{} se registró, pero no se pudo enviar la factura a {}",
                    pedido.getId(),
                    correoCliente,
                    ex
            );
        }

        carritoService.vaciarCarrito(usuarioId);

        if (facturaEnviada) {

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensaje("pedido.exito.factura")
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensaje("pedido.exito.registrado")
            );

            redirectAttributes.addFlashAttribute(
                    "advertenciaCorreo",
                    mensaje("pedido.advertencia.factura")
            );
        }

        return "redirect:/pedido/listado";
    }

    private String mensaje(String clave) {
        return messageSource.getMessage(clave, null, LocaleContextHolder.getLocale());
    }
}
