package controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import service.CarritoService;

@ControllerAdvice
public class CarritoModelAdvice {

    @Autowired
    private CarritoService carritoService;

    @ModelAttribute("totalCarritoMenu")
    public double totalCarritoMenu(HttpSession session) {
        Integer usuarioId = (Integer) session.getAttribute("usuarioId");
        return usuarioId == null ? 0.0 : carritoService.calcularTotal(usuarioId);
    }
}
