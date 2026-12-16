package service;

import domain.DetallePedido;
import domain.Pedido;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;
import java.math.BigDecimal;

@Service
public class CorreoService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String correoRemitente;

    @Value("${spring.mail.password:}")
    private String contrasenaAplicacion;

    public CorreoService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarFactura(String destinatario, Pedido pedido,
            List<DetallePedido> detalles) throws MessagingException, MailException {

        if (correoRemitente == null || correoRemitente.isBlank()
                || contrasenaAplicacion == null || contrasenaAplicacion.isBlank()) {
            throw new IllegalStateException(
                    "Faltan GMAIL_USERNAME o GMAIL_APP_PASSWORD en las variables de entorno.");
        }

        MimeMessage mensaje = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");

        helper.setFrom(correoRemitente);
        helper.setTo(destinatario);
        helper.setSubject("Factura de compra - Pedido #" + pedido.getId());
        helper.setText(generarFacturaHtml(pedido, detalles), true);

        mailSender.send(mensaje);
    }

    private String generarFacturaHtml(Pedido pedido, List<DetallePedido> detalles) {
        NumberFormat moneda = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CR"));
        moneda.setMinimumFractionDigits(2);
        moneda.setMaximumFractionDigits(2);
        DateTimeFormatter fecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'></head>");
        html.append("<body style='margin:0;padding:24px;background:#EAF4FF;font-family:Arial,sans-serif;color:#212529;'>");
        html.append("<div style='max-width:680px;margin:auto;background:#fff;border:1px solid #A9D2F5;border-radius:10px;overflow:hidden;'>");
        html.append("<div style='background:#2456A6;color:#fff;padding:22px;text-align:center;'>");
        html.append("<h1 style='margin:0;'>Soluciones Tecnológicas</h1><p style='margin:8px 0 0;'>Factura de compra</p></div>");
        html.append("<div style='padding:24px;'>");
        html.append("<p>Hola ").append(escapar(pedido.getCliente().getNombreCompleto())).append(",</p>");
        html.append("<p>Gracias por realizar tu compra. Este es el detalle de tu pedido.</p>");
        html.append("<p><strong>Pedido:</strong> #").append(pedido.getId()).append("<br>");
        html.append("<strong>Fecha:</strong> ").append(pedido.getFechaPedido().format(fecha)).append("<br>");
        html.append("<strong>Estado:</strong> ").append(escapar(pedido.getEstado())).append("</p>");
        html.append("<table style='width:100%;border-collapse:collapse;margin-top:20px;'>");
        html.append("<thead><tr style='background:#A9D2F5;'><th style='padding:10px;text-align:left;border-bottom:1px solid #dee2e6;'>Producto</th>");
        html.append("<th style='padding:10px;text-align:center;border-bottom:1px solid #dee2e6;'>Cantidad</th>");
        html.append("<th style='padding:10px;text-align:right;border-bottom:1px solid #dee2e6;'>Precio unitario</th>");
        html.append("<th style='padding:10px;text-align:right;border-bottom:1px solid #dee2e6;'>Subtotal</th></tr></thead><tbody>");

        for (DetallePedido detalle : detalles) {
            String nombre = detalle.getProducto() == null
                    ? "Producto" : escapar(detalle.getProducto().getNombre());
            BigDecimal subtotal = detalle.getPrecioUnitario()
                    .multiply(BigDecimal.valueOf(detalle.getCantidad()));
            html.append("<tr><td style='padding:10px;border-bottom:1px solid #eee;'>")
                    .append(nombre).append("</td>");
            html.append("<td style='padding:10px;text-align:center;border-bottom:1px solid #eee;'>")
                    .append(detalle.getCantidad()).append("</td>");
            html.append("<td style='padding:10px;text-align:right;border-bottom:1px solid #eee;'>₡")
                    .append(moneda.format(detalle.getPrecioUnitario())).append("</td>");
            html.append("<td style='padding:10px;text-align:right;border-bottom:1px solid #eee;'>₡")
                    .append(moneda.format(subtotal)).append("</td></tr>");
        }

        html.append("</tbody></table>");
        html.append("<h2 style='text-align:right;color:#198754;margin-top:24px;'>Total: ₡")
                .append(moneda.format(pedido.getTotal())).append("</h2>");
        html.append("<p style='margin-top:28px;color:#6c757d;font-size:13px;'>Este correo fue generado automáticamente por Soluciones Tecnológicas. Conserva este mensaje como comprobante de tu compra.</p>");
        html.append("</div></div></body></html>");
        return html.toString();
    }

    private String escapar(String texto) {
        return texto == null ? "" : HtmlUtils.htmlEscape(texto);
    }
}
