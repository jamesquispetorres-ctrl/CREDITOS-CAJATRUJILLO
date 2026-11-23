package pe.cajatrujillo.creditos.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.cajatrujillo.creditos.dto.UsuarioAutenticado;
import pe.cajatrujillo.creditos.dto.UsuarioRequest;
import pe.cajatrujillo.creditos.model.Rol;
import pe.cajatrujillo.creditos.model.Usuario;
import pe.cajatrujillo.creditos.service.UsuarioService;

import java.util.List;
import java.util.Map;

/** CONTROLADOR (MVC) – CU11 Gestionar usuarios y roles (solo ADMIN). */
@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) { this.usuarioService = usuarioService; }

    @GetMapping
    public List<Usuario> listar() { return usuarioService.listar(); }

    @GetMapping("/roles")
    public List<Rol> roles() { return usuarioService.listarRoles(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario crear(@Valid @RequestBody UsuarioRequest request) { return usuarioService.crear(request); }

    @PutMapping("/{id}")
    public Usuario actualizar(@PathVariable int id, @Valid @RequestBody UsuarioRequest request) {
        return usuarioService.actualizar(id, request);
    }

    /** Activar / desactivar: body {"estado": "INACTIVO"}. */
    @PatchMapping("/{id}/estado")
    public Usuario cambiarEstado(@PathVariable int id, @RequestBody Map<String, String> body,
                                 @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return usuarioService.cambiarEstado(id, body.getOrDefault("estado", ""), usuario.idUsuario());
    }
}
