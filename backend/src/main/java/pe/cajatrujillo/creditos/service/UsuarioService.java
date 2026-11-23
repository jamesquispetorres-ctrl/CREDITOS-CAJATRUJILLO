package pe.cajatrujillo.creditos.service;

import pe.cajatrujillo.creditos.dto.UsuarioRequest;
import pe.cajatrujillo.creditos.model.Rol;
import pe.cajatrujillo.creditos.model.Usuario;

import java.util.List;

/** CAPA DE NEGOCIO: CU11 Gestionar usuarios y roles (Admin). */
public interface UsuarioService {
    List<Usuario> listar();
    List<Rol> listarRoles();
    Usuario crear(UsuarioRequest request);
    Usuario actualizar(int idUsuario, UsuarioRequest request);
    Usuario cambiarEstado(int idUsuario, String estado, int idUsuarioActual);
}
