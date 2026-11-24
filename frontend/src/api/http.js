// Cliente HTTP (Axios) que usa la Vista para comunicarse con los Controllers REST del backend.
import axios from 'axios';

export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

const http = axios.create({ baseURL: API_URL });

// Adjunta el token JWT en cada petición.
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// Si el token expiró, cierra la sesión y vuelve al login.
http.interceptors.response.use(
  (r) => r,
  (error) => {
    const url = error.config?.url || '';
    if (error.response?.status === 401 && !url.includes('/auth/login')) {
      localStorage.removeItem('token');
      localStorage.removeItem('usuario');
      window.location.href = '/login?expirada=1';
    }
    return Promise.reject(error);
  },
);

/** Extrae un mensaje legible en español del error devuelto por el backend. */
export function mensajeError(error) {
  const data = error?.response?.data;
  if (data?.mensaje) return data.mensaje;
  if (!error?.response) return 'No se pudo conectar con el servidor. Verifique que el backend esté en ejecución.';
  return 'Ocurrió un error inesperado.';
}

/** Errores por campo (validaciones Bean Validation). */
export function erroresCampos(error) {
  return error?.response?.data?.errores || {};
}

export default http;
