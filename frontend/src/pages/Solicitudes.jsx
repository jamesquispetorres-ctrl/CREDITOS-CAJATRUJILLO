// CU05 Consultar solicitudes con filtros por estado, fecha y cliente.
import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { solicitudApi } from '../api/services';
import { mensajeError } from '../api/http';
import { Alerta, Cargando, EstadoBadge } from '../components/Comunes';
import { ESTADOS, fecha, soles } from '../utils/constantes';

export default function Solicitudes() {
  const [params, setParams] = useSearchParams();
  const [filtro, setFiltro] = useState({
    estado: params.get('estado') || '', desde: '', hasta: '', cliente: '',
  });
  const [lista, setLista] = useState(null);
  const [error, setError] = useState('');

  const cargar = async (f = filtro) => {
    setError('');
    const limpio = Object.fromEntries(Object.entries(f).filter(([, v]) => v));
    try {
      setLista(await solicitudApi.listar(limpio));
    } catch (err) {
      setError(mensajeError(err));
      setLista([]);
    }
  };

  useEffect(() => { cargar(); }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const buscar = (e) => {
    e.preventDefault();
    setParams(filtro.estado ? { estado: filtro.estado } : {});
    cargar();
  };

  const limpiar = () => {
    const vacio = { estado: '', desde: '', hasta: '', cliente: '' };
    setFiltro(vacio);
    setParams({});
    cargar(vacio);
  };

  return (
    <>
      <h1>Solicitudes de crédito</h1>
      <form className="tarjeta filtros" onSubmit={buscar}>
        <label className="campo">
          <span className="campo-label">Estado</span>
          <select value={filtro.estado} onChange={(e) => setFiltro({ ...filtro, estado: e.target.value })}>
            <option value="">Todos</option>
            {ESTADOS.map((s) => <option key={s}>{s}</option>)}
          </select>
        </label>
        <label className="campo">
          <span className="campo-label">Desde</span>
          <input type="date" value={filtro.desde} onChange={(e) => setFiltro({ ...filtro, desde: e.target.value })} />
        </label>
        <label className="campo">
          <span className="campo-label">Hasta</span>
          <input type="date" value={filtro.hasta} onChange={(e) => setFiltro({ ...filtro, hasta: e.target.value })} />
        </label>
        <label className="campo">
          <span className="campo-label">Cliente (nombre o documento)</span>
          <input value={filtro.cliente} onChange={(e) => setFiltro({ ...filtro, cliente: e.target.value })} />
        </label>
        <div className="acciones">
          <button className="btn btn-primario">Filtrar</button>
          <button type="button" className="btn btn-claro" onClick={limpiar}>Limpiar</button>
        </div>
      </form>
      <Alerta>{error}</Alerta>
      {!lista ? <Cargando /> : (
        <div className="tarjeta">
          <p className="subtitulo">{lista.length} solicitud(es) encontradas.</p>
          <div className="tabla-contenedor">
            <table>
              <thead>
                <tr><th>N°</th><th>Fecha</th><th>Cliente</th><th>Tipo de crédito</th><th>Monto</th><th>Plazo</th><th>Estado</th><th /></tr>
              </thead>
              <tbody>
                {lista.map((s) => (
                  <tr key={s.idSolicitud}>
                    <td>{s.idSolicitud}</td>
                    <td>{fecha(s.fechaRegistro)}</td>
                    <td>{s.clienteNombre}<br /><small>{s.clienteDocumento}</small></td>
                    <td>{s.tipoCredito}</td>
                    <td className="num">{soles(s.monto)}</td>
                    <td>{s.plazoMeses} m</td>
                    <td><EstadoBadge estado={s.estado} /></td>
                    <td><Link to={`/solicitudes/${s.idSolicitud}`}>Detalle</Link></td>
                  </tr>
                ))}
                {lista.length === 0 && <tr><td colSpan={8} className="vacio">No hay solicitudes con los filtros indicados.</td></tr>}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </>
  );
}
