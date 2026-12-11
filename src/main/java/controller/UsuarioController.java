package controller;

import domain.Usuario;
import domain.Rol;
import service.UsuarioService;
import service.RolService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolService rolService;

    @GetMapping("/registro")
    public String registro(Model model) {

        model.addAttribute("usuario", new Usuario());

        return "usuario/registro";
    }

    @PostMapping("/usuario/guardar")
    public String guardar(
            @ModelAttribute Usuario usuario,
            RedirectAttributes redirectAttributes) {

        Usuario existe = usuarioService.buscarPorCorreo(
                usuario.getCorreo().trim().toLowerCase()
        );

        if (existe != null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Este correo ya se encuentra registrado."
            );

            return "redirect:/registro";
        }

        Rol rolCliente = rolService.buscarPorNombre("Cliente");

        if (rolCliente == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "No se encontró el rol Cliente en la base de datos."
            );

            return "redirect:/registro";
        }

        usuario.setCorreo(usuario.getCorreo().trim().toLowerCase());

        usuario.setRol(rolCliente);

        usuarioService.guardarUsuario(usuario);

        redirectAttributes.addFlashAttribute(
                "mensaje", "Tu cuenta fue creada correctamente."
        );

        return "redirect:/login";
    }

    @GetMapping({"/login", "/usuario/login"})
    public String login() {

        return "usuario/login";
    }

    @PostMapping("/login")
    public String iniciarSesion(
            @RequestParam String correo,
            @RequestParam String contrasena,
            HttpSession session,
            Model model) {

        Usuario usuario = usuarioService.buscarPorCorreo(
                correo.trim().toLowerCase()
        );

        if (usuario == null
                || usuario.getContrasena() == null
                || !usuario.getContrasena().equals(contrasena)) {

            model.addAttribute(
                    "error", "Correo o contraseña incorrectos."
            );

            return "usuario/login";
        }

        session.setAttribute("usuarioId", usuario.getId());

        session.setAttribute(
                "usuarioNombre", usuario.getNombreCompleto()
        );

        session.setAttribute(
                "usuarioCorreo", usuario.getCorreo()
        );

        session.setAttribute(
                "usuarioRol", usuario.getRol().getNombre()
        );

        session.setAttribute(
                "usuarioFoto", usuario.getRutaImagen()
        );

        return "redirect:/usuario/perfil";
    }

    @GetMapping("/usuario/perfil")
    public String perfil(
            HttpSession session,
            Model model) {

        Integer id = (Integer) session.getAttribute("usuarioId");

        if (id == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioService.buscarUsuario(id);

        if (usuario == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("usuario", usuario);

        return "usuario/perfil";
    }

    @PostMapping("/usuario/perfil/guardar")
    public String actualizarPerfil(
            @ModelAttribute Usuario datos,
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

        Usuario usuarioCorreo = usuarioService.buscarPorCorreo(
                datos.getCorreo().trim().toLowerCase()
        );

        // Comprobar si el correo pertenece a otro usuario
        if (usuarioCorreo != null
                && !usuarioCorreo.getId().equals(usuario.getId())) {

            redirectAttributes.addFlashAttribute(
                    "error", "El correo ya está siendo utilizado."
            );

            return "redirect:/usuario/perfil";
        }

        usuario.setNombreCompleto(datos.getNombreCompleto());
        usuario.setCorreo(datos.getCorreo().trim().toLowerCase());
        usuario.setTelefono(datos.getTelefono());

        usuarioService.guardarUsuario(usuario);

        session.setAttribute(
                "usuarioFoto", usuario.getRutaImagen()
        );

        session.setAttribute(
                "usuarioNombre", usuario.getNombreCompleto()
        );

        session.setAttribute(
                "usuarioCorreo", usuario.getCorreo()
        );

        redirectAttributes.addFlashAttribute(
                "mensaje", "Perfil actualizado correctamente."
        );

        return "redirect:/usuario/perfil";
    }

    @PostMapping("/usuario/perfil/foto")
    public String actualizarFoto(
            @RequestParam("imagen") MultipartFile imagen,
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

        if (imagen.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Seleccioná una imagen."
            );
            return "redirect:/usuario/perfil";
        }

        String tipo = imagen.getContentType();

        if (tipo == null || !tipo.startsWith("image/")) {
            redirectAttributes.addFlashAttribute(
                    "error", "El archivo debe ser una imagen."
            );
            return "redirect:/usuario/perfil";
        }

        String nombreOriginal = imagen.getOriginalFilename();

        if (nombreOriginal == null || !nombreOriginal.contains(".")) {
            redirectAttributes.addFlashAttribute(
                    "error", "El archivo no tiene una extensión válida."
            );
            return "redirect:/usuario/perfil";
        }

        String extension = nombreOriginal.substring(
                nombreOriginal.lastIndexOf(".")
        ).toLowerCase();

        if (!extension.equals(".jpg")
                && !extension.equals(".jpeg")
                && !extension.equals(".png")
                && !extension.equals(".webp")) {

            redirectAttributes.addFlashAttribute(
                    "error", "Usá una imagen JPG, PNG o WEBP."
            );

            return "redirect:/usuario/perfil";
        }

        try {
            Path carpeta = Path.of("uploads", "perfiles");

            Files.createDirectories(carpeta);

            String nombreArchivo = UUID.randomUUID() + extension;

            Path destino = carpeta.resolve(nombreArchivo);

            imagen.transferTo(destino);

            usuario.setRutaImagen(
                    "/uploads/perfiles/" + nombreArchivo
            );

            usuarioService.guardarUsuario(usuario);

            redirectAttributes.addFlashAttribute(
                    "mensaje", "Foto de perfil actualizada correctamente."
            );

        } catch (IOException e) {

            redirectAttributes.addFlashAttribute(
                    "error", "No se pudo guardar la imagen."
            );
        }

        return "redirect:/usuario/perfil";
    }

    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session) {

        session.invalidate();

        return "redirect:/";
    }
}
