package pe.cajatrujillo.creditos.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pe.cajatrujillo.creditos.config.JwtService;
import pe.cajatrujillo.creditos.dao.UsuarioDAO;
import pe.cajatrujillo.creditos.dto.LoginRequest;
import pe.cajatrujillo.creditos.dto.LoginResponse;
import pe.cajatrujillo.creditos.exception.CredencialesInvalidasException;
import pe.cajatrujillo.creditos.exception.RecursoNoEncontradoException;
import pe.cajatrujillo.creditos.model.Usuario;
import pe.cajatrujillo.creditos.service.AuthService;

/**
 * CAPA DE NEGOCIO – CU01 Autenticar usuario.
 * Verifica la contraseña con BCrypt, rechaza usuarios inactivos y emite el token JWT.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final String MENSAJE_CREDENCIALES = "Usuario o contraseña incorrectos.";

    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UsuarioDAO usuarioDAO, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioDAO = usuarioDAO;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponse login(LoginRequest r) {
        Usuario u = usuarioDAO.buscarPorNombreUsuario(r.nombreUsuario().trim().toLowerCase())
                .orElseThrow(() -> new CredencialesInvalidasException(MENSAJE_CREDENCIALES));
        if (!passwordEncoder.matches(r.contrasena(), u.getContrasena())) {
            throw new CredencialesInvalidasException(MENSAJE_CREDENCIALES);
        }
        if (!"ACTIVO".equalsIgnoreCase(u.getEstado())) {
            throw new CredencialesInvalidasException("El usuario se encuentra inactivo. Comuníquese con el administrador.");
        }
        return new LoginResponse(jwtService.generarToken(u), u.getIdUsuario(), u.getNombreUsuario(),
                u.getNombres(), u.getApellidos(), u.getNombreRol());
    }

    @Override
    public Usuario usuarioActual(int idUsuario) {
        return usuarioDAO.buscarPorId(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
    }
}
