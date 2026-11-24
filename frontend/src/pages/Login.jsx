// CU01 Autenticar usuario.
import { useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { mensajeError } from '../api/http';
import { Alerta } from '../components/Comunes';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [form, setForm] = useState({ nombreUsuario: '', contrasena: '' });
  const [error, setError] = useState(params.get('expirada') ? 'Su sesión expiró. Ingrese nuevamente.' : '');
  const [enviando, setEnviando] = useState(false);

  const enviar = async (e) => {
    e.preventDefault();
    if (!form.nombreUsuario.trim() || !form.contrasena) {
      setError('Ingrese su usuario y contraseña.');
      return;
    }
    setEnviando(true);
    setError('');
    try {
      await login(form.nombreUsuario.trim(), form.contrasena);
      navigate('/', { replace: true });
    } catch (err) {
      setError(mensajeError(err));
    } finally {
      setEnviando(false);
    }
  };

  return (
    <div className="login-fondo">
      <form className="login-caja" onSubmit={enviar} noValidate>
        <div className="login-marca">
          <strong>Caja Trujillo</strong>
          <span>Sistema de Gestión y Seguimiento de Solicitudes de Crédito</span>
        </div>
        <h1>Iniciar sesión</h1>
        <Alerta>{error}</Alerta>
        <label className="campo">
          <span className="campo-label">Usuario</span>
          <input
            autoFocus
            autoComplete="username"
            value={form.nombreUsuario}
            onChange={(e) => setForm({ ...form, nombreUsuario: e.target.value })}
          />
        </label>
        <label className="campo">
          <span className="campo-label">Contraseña</span>
          <input
            type="password"
            autoComplete="current-password"
            value={form.contrasena}
            onChange={(e) => setForm({ ...form, contrasena: e.target.value })}
          />
        </label>
        <button className="btn btn-primario btn-bloque" disabled={enviando}>
          {enviando ? 'Ingresando…' : 'Ingresar'}
        </button>
        <p className="login-nota">Proyecto académico – Análisis y Diseño de Sistemas de Información</p>
      </form>
    </div>
  );
}
