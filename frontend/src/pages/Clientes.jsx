// CU02 Registrar cliente (Asesor) y CU03 Consultar cliente (Asesor, Analista).
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { clienteApi } from '../api/services';
import { erroresCampos, mensajeError } from '../api/http';
import { useAuth } from '../context/AuthContext';
import { Alerta, Campo, EstadoBadge } from '../components/Comunes';
import { fecha, soles } from '../utils/constantes';

const VACIO = { tipoDocumento: 'DNI', numeroDocumento: '', nombres: '', apellidos: '', telefono: '', correo: '' };

function validar(c) {
  const e = {};
  if (!c.numeroDocumento.trim()) e.numeroDocumento = 'El número de documento es obligatorio';
  else if (c.tipoDocumento === 'DNI' && !/^\d{8}$/.test(c.numeroDocumento)) e.numeroDocumento = 'El DNI debe tener 8 dígitos';
  else if (c.tipoDocumento === 'RUC' && !/^\d{11}$/.test(c.numeroDocumento)) e.numeroDocumento = 'El RUC debe tener 11 dígitos';
  if (!c.nombres.trim()) e.nombres = 'Los nombres son obligatorios';
  if (!c.apellidos.trim()) e.apellidos = 'Los apellidos son obligatorios';
  if (c.telefono && !/^\d{7,15}$/.test(c.telefono)) e.telefono = 'Solo dígitos (7 a 15)';
  if (c.correo && !/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(c.correo)) e.correo = 'Correo no válido';
  return e;
}

export default function Clientes() {
  const { tieneRol } = useAuth();
  const [form, setForm] = useState(VACIO);
  const [errores, setErrores] = useState({});
  const [msg, setMsg] = useState({ tipo: '', texto: '' });
  const [criterio, setCriterio] = useState({ tipo: 'documento', valor: '' });
  const [clientes, setClientes] = useState([]);
  const [seleccionado, setSeleccionado] = useState(null);
  const [solicitudes, setSolicitudes] = useState([]);
  const [errorBusqueda, setErrorBusqueda] = useState('');

  const buscar = async (e) => {
    e?.preventDefault();
    setErrorBusqueda('');
    setSeleccionado(null);
    try {
      const params = criterio.valor.trim() ? { [criterio.tipo]: criterio.valor.trim() } : {};
      const lista = await clienteApi.buscar(params);
      setClientes(lista);
      if (!lista.length) setErrorBusqueda('No se encontraron clientes con ese criterio.');
    } catch (err) {
      setErrorBusqueda(mensajeError(err));
    }
  };

  useEffect(() => { buscar(); }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const verSolicitudes = async (c) => {
    setSeleccionado(c);
    try {
      setSolicitudes(await clienteApi.solicitudes(c.idCliente));
    } catch (err) {
      setErrorBusqueda(mensajeError(err));
    }
  };

  const registrar = async (e) => {
    e.preventDefault();
    const errs = validar(form);
    setErrores(errs);
    if (Object.keys(errs).length) {
      setMsg({ tipo: 'error', texto: 'Corrija los campos marcados.' });
      return;
    }
    try {
      const c = await clienteApi.registrar(form);
      setMsg({ tipo: 'exito', texto: `Cliente ${c.nombres} ${c.apellidos} registrado correctamente.` });
      setForm(VACIO);
      buscar();
    } catch (err) {
      setErrores(erroresCampos(err));
      setMsg({ tipo: 'error', texto: mensajeError(err) });
    }
  };

  const set = (campo) => (e) => setForm({ ...form, [campo]: e.target.value });

  return (
    <>
      <h1>Clientes</h1>
      <div className="grid-2">
        {tieneRol('ASESOR') && (
          <form className="tarjeta" onSubmit={registrar} noValidate>
            <h2>Registrar cliente</h2>
            <Alerta tipo={msg.tipo} onClose={() => setMsg({})}>{msg.texto}</Alerta>
            <div className="fila">
              <Campo label="Tipo de documento">
                <select value={form.tipoDocumento} onChange={set('tipoDocumento')}>
                  <option>DNI</option><option>CE</option><option>RUC</option><option>PASAPORTE</option>
                </select>
              </Campo>
              <Campo label="N° de documento *" error={errores.numeroDocumento}>
                <input value={form.numeroDocumento} onChange={set('numeroDocumento')} maxLength={15} />
              </Campo>
            </div>
            <Campo label="Nombres *" error={errores.nombres}>
              <input value={form.nombres} onChange={set('nombres')} maxLength={60} />
            </Campo>
            <Campo label="Apellidos *" error={errores.apellidos}>
              <input value={form.apellidos} onChange={set('apellidos')} maxLength={60} />
            </Campo>
            <div className="fila">
              <Campo label="Teléfono" error={errores.telefono}>
                <input value={form.telefono} onChange={set('telefono')} maxLength={15} />
              </Campo>
              <Campo label="Correo" error={errores.correo}>
                <input type="email" value={form.correo} onChange={set('correo')} maxLength={80} />
              </Campo>
            </div>
            <button className="btn btn-primario">Registrar cliente</button>
          </form>
        )}

        <div className="tarjeta">
          <h2>Consultar cliente</h2>
          <form className="fila buscador" onSubmit={buscar}>
            <select value={criterio.tipo} onChange={(e) => setCriterio({ ...criterio, tipo: e.target.value })}>
              <option value="documento">Por documento</option>
              <option value="nombre">Por nombre</option>
            </select>
            <input placeholder={criterio.tipo === 'documento' ? 'Ej. 70112233' : 'Ej. Quispe'} value={criterio.valor}
                   onChange={(e) => setCriterio({ ...criterio, valor: e.target.value })} />
            <button className="btn btn-secundario">Buscar</button>
          </form>
          <Alerta tipo="info">{errorBusqueda}</Alerta>
          <div className="tabla-contenedor">
            <table>
              <thead><tr><th>Documento</th><th>Cliente</th><th>Teléfono</th><th /></tr></thead>
              <tbody>
                {clientes.map((c) => (
                  <tr key={c.idCliente} className={seleccionado?.idCliente === c.idCliente ? 'fila-activa' : ''}>
                    <td>{c.tipoDocumento} {c.numeroDocumento}</td>
                    <td>{c.nombres} {c.apellidos}</td>
                    <td>{c.telefono}</td>
                    <td><button className="btn btn-link" onClick={() => verSolicitudes(c)}>Ver solicitudes</button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {seleccionado && (
        <div className="tarjeta">
          <h2>Solicitudes de {seleccionado.nombres} {seleccionado.apellidos}</h2>
          <p className="subtitulo">{seleccionado.correo} · {seleccionado.telefono}</p>
          {solicitudes.length === 0 ? (
            <p className="vacio">El cliente no tiene solicitudes registradas.</p>
          ) : (
            <div className="tabla-contenedor">
              <table>
                <thead><tr><th>N°</th><th>Fecha</th><th>Tipo</th><th>Monto</th><th>Plazo</th><th>Estado</th><th /></tr></thead>
                <tbody>
                  {solicitudes.map((s) => (
                    <tr key={s.idSolicitud}>
                      <td>{s.idSolicitud}</td><td>{fecha(s.fechaRegistro)}</td><td>{s.tipoCredito}</td>
                      <td>{soles(s.monto)}</td><td>{s.plazoMeses} meses</td><td><EstadoBadge estado={s.estado} /></td>
                      <td><Link to={`/solicitudes/${s.idSolicitud}`}>Ver detalle</Link></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </>
  );
}
