package pe.cajatrujillo.creditos.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.cajatrujillo.creditos.dto.LoginRequest;
import pe.cajatrujillo.creditos.dto.LoginResponse;
import pe.cajatrujillo.creditos.dto.UsuarioAutenticado;
import pe.cajatrujillo.creditos.model.Usuario;
import pe.cajatrujillo.creditos.service.AuthService;

/** CONTROLADOR (MVC) – CU01 Autenticar usuario. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public Usuario me(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return authService.usuarioActual(usuario.idUsuario());
    }
}
