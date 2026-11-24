import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { solicitudApi } from '../api/services';
import { mensajeError } from '../api/http';
import { useAuth } from '../context/AuthContext';
import { Alerta, Cargando } from '../components/Comunes';
import { COLOR_ESTADO, soles } from '../utils/constantes';

/** Dashboard: tarjetas con el total de solicitudes por estado. */
export default function Dashboard() {
  const { usuario, tieneRol } = useAuth();
  const [resumen, setResumen] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    solicitudApi.resumen().then(setResumen).catch((e) => setError(mensajeError(e)));
  }, []);

  const total = resumen?.reduce((s, r) => s + r.cantidad, 0) ?? 0;
  const puedeListar = tieneRol('ASESOR', 'ANALISTA', 'APROBADOR');

  return (
    <>
      <h1>Bienvenido(a), {usuario.nombres}</h1>
      <p className="subtitulo">Resumen general de solicitudes de crédito ({total} en total).</p>
      <Alerta>{error}</Alerta>
      {!resumen && !error && <Cargando />}
      <div className="tarjetas-estado">
        {resumen?.map((r) => {
          const contenido = (
            <>
              <span className="tarjeta-estado-titulo">{r.estado}</span>
              <strong className="tarjeta-estado-numero">{r.cantidad}</strong>
              <span className="tarjeta-estado-monto">{soles(r.montoTotal)}</span>
            </>
          );
          return puedeListar ? (
            <Link key={r.estado} className="tarjeta-estado" style={{ borderTopColor: COLOR_ESTADO[r.estado] }}
                  to={`/solicitudes?estado=${encodeURIComponent(r.estado)}`}>
              {contenido}
            </Link>
          ) : (
            <div key={r.estado} className="tarjeta-estado" style={{ borderTopColor: COLOR_ESTADO[r.estado] }}>
              {contenido}
            </div>
          );
        })}
      </div>
      <div className="tarjeta">
        <h2>Accesos rápidos</h2>
        <div className="acciones">
          {tieneRol('ASESOR') && <Link className="btn btn-primario" to="/solicitudes/nueva">Registrar solicitud</Link>}
          {tieneRol('ASESOR') && <Link className="btn btn-secundario" to="/clientes">Registrar cliente</Link>}
          {tieneRol('ANALISTA') && <Link className="btn btn-primario" to="/evaluacion">Evaluar solicitudes</Link>}
          {tieneRol('APROBADOR') && <Link className="btn btn-primario" to="/resultado">Registrar resultados</Link>}
          {tieneRol('APROBADOR', 'ADMIN') && <Link className="btn btn-secundario" to="/reportes">Ver reportes</Link>}
          {tieneRol('ADMIN') && <Link className="btn btn-primario" to="/usuarios">Gestionar usuarios</Link>}
        </div>
      </div>
    </>
  );
}
