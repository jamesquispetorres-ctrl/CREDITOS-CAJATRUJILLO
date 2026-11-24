import { createContext, useContext, useState } from 'react';
import { authApi } from '../api/services';

const AuthContext = createContext(null);

function leerUsuario() {
  try {
    return JSON.parse(localStorage.getItem('usuario'));
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(leerUsuario);

  const login = async (nombreUsuario, contrasena) => {
    const datos = await authApi.login(nombreUsuario, contrasena);
    const { token, ...perfil } = datos;
    localStorage.setItem('token', token);
    localStorage.setItem('usuario', JSON.stringify(perfil));
    setUsuario(perfil);
    return perfil;
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('usuario');
    setUsuario(null);
  };

  const tieneRol = (...roles) => !!usuario && roles.includes(usuario.rol);

  return <AuthContext.Provider value={{ usuario, login, logout, tieneRol }}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
