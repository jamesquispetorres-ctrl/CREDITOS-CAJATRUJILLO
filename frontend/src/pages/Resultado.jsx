// CU08 Registrar resultado (Aprobador): Aprobada o Rechazada.
import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { evaluacionApi, solicitudApi } from '../api/services';
import { mensajeError } from '../api/http';
import { Alerta, Campo, Cargando, EstadoBadge } from '../components/Comunes';
import { fecha, soles } from '../utils/constantes';

export default function Resultado() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [pendientes, setPendientes] = useState(null);
  const [detalle, setDetalle] = useState(null);
  const [resultado, setResultado] = useState('Aprobada');
  const [motivo, setMotivo] = useState('');
  const [errorMotivo, setErrorMotivo] = useState('');
  const [msg, setMsg] = useState('');

  useEffect(() => {
    if (id) solicitudApi.detalle(id).then(setDetalle).catch((e) => setMsg(mensajeError(e)));
    else solicitudApi.listar({ estado: 'En evaluación' }).then(setPendientes).catch((e) => setMsg(mensajeError(e)));
  }, [id]);

  const guardar = async (e) => {
    e.preventDefault();
    setErrorMotivo('');
    if (resultado === 'Rechazada' && !motivo.trim()) {
      setErrorMotivo('El motivo del rechazo es obligatorio');
      return;
    }
    if (!window.confirm(`¿Confirma registrar la solicitud como ${resultado.toUpperCase()}? Esta acción cierra la solicitud.`)) return;
    try {
      await evaluacionApi.resultado(Number(id), resultado, motivo.trim());
      navigate(`/solicitudes/${id}`, { state: { exito: `Resultado registrado: la solicitud fue ${resultado}.` } });
    } catch (err) {
      setMsg(mensajeError(err));
    }
  };

  if (!id) {
    return (
      <>
        <h1>Registrar resultado</h1>
        <p className="subtitulo">Solicitudes evaluadas que esperan decisión (estado En evaluación).</p>
        <Alerta>{msg}</Alerta>
        {!pendientes ? <Cargando /> : (
          <div className="tarjeta tabla-contenedor">
            <table>
              <thead><tr><th>N°</th><th>Fecha</th><th>Cliente</th><th>Tipo</th><th>Monto</th><th /></tr></thead>
              <tbody>
                {pendientes.map((s) => (
                  <tr key={s.idSolicitud}>
                    <td>{s.idSolicitud}</td><td>{fecha(s.fechaRegistro)}</td><td>{s.clienteNombre}</td>
                    <td>{s.tipoCredito}</td><td className="num">{soles(s.monto)}</td>
                    <td><Link className="btn btn-secundario btn-chico" to={`/resultado/${s.idSolicitud}`}>Decidir</Link></td>
                  </tr>
                ))}
                {pendientes.length === 0 && <tr><td colSpan={6} className="vacio">No hay solicitudes pendientes de decisión.</td></tr>}
              </tbody>
            </table>
          </div>
        )}
      </>
    );
  }

  if (!detalle) return msg ? <Alerta>{msg}</Alerta> : <Cargando />;
  const { solicitud: s, evaluacion } = detalle;

  return (
    <>
      <h1>Resultado de la solicitud N° {s.idSolicitud} <EstadoBadge estado={s.estado} /></h1>
      <Alerta onClose={() => setMsg('')}>{msg}</Alerta>
      <div className="grid-2">
        <div className="tarjeta">
          <h2>Solicitud y evaluación</h2>
          <dl className="datos">
            <dt>Cliente</dt><dd>{s.clienteNombre} ({s.clienteDocumento})</dd>
            <dt>Crédito</dt><dd>{s.tipoCredito} – {soles(s.monto)} a {s.plazoMeses} meses</dd>
            <dt>Cuota referencial</dt><dd>{soles(s.monto / s.plazoMeses)}</dd>
            {evaluacion ? (
              <>
                <dt>Capacidad de pago</dt><dd>{soles(evaluacion.capacidadPago)}</dd>
                <dt>Analista</dt><dd>{evaluacion.analistaNombre} ({fecha(evaluacion.fechaEvaluacion)})</dd>
                <dt>Observaciones</dt><dd>{evaluacion.observaciones || '—'}</dd>
              </>
            ) : (
              <><dt>Evaluación</dt><dd className="error-texto">Sin evaluación registrada</dd></>
            )}
          </dl>
        </div>
        {!evaluacion || s.estado !== 'En evaluación' ? (
          <div className="tarjeta">
            <Alerta tipo="info">
              {!evaluacion
                ? 'No se puede registrar el resultado: la solicitud no tiene evaluación.'
                : `Solo se decide sobre solicitudes "En evaluación". Estado actual: ${s.estado}.`}
            </Alerta>
          </div>
        ) : (
          <form className="tarjeta" onSubmit={guardar} noValidate>
            <h2>Decisión</h2>
            <div className="opciones-resultado">
              {['Aprobada', 'Rechazada'].map((r) => (
                <label key={r} className={`opcion ${resultado === r ? 'activa' : ''} ${r === 'Rechazada' ? 'rechazo' : 'aprobacion'}`}>
                  <input type="radio" name="resultado" value={r} checked={resultado === r} onChange={() => setResultado(r)} />
                  {r === 'Aprobada' ? 'Aprobar' : 'Rechazar'}
                </label>
              ))}
            </div>
            <Campo label={resultado === 'Rechazada' ? 'Motivo del rechazo *' : 'Comentario (opcional)'} error={errorMotivo}>
              <textarea rows={4} maxLength={250} value={motivo} onChange={(e) => setMotivo(e.target.value)} />
            </Campo>
            <div className="acciones">
              <button className="btn btn-primario">Registrar resultado</button>
              <Link className="btn btn-claro" to="/resultado">Cancelar</Link>
            </div>
          </form>
        )}
      </div>
    </>
  );
}
