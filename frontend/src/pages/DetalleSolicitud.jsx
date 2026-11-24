// CU05 Detalle, CU06 Actualizar estado y CU09 Realizar seguimiento (línea de tiempo).
import { useCallback, useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { solicitudApi } from '../api/services';
import { mensajeError } from '../api/http';
import { useAuth } from '../context/AuthContext';
import { Alerta, Cargando, EstadoBadge, LineaTiempo } from '../components/Comunes';
import { descargarBlob, fecha, soles } from '../utils/constantes';

export default function DetalleSolicitud() {
  const { id } = useParams();
  const location = useLocation();
  const { tieneRol } = useAuth();
  const [d, setD] = useState(null);
  const [error, setError] = useState('');
  const [exito, setExito] = useState(location.state?.exito || '');
  const [cambio, setCambio] = useState({ estado: '', comentario: '' });

  const cargar = useCallback(async () => {
    try {
      const datos = await solicitudApi.detalle(id);
      setD(datos);
      setCambio({ estado: datos.estadosPermitidos[0] || '', comentario: '' });
    } catch (err) {
      setError(mensajeError(err));
    }
  }, [id]);

  useEffect(() => { cargar(); }, [cargar]);

  const cambiarEstado = async (e) => {
    e.preventDefault();
    setError('');
    if (!cambio.comentario.trim()) {
      setError('El comentario es obligatorio para cambiar el estado.');
      return;
    }
    if (!window.confirm(`¿Confirma cambiar el estado a "${cambio.estado}"?`)) return;
    try {
      await solicitudApi.cambiarEstado(id, cambio.estado, cambio.comentario.trim());
      setExito(`Estado actualizado a "${cambio.estado}".`);
      cargar();
    } catch (err) {
      setError(mensajeError(err));
    }
  };

  const descargar = async (doc) => {
    try {
      descargarBlob(await solicitudApi.descargarDocumento(doc.idDocumento), doc.nombreArchivo);
    } catch (err) {
      setError(mensajeError(err));
    }
  };

  if (!d) return error ? <Alerta>{error}</Alerta> : <Cargando />;
  const { solicitud: s, cliente, documentos, evaluacion, historial, estadosPermitidos } = d;
  const cerrada = s.estado === 'Aprobada' || s.estado === 'Rechazada';

  return (
    <>
      <div className="cabecera-pagina">
        <h1>Solicitud N° {s.idSolicitud} <EstadoBadge estado={s.estado} /></h1>
        <div className="acciones">
          {tieneRol('ANALISTA') && !cerrada && <Link className="btn btn-primario" to={`/evaluacion/${s.idSolicitud}`}>Registrar evaluación</Link>}
          {tieneRol('APROBADOR') && s.estado === 'En evaluación' && <Link className="btn btn-primario" to={`/resultado/${s.idSolicitud}`}>Registrar resultado</Link>}
          <Link className="btn btn-claro" to="/solicitudes">Volver</Link>
        </div>
      </div>
      <Alerta tipo="exito" onClose={() => setExito('')}>{exito}</Alerta>
      <Alerta onClose={() => setError('')}>{error}</Alerta>

      <div className="grid-2">
        <div className="tarjeta">
          <h2>Datos de la solicitud</h2>
          <dl className="datos">
            <dt>Cliente</dt><dd>{cliente?.nombres} {cliente?.apellidos} ({cliente?.tipoDocumento} {cliente?.numeroDocumento})</dd>
            <dt>Contacto</dt><dd>{cliente?.telefono} · {cliente?.correo}</dd>
            <dt>Tipo de crédito</dt><dd>{s.tipoCredito}</dd>
            <dt>Monto</dt><dd>{soles(s.monto)}</dd>
            <dt>Plazo</dt><dd>{s.plazoMeses} meses</dd>
            <dt>Fecha de registro</dt><dd>{fecha(s.fechaRegistro)}</dd>
            <dt>Registrado por</dt><dd>{s.usuarioNombre}</dd>
          </dl>

          <h2>Documentos</h2>
          {documentos.length === 0 ? <p className="vacio">Sin documentos adjuntos.</p> : (
            <ul className="adjuntos">
              {documentos.map((doc) => (
                <li key={doc.idDocumento}>
                  <span><strong>{doc.tipo}</strong> – {doc.nombreArchivo} ({fecha(doc.fechaCarga)})</span>
                  <button className="btn btn-link" onClick={() => descargar(doc)}>Descargar</button>
                </li>
              ))}
            </ul>
          )}

          <h2>Evaluación</h2>
          {!evaluacion ? <p className="vacio">Aún no se registra evaluación.</p> : (
            <dl className="datos">
              <dt>Analista</dt><dd>{evaluacion.analistaNombre}</dd>
              <dt>Fecha</dt><dd>{fecha(evaluacion.fechaEvaluacion)}</dd>
              <dt>Capacidad de pago</dt><dd>{soles(evaluacion.capacidadPago)} mensuales</dd>
              <dt>Observaciones</dt><dd>{evaluacion.observaciones || '—'}</dd>
              {evaluacion.resultado && <><dt>Resultado</dt><dd><EstadoBadge estado={evaluacion.resultado} /> por {evaluacion.aprobadorNombre}</dd></>}
            </dl>
          )}
        </div>

        <div>
          <div className="tarjeta">
            <h2>Seguimiento</h2>
            <p>Estado actual: <EstadoBadge estado={s.estado} /></p>
            <LineaTiempo historial={historial} />
          </div>

          {tieneRol('ASESOR', 'ANALISTA') && (
            <form className="tarjeta" onSubmit={cambiarEstado}>
              <h2>Actualizar estado</h2>
              {cerrada || estadosPermitidos.length === 0 ? (
                <p className="vacio">La solicitud está cerrada ({s.estado}); no admite más cambios.</p>
              ) : (
                <>
                  <label className="campo">
                    <span className="campo-label">Nuevo estado</span>
                    <select value={cambio.estado} onChange={(e) => setCambio({ ...cambio, estado: e.target.value })}>
                      {estadosPermitidos.map((x) => <option key={x}>{x}</option>)}
                    </select>
                  </label>
                  <label className="campo">
                    <span className="campo-label">Comentario *</span>
                    <textarea maxLength={250} rows={3} value={cambio.comentario}
                              onChange={(e) => setCambio({ ...cambio, comentario: e.target.value })} />
                  </label>
                  <button className="btn btn-primario">Actualizar estado</button>
                </>
              )}
            </form>
          )}
        </div>
      </div>
    </>
  );
}
