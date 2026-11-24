import { COLOR_ESTADO, fechaHora } from '../utils/constantes';

export function EstadoBadge({ estado }) {
  return (
    <span className="badge" style={{ background: COLOR_ESTADO[estado] || '#64748b' }}>
      {estado}
    </span>
  );
}

/** Mensaje de éxito o error. */
export function Alerta({ tipo = 'error', children, onClose }) {
  if (!children) return null;
  return (
    <div className={`alerta alerta-${tipo}`} role={tipo === 'error' ? 'alert' : 'status'}>
      <span>{children}</span>
      {onClose && (
        <button type="button" className="alerta-cerrar" onClick={onClose} aria-label="Cerrar">
          ×
        </button>
      )}
    </div>
  );
}

export function Campo({ label, error, children, ayuda }) {
  return (
    <label className={`campo ${error ? 'campo-error' : ''}`}>
      <span className="campo-label">{label}</span>
      {children}
      {error ? <small className="error-texto">{error}</small> : ayuda && <small className="ayuda">{ayuda}</small>}
    </label>
  );
}

export function Cargando({ texto = 'Cargando…' }) {
  return <p className="cargando">{texto}</p>;
}

/** CU09: línea de tiempo del historial de estados. */
export function LineaTiempo({ historial }) {
  if (!historial?.length) return <p className="vacio">Sin movimientos registrados.</p>;
  return (
    <ol className="timeline">
      {historial.map((h) => (
        <li key={h.idHistorial}>
          <span className="timeline-punto" style={{ background: COLOR_ESTADO[h.estado] }} />
          <div className="timeline-contenido">
            <div className="timeline-cabecera">
              <EstadoBadge estado={h.estado} />
              <time>{fechaHora(h.fechaCambio)}</time>
            </div>
            {h.comentario && <p>{h.comentario}</p>}
          </div>
        </li>
      ))}
    </ol>
  );
}
