import { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { MENU } from '../utils/constantes';

/** Estructura principal: menú lateral (solo opciones del rol) + barra superior + contenido. */
export default function Layout() {
  const { usuario, logout } = useAuth();
  const navigate = useNavigate();
  const [abierto, setAbierto] = useState(false);
  const opciones = MENU.filter((m) => m.roles.includes(usuario.rol));

  const salir = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="app">
      <aside className={`sidebar ${abierto ? 'abierto' : ''}`}>
        <div className="marca">
          <strong>Caja Trujillo</strong>
          <span>Gestión de Créditos</span>
        </div>
        <nav>
          {opciones.map((m) => (
            <NavLink key={m.ruta} to={m.ruta} end={m.ruta === '/' || m.ruta === '/solicitudes'} onClick={() => setAbierto(false)}>
              <span className="icono" aria-hidden="true">{m.icono}</span>
              {m.texto}
            </NavLink>
          ))}
        </nav>
      </aside>
      {abierto && <div className="velo" onClick={() => setAbierto(false)} />}
      <div className="principal">
        <header className="topbar">
          <button className="hamburguesa" onClick={() => setAbierto(!abierto)} aria-label="Abrir menú">☰</button>
          <span className="titulo-sistema">Sistema de Gestión y Seguimiento de Solicitudes de Crédito</span>
          <div className="usuario">
            <span>
              {usuario.nombres} {usuario.apellidos} <em>{usuario.rol}</em>
            </span>
            <button className="btn btn-claro" onClick={salir}>Cerrar sesión</button>
          </div>
        </header>
        <main className="contenido">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
