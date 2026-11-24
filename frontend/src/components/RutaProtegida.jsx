import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

/** Impide entrar a una pantalla si no hay sesión o si el rol no tiene permiso. */
export default function RutaProtegida({ roles, children }) {
  const { usuario } = useAuth();
  if (!usuario) return <Navigate to="/login" replace />;
  if (roles && !roles.includes(usuario.rol)) {
    return (
      <div className="tarjeta">
        <h2>Acceso no permitido</h2>
        <p>Su rol ({usuario.rol}) no tiene acceso a esta opción.</p>
      </div>
    );
  }
  return children;
}
