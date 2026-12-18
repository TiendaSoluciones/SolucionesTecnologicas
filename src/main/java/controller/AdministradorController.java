package controller;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import service.UsuarioService;
import service.ProductoService;
import service.CategoriaService;
import service.ReparacionService;
import service.RolService;
import domain.Usuario;
import domain.Rol;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdministradorController {

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolService rolService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private ReparacionService reparacionService;

    @GetMapping("/administrador/inicio")
    public String inicio(HttpSession session, Model model) {

        String rol = (String) session.getAttribute("usuarioRol");

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/usuario/login";
        }

        if (!"Administrador".equals(rol)) {
            return "redirect:/";
        }

        model.addAttribute(
                "totalUsuarios",
                usuarioService.listarUsuarios().size()
        );

        model.addAttribute(
                "totalClientes",
                usuarioService.contarClientes()
        );

        model.addAttribute(
                "totalTecnicos",
                usuarioService.contarTecnicos()
        );

        model.addAttribute(
                "totalProductos",
                productoService.listarProductos().size()
        );

        model.addAttribute(
                "totalCategorias",
                categoriaService.listarCategorias().size()
        );

        model.addAttribute(
                "totalReparaciones",
                reparacionService.listarReparaciones().size()
        );

        return "administrador/inicio";
    }

    @GetMapping("/administrador/usuarios")
    public String usuarios(
            HttpSession session,
            Model model) {

        String rol = (String) session.getAttribute("usuarioRol");

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/usuario/login";
        }

        if (!"Administrador".equals(rol)) {
            return "redirect:/";
        }

        model.addAttribute(
                "usuarios",
                usuarioService.listarUsuarios()
        );

        return "administrador/usuarios/listado";
    }

    @GetMapping("/administrador/usuarios/editar/{id}")
    public String editarUsuario(
            @PathVariable Integer id,
            HttpSession session,
            Model model) {

        String rol = (String) session.getAttribute("usuarioRol");

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/usuario/login";
        }

        if (!"Administrador".equals(rol)) {
            return "redirect:/";
        }

        Usuario usuario = usuarioService.buscarUsuario(id);

        if (usuario == null) {
            return "redirect:/administrador/usuarios";
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", rolService.listarRoles());

        return "administrador/usuarios/modificar";
    }

    @PostMapping("/administrador/usuarios/guardar")
    public String guardarUsuario(
            @ModelAttribute Usuario datos,
            @RequestParam("rol.id") Integer rolId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Integer administradorId = (Integer) session.getAttribute("usuarioId");

        String rolSesion = (String) session.getAttribute("usuarioRol");

        if (administradorId == null) {
            return "redirect:/usuario/login";
        }

        if (!"Administrador".equals(rolSesion)) {
            return "redirect:/";
        }

        Usuario usuario = usuarioService.buscarUsuario(datos.getId());

        if (usuario == null) {
            return "redirect:/administrador/usuarios";
        }

        String nombre = datos.getNombreCompleto();
        String correo = datos.getCorreo();

        if (nombre == null || nombre.trim().length() < 3
                || nombre.trim().length() > 100
                || correo == null || correo.trim().isEmpty()
                || correo.trim().length() > 100
                || !correo.trim().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            redirectAttributes.addFlashAttribute(
                    "error", mensaje("admin.usuario.error.datos")
            );

            return "redirect:/administrador/usuarios/editar/" + datos.getId();
        }

        Usuario usuarioCorreo = usuarioService.buscarPorCorreo(
                correo.trim().toLowerCase()
        );

        if (usuarioCorreo != null
                && !usuarioCorreo.getId().equals(usuario.getId())) {

            redirectAttributes.addFlashAttribute(
                    "error", mensaje("admin.usuario.error.correo")
            );

            return "redirect:/administrador/usuarios/editar/" + datos.getId();
        }

        Rol nuevoRol = rolService.buscarRol(rolId);

        if (nuevoRol == null) {
            redirectAttributes.addFlashAttribute(
                    "error", mensaje("admin.usuario.error.rol")
            );

            return "redirect:/administrador/usuarios/editar/" + datos.getId();
        }

        // Evitar que el administrador quite su propio rol.
        if (administradorId.equals(usuario.getId())
                && !usuario.getRol().getId().equals(rolId)) {

            redirectAttributes.addFlashAttribute(
                    "error", mensaje("admin.usuario.error.rol.propio")
            );

            return "redirect:/administrador/usuarios/editar/" + datos.getId();
        }

        usuario.setNombreCompleto(nombre.trim());
        usuario.setCorreo(correo.trim().toLowerCase());
        usuario.setTelefono(
                datos.getTelefono() == null ? "" : datos.getTelefono().trim()
        );
        usuario.setRol(nuevoRol);

        usuarioService.actualizarUsuario(usuario);

        redirectAttributes.addFlashAttribute(
                "mensaje", mensaje("admin.usuario.exito.actualizado")
        );

        return "redirect:/administrador/usuarios";
    }


    private String mensaje(String clave) {
        return messageSource.getMessage(clave, null, LocaleContextHolder.getLocale());
    }
}
