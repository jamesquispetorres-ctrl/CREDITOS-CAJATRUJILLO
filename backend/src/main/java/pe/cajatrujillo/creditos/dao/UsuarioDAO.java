package pe.cajatrujillo.creditos.dao;

import pe.cajatrujillo.creditos.model.Usuario;

import java.util.List;
import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Patrón DAO: contrato de operaciones sobre la tabla "usuario". */
public interface UsuarioDAO {
    List<Usuario> listar();
    Optional<Usuario> buscarPorId(int idUsuario);
    Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario);
    boolean existeNombreUsuario(String nombreUsuario);
    int insertar(Usuario usuario);
    void actualizar(Usuario usuario);
    void actualizarContrasena(int idUsuario, String contrasenaCifrada);
    void actualizarEstado(int idUsuario, String estado);
}
