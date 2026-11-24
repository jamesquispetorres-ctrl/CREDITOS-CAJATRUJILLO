// CU07 Registrar evaluación (Analista).
import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { evaluacionApi, solicitudApi } from '../api/services';
import { erroresCampos, mensajeError } from '../api/http';
import { Alerta, Campo, Cargando, EstadoBadge } from '../components/Comunes';
import { fecha, soles } from '../utils/constantes';

const PENDIENTES = ['Registrada', 'En evaluación', 'Observada'];

export default function Evaluacion() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [pendientes, setPendientes] = useState(null);
  const [detalle, setDetalle] = useState(null);
  const [form, setForm] = useState({ capacidadPago: '', observaciones: '', marcarObservada: false });
  const [errores, setErrores] = useState({});
  const [msg, setMsg] = useState('');

  useEffect(() => {
    if (id) {
      solicitudApi.detalle(id).then((d) => {
        setDetalle(d);
        if (d.evaluacion) {
          setForm({ capacidadPago: d.evaluacion.capacidadPago, observaciones: d.evaluacion.observaciones || '', marcarObservada: false });
        }
      }).catch((e) => setMsg(mensajeError(e)));
    } else {
      Promise.all(PENDIENTES.map((estado) => solicitudApi.listar({ estado })))
        .then((r) => setPendientes(r.flat().sort((a, b) => a.idSolicitud - b.idSolicitud)))
        .catch((e) => setMsg(mensajeError(e)));
    }
  }, [id]);

  const guardar = async (e) => {
    e.preventDefault();
    const errs = {};
    if (form.capacidadPago === '' || Number(form.capacidadPago) < 0) errs.capacidadPago = 'Ingrese una capacidad de pago válida (≥ 0)';
    if (form.marcarObservada && !form.observaciones.trim()) errs.observaciones = 'Indique las observaciones para marcarla como Observada';
    setErrores(errs);
    if (Object.keys(errs).length) return;
    try {
      await evaluacionApi.registrar({
        idSolicitud: Number(id),
        capacidadPago: Number(form.capacidadPago),
        observaciones: form.observaciones.trim(),
        marcarObservada: form.marcarObservada,
      });
      navigate(`/solicitudes/${id}`, {
        state: { exito: form.marcarObservada ? 'Evaluación registrada. La solicitud quedó Observada.' : 'Evaluación registrada. La solicitud está En evaluación.' },
      });
    } catch (err) {
      setErrores(erroresCampos(err));
      setMsg(mensajeError(err));
    }
  };

  if (!id) {
    return (
      <>
        <h1>Evaluación de solicitudes</h1>
        <p className="subtitulo">Solicitudes pendientes de evaluar (Registradas, En evaluación u Observadas).</p>
        <Alerta>{msg}</Alerta>
        {!pendientes ? <Cargando /> : (
          <div className="tarjeta tabla-contenedor">
            <table>
              <thead><tr><th>N°</th><th>Fecha</th><th>Cliente</th><th>Tipo</th><th>Monto</th><th>Estado</th><th /></tr></thead>
              <tbody>
                {pendientes.map((s) => (
                  <tr key={s.idSolicitud}>
                    <td>{s.idSolicitud}</td><td>{fecha(s.fechaRegistro)}</td><td>{s.clienteNombre}</td><td>{s.tipoCredito}</td>
                    <td className="num">{soles(s.monto)}</td><td><EstadoBadge estado={s.estado} /></td>
                    <td><Link className="btn btn-secundario btn-chico" to={`/evaluacion/${s.idSolicitud}`}>Evaluar</Link></td>
                  </tr>
                ))}
                {pendientes.length === 0 && <tr><td colSpan={7} className="vacio">No hay solicitudes pendientes.</td></tr>}
              </tbody>
            </table>
          </div>
        )}
      </>
    );
  }

  if (!detalle) return msg ? <Alerta>{msg}</Alerta> : <Cargando />;
  const s = detalle.solicitud;
  const cerrada = s.estado === 'Aprobada' || s.estado === 'Rechazada';
  const cuota = s.monto / s.plazoMeses;

  return (
    <>
      <h1>Evaluar solicitud N° {s.idSolicitud} <EstadoBadge estado={s.estado} /></h1>
      <Alerta onClose={() => setMsg('')}>{msg}</Alerta>
      <div className="grid-2">
        <div className="tarjeta">
          <h2>Resumen</h2>
          <dl className="datos">
            <dt>Cliente</dt><dd>{s.clienteNombre} ({s.clienteDocumento})</dd>
            <dt>Tipo</dt><dd>{s.tipoCredito}</dd>
            <dt>Monto / plazo</dt><dd>{soles(s.monto)} a {s.plazoMeses} meses</dd>
            <dt>Cuota referencial</dt><dd>{soles(cuota)} (sin intereses)</dd>
            <dt>Documentos</dt><dd>{detalle.documentos.length} adjunto(s)</dd>
          </dl>
          <Link to={`/solicitudes/${s.idSolicitud}`}>Ver detalle completo</Link>
        </div>
        {cerrada ? (
          <div className="tarjeta"><p className="vacio">La solicitud está {s.estado}; ya no puede evaluarse.</p></div>
        ) : (
          <form className="tarjeta" onSubmit={guardar} noValidate>
            <h2>Datos de la evaluación</h2>
            <Campo label="Capacidad de pago mensual (S/) *" error={errores.capacidadPago}>
              <input type="number" min="0" step="0.01" value={form.capacidadPago}
                     onChange={(e) => setForm({ ...form, capacidadPago: e.target.value })} />
            </Campo>
            <Campo label="Observaciones" error={errores.observaciones}>
              <textarea rows={4} maxLength={250} value={form.observaciones}
                        onChange={(e) => setForm({ ...form, observaciones: e.target.value })} />
            </Campo>
            <label className="check">
              <input type="checkbox" checked={form.marcarObservada}
                     onChange={(e) => setForm({ ...form, marcarObservada: e.target.checked })} />
              Marcar la solicitud como <strong>Observada</strong> (requiere subsanación)
            </label>
            {form.capacidadPago !== '' && Number(form.capacidadPago) < cuota && (
              <Alerta tipo="info">La capacidad de pago es menor que la cuota referencial ({soles(cuota)}).</Alerta>
            )}
            <div className="acciones">
              <button className="btn btn-primario">Guardar evaluación</button>
              <Link className="btn btn-claro" to="/evaluacion">Cancelar</Link>
            </div>
          </form>
        )}
      </div>
    </>
  );
}
