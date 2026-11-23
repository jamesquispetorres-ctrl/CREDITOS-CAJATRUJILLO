package pe.cajatrujillo.creditos.service;

import pe.cajatrujillo.creditos.dto.LoginRequest;
import pe.cajatrujillo.creditos.dto.LoginResponse;
import pe.cajatrujillo.creditos.model.Usuario;

/** CAPA DE NEGOCIO: CU01 Autenticar usuario. */
public interface AuthService {
    LoginResponse login(LoginRequest request);
    Usuario usuarioActual(int idUsuario);
}
