package pe.cajatrujillo.creditos.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cajatrujillo.creditos.dao.RolDAO;
import pe.cajatrujillo.creditos.dao.UsuarioDAO;
import pe.cajatrujillo.creditos.dto.UsuarioRequest;
import pe.cajatrujillo.creditos.exception.NegocioException;
import pe.cajatrujillo.creditos.exception.RecursoNoEncontradoException;
import pe.cajatrujillo.creditos.model.Rol;
import pe.cajatrujillo.creditos.model.Usuario;
import pe.cajatrujillo.creditos.service.UsuarioService;

import java.util.List;

/** CAPA DE NEGOCIO – Implementación de UsuarioService (CU11). Las contraseñas se guardan cifradas con BCrypt. */
@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioDAO usuarioDAO;
    private final RolDAO rolDAO;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioDAO usuarioDAO, RolDAO rolDAO, PasswordEncoder passwordEncoder) {
        this.usuarioDAO = usuarioDAO;
        this.rolDAO = rolDAO;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<Usuario> listar() { return usuarioDAO.listar(); }

    @Override
    public List<Rol> listarRoles() { return rolDAO.listar(); }

    @Override
    @Transactional
    public Usuario crear(UsuarioRequest r) {
        String nombreUsuario = r.nombreUsuario().trim().toLowerCase();
        if (usuarioDAO.existeNombreUsuario(nombreUsuario)) {
            throw new NegocioException("El nombre de usuario '" + nombreUsuario + "' ya está en uso.", true);
        }
        validarContrasena(r.contrasena(), true);
        validarRol(r.idRol());

        Usuario u = new Usuario();
        u.setNombreUsuario(nombreUsuario);
        u.setContrasena(passwordEncoder.encode(r.contrasena()));
        u.setNombres(r.nombres().trim());
        u.setApellidos(r.apellidos().trim());
        u.setIdRol(r.idRol());
        u.setEstado(r.estado() == null || r.estado().isBlank() ? "ACTIVO" : r.estado());
        int id = usuarioDAO.insertar(u);
        return obtener(id);
    }

    @Override
    @Transactional
    public Usuario actualizar(int idUsuario, UsuarioRequest r) {
        Usuario u = obtener(idUsuario);
        validarRol(r.idRol());
        u.setNombres(r.nombres().trim());
        u.setApellidos(r.apellidos().trim());
        u.setIdRol(r.idRol());
        if (r.estado() != null && !r.estado().isBlank()) u.setEstado(r.estado());
        usuarioDAO.actualizar(u);
        if (r.contrasena() != null && !r.contrasena().isBlank()) {
            validarContrasena(r.contrasena(), false);
            usuarioDAO.actualizarContrasena(idUsuario, passwordEncoder.encode(r.contrasena()));
        }
        return obtener(idUsuario);
    }

    @Override
    @Transactional
    public Usuario cambiarEstado(int idUsuario, String estado, int idUsuarioActual) {
        if (!"ACTIVO".equals(estado) && !"INACTIVO".equals(estado)) {
            throw new NegocioException("El estado debe ser ACTIVO o INACTIVO.");
        }
        if (idUsuario == idUsuarioActual && "INACTIVO".equals(estado)) {
            throw new NegocioException("No puede desactivar su propio usuario.");
        }
        obtener(idUsuario);
        usuarioDAO.actualizarEstado(idUsuario, estado);
        return obtener(idUsuario);
    }

    private Usuario obtener(int idUsuario) {
        return usuarioDAO.buscarPorId(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + idUsuario + "."));
    }

    private void validarRol(Integer idRol) {
        rolDAO.buscarPorId(idRol).orElseThrow(() -> new NegocioException("El rol seleccionado no existe."));
    }

    private static void validarContrasena(String contrasena, boolean obligatoria) {
        if (contrasena == null || contrasena.isBlank()) {
            if (obligatoria) throw new NegocioException("La contraseña es obligatoria.");
            return;
        }
        if (contrasena.length() < 6) {
            throw new NegocioException("La contraseña debe tener al menos 6 caracteres.");
        }
    }
}
