// CU10 Generar reportes (Aprobador, Admin): por estado y por rango de fechas, con gráfico y exportación.
import { useEffect, useState } from 'react';
import { reporteApi } from '../api/services';
import { mensajeError } from '../api/http';
import { Alerta, EstadoBadge } from '../components/Comunes';
import { COLOR_ESTADO, descargarBlob, ESTADOS, fecha, soles } from '../utils/constantes';

export default function Reportes() {
  const [filtro, setFiltro] = useState({ desde: '', hasta: '', estado: '' });
  const [resumen, setResumen] = useState([]);
  const [detalle, setDetalle] = useState([]);
  const [error, setError] = useState('');

  const params = () => Object.fromEntries(Object.entries(filtro).filter(([, v]) => v));

  const generar = async (e) => {
    e?.preventDefault();
    setError('');
    if (filtro.desde && filtro.hasta && filtro.desde > filtro.hasta) {
      setError("La fecha 'desde' no puede ser posterior a la fecha 'hasta'.");
      return;
    }
    try {
      const { estado, ...rango } = params();
      const [r, d] = await Promise.all([reporteApi.porEstado(rango), reporteApi.solicitudes(params())]);
      setResumen(r);
      setDetalle(d);
    } catch (err) {
      setError(mensajeError(err));
    }
  };

  useEffect(() => { generar(); }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const exportarCsv = async () => {
    try {
      descargarBlob(await reporteApi.csv(params()), 'reporte_solicitudes.csv');
    } catch (err) {
      setError(mensajeError(err));
    }
  };

  const max = Math.max(1, ...resumen.map((r) => r.cantidad));
  const total = resumen.reduce((s, r) => s + r.cantidad, 0);
  const montoTotal = detalle.reduce((s, r) => s + Number(r.monto), 0);

  return (
    <>
      <h1>Reportes</h1>
      <form className="tarjeta filtros no-imprimir" onSubmit={generar}>
        <label className="campo"><span className="campo-label">Desde</span>
          <input type="date" value={filtro.desde} onChange={(e) => setFiltro({ ...filtro, desde: e.target.value })} /></label>
        <label className="campo"><span className="campo-label">Hasta</span>
          <input type="date" value={filtro.hasta} onChange={(e) => setFiltro({ ...filtro, hasta: e.target.value })} /></label>
        <label className="campo"><span className="campo-label">Estado (detalle)</span>
          <select value={filtro.estado} onChange={(e) => setFiltro({ ...filtro, estado: e.target.value })}>
            <option value="">Todos</option>
            {ESTADOS.map((s) => <option key={s}>{s}</option>)}
          </select></label>
        <div className="acciones">
          <button className="btn btn-primario">Generar</button>
          <button type="button" className="btn btn-secundario" onClick={exportarCsv}>Exportar CSV</button>
          <button type="button" className="btn btn-claro" onClick={() => window.print()}>Exportar PDF / Imprimir</button>
        </div>
      </form>
      <Alerta>{error}</Alerta>

      <div className="solo-imprimir">
        <h2>Reporte de solicitudes de crédito – Caja Trujillo</h2>
        <p>Periodo: {filtro.desde ? fecha(filtro.desde) : 'inicio'} al {filtro.hasta ? fecha(filtro.hasta) : 'hoy'}</p>
      </div>

      <div className="grid-2">
        <div className="tarjeta">
          <h2>Solicitudes por estado ({total})</h2>
          <div className="grafico" role="img" aria-label="Gráfico de barras de solicitudes por estado">
            {resumen.map((r) => (
              <div className="barra-fila" key={r.estado}>
                <span className="barra-etiqueta">{r.estado}</span>
                <div className="barra-pista">
                  <div className="barra" style={{ width: `${(r.cantidad / max) * 100}%`, background: COLOR_ESTADO[r.estado] }} />
                </div>
                <span className="barra-valor">{r.cantidad}</span>
              </div>
            ))}
          </div>
        </div>
        <div className="tarjeta">
          <h2>Montos por estado</h2>
          <table>
            <thead><tr><th>Estado</th><th>Cantidad</th><th>Monto total</th></tr></thead>
            <tbody>
              {resumen.map((r) => (
                <tr key={r.estado}><td><EstadoBadge estado={r.estado} /></td><td>{r.cantidad}</td><td className="num">{soles(r.montoTotal)}</td></tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="tarjeta">
        <h2>Detalle ({detalle.length} solicitudes · {soles(montoTotal)})</h2>
        <div className="tabla-contenedor">
          <table>
            <thead><tr><th>N°</th><th>Fecha</th><th>Cliente</th><th>Tipo</th><th>Monto</th><th>Plazo</th><th>Estado</th></tr></thead>
            <tbody>
              {detalle.map((s) => (
                <tr key={s.idSolicitud}>
                  <td>{s.idSolicitud}</td><td>{fecha(s.fechaRegistro)}</td><td>{s.clienteNombre}</td><td>{s.tipoCredito}</td>
                  <td className="num">{soles(s.monto)}</td><td>{s.plazoMeses} m</td><td><EstadoBadge estado={s.estado} /></td>
                </tr>
              ))}
              {detalle.length === 0 && <tr><td colSpan={7} className="vacio">Sin datos para el periodo.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}
