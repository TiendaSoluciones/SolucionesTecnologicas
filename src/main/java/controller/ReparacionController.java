package controller;

import domain.Reparacion;
import domain.Dispositivo;
import domain.Usuario;

import service.ReparacionService;
import service.DispositivoService;
import service.UsuarioService;

import java.time.LocalDateTime;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReparacionController {

    @Autowired
    private ReparacionService reparacionService;

    @Autowired
    private DispositivoService dispositivoService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/servicios")
    public String servicios() {

        return "reparacion/servicios";
    }

    @GetMapping("/reparacion/nueva")
    public String nueva(
            HttpSession session,
            Model model) {

        Integer id = (Integer) session.getAttribute("usuarioId");

        if (id == null) {
            return "redirect:/login";
        }

        String rol = (String) session.getAttribute("usuarioRol");

        model.addAttribute("reparacion", new Reparacion());
        model.addAttribute("esTecnico", "Técnico".equals(rol));

        return "reparacion/solicitud";
    }

    @PostMapping("/reparacion/guardar")
    public String guardar(
            @RequestParam String tipoDispositivo,
            @RequestParam String marcaModelo,
            @RequestParam String problemaReportado,
            @RequestParam(required = false) String nombreCliente,
            @RequestParam(required = false) String telefonoCliente,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Integer id = (Integer) session.getAttribute("usuarioId");

        if (id == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioService.buscarUsuario(id);

        if (usuario == null) {
            session.invalidate();
            return "redirect:/login";
        }

        String rol = (String) session.getAttribute("usuarioRol");

        if (tipoDispositivo.isBlank()
                || marcaModelo.isBlank()
                || problemaReportado.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Debes completar todos los campos."
            );

            return "redirect:/reparacion/nueva";
        }

        Dispositivo dispositivo = new Dispositivo();
        dispositivo.setTipoDispositivo(tipoDispositivo);
        dispositivo.setMarcaModelo(marcaModelo);

        Reparacion reparacion = new Reparacion();

        reparacion.setProblemaReportado(problemaReportado);
        reparacion.setEstado("Recibida");
        reparacion.setFechaSolicitud(LocalDateTime.now());
        reparacion.setDispositivo(dispositivo);

        if ("Técnico".equals(rol)) {

            if (nombreCliente == null || nombreCliente.isBlank()
                    || telefonoCliente == null || telefonoCliente.isBlank()) {

                redirectAttributes.addFlashAttribute(
                        "error", "Debes ingresar el nombre y teléfono del cliente."
                );

                return "redirect:/reparacion/nueva";
            }

            dispositivo.setCliente(null);

            reparacion.setCliente(null);
            reparacion.setTecnico(usuario);
            reparacion.setNombreCliente(nombreCliente);
            reparacion.setTelefonoCliente(telefonoCliente);

        } else {

            dispositivo.setCliente(usuario);
            reparacion.setCliente(usuario);
        }

        dispositivoService.guardarDispositivo(dispositivo);
        reparacionService.guardarReparacion(reparacion);

        redirectAttributes.addFlashAttribute(
                "mensaje", "La solicitud de reparación fue registrada correctamente."
        );

        if ("Técnico".equals(rol)) {
            return "redirect:/reparacion/gestionar";
        }

        return "redirect:/reparacion/mis-reparaciones";
    }

    @GetMapping("/reparacion/mis-reparaciones")
    public String misReparaciones(
            HttpSession session,
            Model model) {

        Integer id = (Integer) session.getAttribute("usuarioId");

        if (id == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "reparaciones",
                reparacionService.listarPorCliente(id)
        );

        return "reparacion/mis-reparaciones";
    }

    @GetMapping("/reparacion/gestionar")
    public String gestionar(HttpSession session, Model model) {

        Integer id = (Integer) session.getAttribute("usuarioId");

        if (id == null) {
            return "redirect:/login";
        }

        String rol = (String) session.getAttribute("usuarioRol");

        if (!"Técnico".equals(rol) && !"Administrador".equals(rol)) {
            return "redirect:/";
        }

        model.addAttribute(
                "reparaciones",
                reparacionService.listarReparaciones()
        );

        return "reparacion/gestionar";
    }

    @GetMapping("/reparacion/editar/{id}")
    public String editar(
            @PathVariable Integer id,
            HttpSession session,
            Model model) {

        Integer usuarioId = (Integer) session.getAttribute("usuarioId");

        if (usuarioId == null) {
            return "redirect:/login";
        }

        String rol = (String) session.getAttribute("usuarioRol");

        if (!"Técnico".equals(rol) && !"Administrador".equals(rol)) {
            return "redirect:/";
        }

        Reparacion reparacion = reparacionService.buscarReparacion(id);

        if (reparacion == null) {
            return "redirect:/reparacion/gestionar";
        }

        model.addAttribute("reparacion", reparacion);

        return "reparacion/editar";
    }

    @PostMapping("/reparacion/actualizar")
    public String actualizar(
            @RequestParam Integer id,
            @RequestParam String estado,
            @RequestParam(required = false) String diagnostico,
            @RequestParam(required = false) String resultadoTecnico,
            @RequestParam(required = false) Double costo,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Integer usuarioId = (Integer) session.getAttribute("usuarioId");

        if (usuarioId == null) {
            return "redirect:/login";
        }

        String rol = (String) session.getAttribute("usuarioRol");

        if (!"Técnico".equals(rol) && !"Administrador".equals(rol)) {
            return "redirect:/";
        }

        Reparacion reparacion = reparacionService.buscarReparacion(id);

        if (reparacion == null) {
            return "redirect:/reparacion/gestionar";
        }

        reparacion.setEstado(estado);
        reparacion.setDiagnostico(diagnostico);
        reparacion.setResultadoTecnico(resultadoTecnico);
        reparacion.setCosto(costo);

        reparacionService.guardarReparacion(reparacion);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "La reparación fue actualizada correctamente."
        );

        return "redirect:/reparacion/gestionar";
    }

    @GetMapping("/reparacion/seguimiento/{id}")
    public String seguimiento(
            @PathVariable Integer id,
            HttpSession session,
            Model model) {

        Integer clienteId = (Integer) session.getAttribute("usuarioId");

        if (clienteId == null) {
            return "redirect:/login";
        }

        Reparacion reparacion
                = reparacionService.buscarReparacion(id);

        if (reparacion == null
                || reparacion.getCliente() == null
                || !reparacion.getCliente().getId().equals(clienteId)) {

            return "redirect:/reparacion/mis-reparaciones";
        }

        model.addAttribute("reparacion", reparacion);

        return "reparacion/seguimiento";
    }
}
