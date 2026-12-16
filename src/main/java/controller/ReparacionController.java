package controller;

import domain.Reparacion;
import domain.Dispositivo;
import domain.Usuario;
import service.ReparacionService;
import service.DispositivoService;
import service.UsuarioService;
import java.time.LocalDateTime;
import java.util.Set;
import java.math.BigDecimal;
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

    private static final String ADMINISTRADOR = "Administrador";
    private static final String TECNICO = "Técnico";
    private static final String CLIENTE = "Cliente";

    private static final Set<String> ESTADOS_REPARACION = Set.of(
            "Recibida",
            "En revisión",
            "En reparación",
            "Reparada",
            "Entregada"
    );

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
    public String nueva(HttpSession session, Model model) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return "redirect:/login";
        }

        String rol = usuario.getRol().getNombre();

        if (TECNICO.equals(rol)) {
            return "redirect:/";
        }

        if (!esRolValido(rol)) {
            return "redirect:/";
        }

        model.addAttribute("reparacion", new Reparacion());

        model.addAttribute(
                "esPersonal",
                esPersonal(rol)
        );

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

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return "redirect:/login";
        }

        String rol = usuario.getRol().getNombre();

        if (TECNICO.equals(rol)) {
            return "redirect:/";
        }

        if (!esRolValido(rol)) {
            return "redirect:/";
        }

        tipoDispositivo = tipoDispositivo.trim();
        marcaModelo = marcaModelo.trim();
        problemaReportado = problemaReportado.trim();

        if (tipoDispositivo.isBlank()
                || marcaModelo.isBlank()
                || problemaReportado.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Debes completar todos los campos."
            );

            return "redirect:/reparacion/nueva";
        }

        boolean esPersonal = esPersonal(rol);

        if (esPersonal) {

            nombreCliente = nombreCliente == null
                    ? ""
                    : nombreCliente.trim();

            telefonoCliente = telefonoCliente == null
                    ? ""
                    : telefonoCliente.trim();

            if (nombreCliente.isBlank() || telefonoCliente.isBlank()) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Debes ingresar el nombre y teléfono del cliente."
                );

                return "redirect:/reparacion/nueva";
            }
        }

        Dispositivo dispositivo = new Dispositivo();

        dispositivo.setTipoDispositivo(tipoDispositivo);
        dispositivo.setMarcaModelo(marcaModelo);

        Reparacion reparacion = new Reparacion();

        reparacion.setProblemaReportado(problemaReportado);
        reparacion.setEstado("Recibida");
        reparacion.setFechaSolicitud(LocalDateTime.now());
        reparacion.setDispositivo(dispositivo);

        if (esPersonal) {

            dispositivo.setCliente(null);

            reparacion.setCliente(null);
            reparacion.setTecnico(usuario);
            reparacion.setNombreCliente(nombreCliente);
            reparacion.setTelefonoCliente(telefonoCliente);

        } else {

            dispositivo.setCliente(usuario);

            reparacion.setCliente(usuario);
            reparacion.setNombreCliente(usuario.getNombreCompleto());
            reparacion.setTelefonoCliente(usuario.getTelefono());
        }

        dispositivoService.guardarDispositivo(dispositivo);
        reparacionService.guardarReparacion(reparacion);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "La solicitud de reparación fue registrada correctamente."
        );

        if (esPersonal) {
            return "redirect:/reparacion/gestionar";
        }

        return "redirect:/reparacion/mis-reparaciones";
    }

    @GetMapping("/reparacion/mis-reparaciones")
    public String misReparaciones(
            HttpSession session,
            Model model) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return "redirect:/login";
        }

        if (!CLIENTE.equals(usuario.getRol().getNombre())) {
            return "redirect:/";
        }

        model.addAttribute(
                "reparaciones",
                reparacionService.listarPorCliente(usuario.getId())
        );

        return "reparacion/mis-reparaciones";
    }

    @GetMapping("/reparacion/gestionar")
    public String gestionar(HttpSession session, Model model) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return "redirect:/login";
        }

        String rol = usuario.getRol().getNombre();

        if (!esPersonal(rol)) {
            return "redirect:/";
        }

        model.addAttribute(
                "reparaciones",
                reparacionService.listarReparaciones()
        );

        return "reparacion/gestionar";
    }

    @GetMapping("/administrador/reparaciones")
    public String administrarReparaciones(
            HttpSession session,
            Model model) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return "redirect:/usuario/login";
        }

        if (!ADMINISTRADOR.equals(usuario.getRol().getNombre())) {
            return "redirect:/";
        }

        var reparaciones = reparacionService.listarReparaciones();

        model.addAttribute("reparaciones", reparaciones);
        model.addAttribute("totalReparaciones", reparaciones.size());

        return "administrador/reparaciones/listado";
    }

    @GetMapping("/reparacion/editar/{id}")
    public String editar(
            @PathVariable Integer id,
            @RequestParam(required = false, defaultValue = "false") boolean desdeAdmin,
            HttpSession session,
            Model model) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return "redirect:/login";
        }

        String rol = usuario.getRol().getNombre();

        if (desdeAdmin && !ADMINISTRADOR.equals(rol)) {
            return "redirect:/";
        }

        if (!esPersonal(rol)) {
            return "redirect:/";
        }

        Reparacion reparacion = reparacionService.buscarReparacion(id);

        if (reparacion == null) {
            return desdeAdmin
                    ? "redirect:/administrador/reparaciones"
                    : "redirect:/reparacion/gestionar";
        }

        model.addAttribute("reparacion", reparacion);
        model.addAttribute("desdeAdmin", desdeAdmin);

        return "reparacion/editar";
    }

    @PostMapping("/reparacion/actualizar")
    public String actualizar(
            @RequestParam Integer id,
            @RequestParam String estado,
            @RequestParam(required = false) String diagnostico,
            @RequestParam(required = false) String resultadoTecnico,
            @RequestParam(required = false) BigDecimal costo,
            @RequestParam(required = false, defaultValue = "false") boolean desdeAdmin,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return "redirect:/login";
        }

        String rol = usuario.getRol().getNombre();

        if (desdeAdmin && !ADMINISTRADOR.equals(rol)) {
            return "redirect:/";
        }

        if (!esPersonal(rol)) {
            return "redirect:/";
        }

        Reparacion reparacion = reparacionService.buscarReparacion(id);

        if (reparacion == null) {
            return desdeAdmin
                    ? "redirect:/administrador/reparaciones"
                    : "redirect:/reparacion/gestionar";
        }

        estado = estado.trim();

        if (!ESTADOS_REPARACION.contains(estado)) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "El estado seleccionado no es válido."
            );

            return "redirect:/reparacion/editar/" + id
                    + (desdeAdmin ? "?desdeAdmin=true" : "");
        }

        if (costo != null && costo.compareTo(BigDecimal.ZERO) < 0) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "El costo de la reparación no puede ser negativo."
            );

            return "redirect:/reparacion/editar/" + id
                    + (desdeAdmin ? "?desdeAdmin=true" : "");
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

        return desdeAdmin
                ? "redirect:/administrador/reparaciones"
                : "redirect:/reparacion/gestionar";
    }

    @GetMapping("/reparacion/seguimiento/{id}")
    public String seguimiento(
            @PathVariable Integer id,
            HttpSession session,
            Model model) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return "redirect:/login";
        }

        if (!CLIENTE.equals(usuario.getRol().getNombre())) {
            return "redirect:/";
        }

        Reparacion reparacion
                = reparacionService.buscarReparacion(id);

        if (reparacion == null
                || reparacion.getCliente() == null
                || !reparacion.getCliente().getId().equals(usuario.getId())) {

            return "redirect:/reparacion/mis-reparaciones";
        }

        model.addAttribute("reparacion", reparacion);

        return "reparacion/seguimiento";
    }

    private Usuario obtenerUsuarioSesion(HttpSession session) {

        Integer id = (Integer) session.getAttribute("usuarioId");

        if (id == null) {
            return null;
        }

        Usuario usuario = usuarioService.buscarUsuario(id);

        if (usuario == null) {
            session.invalidate();
        }

        return usuario;
    }

    private boolean esPersonal(String rol) {
        return ADMINISTRADOR.equals(rol) || TECNICO.equals(rol);
    }

    private boolean esRolValido(String rol) {
        return ADMINISTRADOR.equals(rol)
                || TECNICO.equals(rol)
                || CLIENTE.equals(rol);
    }
}
