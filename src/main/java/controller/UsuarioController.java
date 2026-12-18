package controller;

import domain.Usuario;
import domain.Rol;
import service.UsuarioService;
import service.RolService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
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
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import java.util.UUID;
import java.util.Locale;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolService rolService;

    @Autowired
    private MessageSource messageSource;

    @GetMapping("/registro")
    public String registro(Model model) {

        model.addAttribute("usuario", new Usuario());

        return "usuario/registro";
    }

    @PostMapping("/usuario/guardar")
    public String guardar(
            @ModelAttribute Usuario usuario,
            RedirectAttributes redirectAttributes,
            Locale locale) {

        String nombre = usuario.getNombreCompleto();

        if (nombre == null || nombre.trim().length() < 3
                || nombre.trim().length() > 100) {

            redirectAttributes.addFlashAttribute(
                    "error", messageSource.getMessage("registro.error.nombre", null, locale)
            );

            return "redirect:/registro";
        }

        String correo = usuario.getCorreo();

        if (correo == null || correo.trim().isEmpty()
                || correo.trim().length() > 100
                || !correo.trim().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            redirectAttributes.addFlashAttribute(
                    "error", messageSource.getMessage("registro.error.correo", null, locale)
            );

            return "redirect:/registro";
        }

        String telefono = usuario.getTelefono();

        if (telefono != null && telefono.trim().length() > 20) {

            redirectAttributes.addFlashAttribute(
                    "error", messageSource.getMessage("registro.error.telefono", null, locale)
            );

            return "redirect:/registro";
        }

        String contrasena = usuario.getContrasena();

        if (contrasena == null || contrasena.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "error", messageSource.getMessage("registro.error.contrasena", null, locale)
            );

            return "redirect:/registro";
        }

        usuario.setNombreCompleto(nombre.trim());
        usuario.setCorreo(correo.trim().toLowerCase());

        if (telefono != null) {
            usuario.setTelefono(telefono.trim());
        }

        Usuario existe = usuarioService.buscarPorCorreo(
                usuario.getCorreo()
        );

        if (existe != null) {

            redirectAttributes.addFlashAttribute(
                    "error", messageSource.getMessage("registro.error.correo.existe", null, locale)
            );

            return "redirect:/registro";
        }

        Rol rolCliente = rolService.buscarPorNombre("Cliente");

        if (rolCliente == null) {

            redirectAttributes.addFlashAttribute(
                    "error", messageSource.getMessage("registro.error.rol", null, locale)
            );

            return "redirect:/registro";
        }

        usuario.setRol(rolCliente);

        usuarioService.registrarUsuarioNuevo(usuario);

        redirectAttributes.addFlashAttribute(
                "mensaje", messageSource.getMessage("registro.exito", null, locale)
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
            Model model,
            Locale locale) {

        Usuario usuario = usuarioService.buscarPorCorreo(
                correo.trim().toLowerCase()
        );

        if (!usuarioService.validarContrasena(usuario, contrasena)) {

            model.addAttribute(
                    "error", messageSource.getMessage("login.error.credenciales", null, locale)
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

        String nombre = datos.getNombreCompleto();
        if (nombre == null || nombre.trim().length() < 3
                || nombre.trim().length() > 100) {
            redirectAttributes.addFlashAttribute(
                    "error", mensaje("perfil.error.nombre")
            );
            return "redirect:/usuario/perfil";
        }

        String correo = datos.getCorreo();
        if (correo == null || correo.trim().isEmpty()
                || correo.trim().length() > 100
                || !correo.trim().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            redirectAttributes.addFlashAttribute(
                    "error", mensaje("perfil.error.correo.invalido")
            );
            return "redirect:/usuario/perfil";
        }

        String telefono = datos.getTelefono();
        if (telefono != null && telefono.trim().length() > 20) {
            redirectAttributes.addFlashAttribute(
                    "error", mensaje("perfil.error.telefono")
            );
            return "redirect:/usuario/perfil";
        }

        String correoNormalizado = correo.trim().toLowerCase();
        Usuario usuarioCorreo = usuarioService.buscarPorCorreo(correoNormalizado);

        if (usuarioCorreo != null
                && !usuarioCorreo.getId().equals(usuario.getId())) {

            redirectAttributes.addFlashAttribute(
                    "error", mensaje("perfil.error.correo")
            );

            return "redirect:/usuario/perfil";
        }

        usuario.setNombreCompleto(nombre.trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setTelefono(telefono == null ? null : telefono.trim());

        usuarioService.actualizarUsuario(usuario);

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
                "mensaje", mensaje("perfil.exito.actualizado")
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
                "error", mensaje("perfil.error.imagen.requerida")
        );
        return "redirect:/usuario/perfil";
    }

    if (imagen.getSize() > 5 * 1024 * 1024) {
        redirectAttributes.addFlashAttribute(
                "error", mensaje("perfil.error.imagen.tamano")
        );
        return "redirect:/usuario/perfil";
    }

    String nombreOriginal = imagen.getOriginalFilename();

    if (nombreOriginal == null || !nombreOriginal.contains(".")) {
        redirectAttributes.addFlashAttribute(
                "error", mensaje("perfil.error.extension")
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
                "error", mensaje("perfil.error.formato")
        );
        return "redirect:/usuario/perfil";
    }

    try {
        byte[] contenido = imagen.getBytes();

        boolean imagenValida = false;

        if (extension.equals(".jpg")
                || extension.equals(".jpeg")
                || extension.equals(".png")) {

            BufferedImage imagenLeida = ImageIO.read(
                    new ByteArrayInputStream(contenido)
            );

            if (imagenLeida != null) {
                long pixeles = (long) imagenLeida.getWidth()
                        * imagenLeida.getHeight();

                imagenValida = pixeles <= 25_000_000;
            }
        }

        if (extension.equals(".webp") && contenido.length >= 12) {

            String riff = new String(
                    contenido, 0, 4,
                    java.nio.charset.StandardCharsets.US_ASCII
            );

            String webp = new String(
                    contenido, 8, 4,
                    java.nio.charset.StandardCharsets.US_ASCII
            );

            imagenValida = riff.equals("RIFF")
                    && webp.equals("WEBP");
        }

        if (!imagenValida) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    mensaje("perfil.error.imagen.invalida")
            );
            return "redirect:/usuario/perfil";
        }

        Path carpeta = Path.of("uploads", "perfiles");

        Files.createDirectories(carpeta);

        String nombreArchivo = UUID.randomUUID() + extension;

        Path destino = carpeta.resolve(nombreArchivo);

        imagen.transferTo(destino);

        usuario.setRutaImagen(
                "/uploads/perfiles/" + nombreArchivo
        );

        usuarioService.guardarUsuario(usuario);

        session.setAttribute(
                "usuarioFoto", usuario.getRutaImagen()
        );

        redirectAttributes.addFlashAttribute(
                "mensaje", mensaje("perfil.exito.foto")
        );

    } catch (IOException e) {

        redirectAttributes.addFlashAttribute(
                "error", mensaje("perfil.error.guardar.imagen")
        );
    }

    return "redirect:/usuario/perfil";
}


    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session) {

        session.invalidate();

        return "redirect:/";
    }

    private String mensaje(String clave) {
        return messageSource.getMessage(clave, null, LocaleContextHolder.getLocale());
    }
}
