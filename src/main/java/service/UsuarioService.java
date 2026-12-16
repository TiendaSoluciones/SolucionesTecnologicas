package service;

import dao.UsuarioRepository;
import domain.Usuario;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarUsuario(Integer id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    public Usuario buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    public long contarClientes() {
        return usuarioRepository.countByRol_Nombre("Cliente");
    }

    public long contarTecnicos() {
        return usuarioRepository.countByRol_Nombre("Técnico");
    }

    // Registrar usuarios nuevos con contraseña cifrada
    public void registrarUsuarioNuevo(Usuario usuario) {
        usuario.setContrasena(
                passwordEncoder.encode(usuario.getContrasena())
        );

        usuarioRepository.save(usuario);
    }

    public void actualizarUsuario(Usuario usuario) {
        usuarioRepository.save(usuario);
    }

    public boolean validarContrasena(
            Usuario usuario,
            String contrasenaIngresada) {

        if (usuario == null
                || usuario.getContrasena() == null
                || contrasenaIngresada == null) {
            return false;
        }

        String contrasenaGuardada = usuario.getContrasena();

        if (contrasenaGuardada.startsWith("$2a$")
                || contrasenaGuardada.startsWith("$2b$")
                || contrasenaGuardada.startsWith("$2y$")) {

            return passwordEncoder.matches(
                    contrasenaIngresada,
                    contrasenaGuardada
            );
        }

        if (contrasenaGuardada.equals(contrasenaIngresada)) {

            usuario.setContrasena(
                    passwordEncoder.encode(contrasenaIngresada)
            );

            usuarioRepository.save(usuario);

            return true;
        }

        return false;
    }

    public void guardarUsuario(Usuario usuario) {
        usuarioRepository.save(usuario);
    }

    public void eliminarUsuario(Integer id) {
        usuarioRepository.deleteById(id);
    }
}
