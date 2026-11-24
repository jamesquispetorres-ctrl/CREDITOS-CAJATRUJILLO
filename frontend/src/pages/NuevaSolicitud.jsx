// CU04 Registrar solicitud de crédito (Asesor).
// Recorrido: esta Vista → SolicitudController → SolicitudServiceImpl → SolicitudCreditoDAOImpl → MySQL.
import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { clienteApi, solicitudApi } from '../api/services';
import { erroresCampos, mensajeError } from '../api/http';
import { Alerta, Campo } from '../components/Comunes';
import { soles, TIPOS_DOCUMENTO_ADJUNTO } from '../utils/constantes';

const EXT_PERMITIDAS = ['pdf', 'jpg', 'jpeg', 'png'];
const MAX_MB = 5;

export default function NuevaSolicitud() {
  const navigate = useNavigate();
  const [documento, setDocumento] = useState('');
  const [cliente, setCliente] = useState(null);
  const [errorCliente, setErrorCliente] = useState('');
  const [tipos, setTipos] = useState([]);
  const [form, setForm] = useState({ tipoCredito: '', monto: '', plazoMeses: '' });
  const [adjuntos, setAdjuntos] = useState([]);
  const [errores, setErrores] = useState({});
  const [msg, setMsg] = useState('');
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    solicitudApi.tiposCredito().then((t) => {
      setTipos(t);
      setForm((f) => ({ ...f, tipoCredito: t[0] }));
    });
  }, []);

  const buscarCliente = async (e) => {
    e.preventDefault();
    setErrorCliente('');
    setCliente(null);
    if (!documento.trim()) {
      setErrorCliente('Ingrese el número de documento del cliente.');
      return;
    }
    try {
      setCliente(await clienteApi.porDocumento(documento.trim()));
    } catch (err) {
      setErrorCliente(mensajeError(err));
    }
  };

  const agregarArchivos = (e) => {
    const nuevos = [];
    for (const archivo of e.target.files) {
      const ext = archivo.name.split('.').pop().toLowerCase();
      if (!EXT_PERMITIDAS.includes(ext)) {
        setMsg(`"${archivo.name}" no es válido. Solo se aceptan PDF, JPG o PNG.`);
        continue;
      }
      if (archivo.size > MAX_MB * 1024 * 1024) {
        setMsg(`"${archivo.name}" supera ${MAX_MB} MB.`);
        continue;
      }
      nuevos.push({ archivo, tipo: 'DNI' });
    }
    setAdjuntos([...adjuntos, ...nuevos]);
    e.target.value = '';
  };

  const validar = () => {
    const e = {};
    const monto = Number(form.monto);
    const plazo = Number(form.plazoMeses);
    if (!cliente) e.cliente = 'Debe buscar y seleccionar un cliente';
    if (!form.tipoCredito) e.tipoCredito = 'Seleccione el tipo de crédito';
    if (!form.monto) e.monto = 'El monto es obligatorio';
    else if (monto < 300 || monto > 500000) e.monto = 'El monto debe estar entre S/ 300 y S/ 500,000';
    if (!form.plazoMeses) e.plazoMeses = 'El plazo es obligatorio';
    else if (!Number.isInteger(plazo) || plazo < 1 || plazo > 240) e.plazoMeses = 'El plazo debe ser un entero entre 1 y 240';
    return e;
  };

  const registrar = async (ev) => {
    ev.preventDefault();
    const e = validar();
    setErrores(e);
    if (Object.keys(e).length) {
      setMsg(e.cliente || 'Corrija los campos marcados.');
      return;
    }
    if (!window.confirm(`¿Confirma registrar la solicitud de ${soles(form.monto)} a ${form.plazoMeses} meses para ${cliente.nombres} ${cliente.apellidos}?`)) return;
    setEnviando(true);
    setMsg('');
    try {
      const s = await solicitudApi.registrar(
        { idCliente: cliente.idCliente, tipoCredito: form.tipoCredito, monto: Number(form.monto), plazoMeses: Number(form.plazoMeses) },
        adjuntos,
      );
      navigate(`/solicitudes/${s.idSolicitud}`, { state: { exito: `Solicitud N° ${s.idSolicitud} registrada correctamente en estado "Registrada".` } });
    } catch (err) {
      setErrores(erroresCampos(err));
      setMsg(mensajeError(err));
    } finally {
      setEnviando(false);
    }
  };

  return (
    <>
      <h1>Nueva solicitud de crédito</h1>
      <Alerta onClose={() => setMsg('')}>{msg}</Alerta>

      <div className="tarjeta">
        <h2>1. Buscar cliente</h2>
        <form className="fila buscador" onSubmit={buscarCliente}>
          <input placeholder="N° de documento (ej. 70112233)" value={documento} onChange={(e) => setDocumento(e.target.value)} />
          <button className="btn btn-secundario">Buscar</button>
        </form>
        <Alerta tipo="info">{errorCliente && <>{errorCliente} <Link to="/clientes">Ir a Clientes</Link></>}</Alerta>
        {cliente && (
          <div className="cliente-elegido">
            <strong>{cliente.nombres} {cliente.apellidos}</strong>
            <span>{cliente.tipoDocumento} {cliente.numeroDocumento} · {cliente.telefono} · {cliente.correo}</span>
          </div>
        )}
      </div>

      <form className="tarjeta" onSubmit={registrar} noValidate>
        <h2>2. Datos del crédito</h2>
        <div className="fila">
          <Campo label="Tipo de crédito *" error={errores.tipoCredito}>
            <select value={form.tipoCredito} onChange={(e) => setForm({ ...form, tipoCredito: e.target.value })}>
              {tipos.map((t) => <option key={t}>{t}</option>)}
            </select>
          </Campo>
          <Campo label="Monto (S/) *" error={errores.monto}>
            <input type="number" min="300" step="0.01" value={form.monto} onChange={(e) => setForm({ ...form, monto: e.target.value })} />
          </Campo>
          <Campo label="Plazo (meses) *" error={errores.plazoMeses}>
            <input type="number" min="1" max="240" value={form.plazoMeses} onChange={(e) => setForm({ ...form, plazoMeses: e.target.value })} />
          </Campo>
        </div>

        <h2>3. Documentos adjuntos</h2>
        <Campo label="Adjuntar archivos" ayuda={`PDF, JPG o PNG (máx. ${MAX_MB} MB c/u)`}>
          <input type="file" multiple accept=".pdf,.jpg,.jpeg,.png" onChange={agregarArchivos} />
        </Campo>
        {adjuntos.length > 0 && (
          <ul className="adjuntos">
            {adjuntos.map((a, i) => (
              <li key={i}>
                <span>{a.archivo.name}</span>
                <select value={a.tipo} onChange={(e) => setAdjuntos(adjuntos.map((x, j) => (j === i ? { ...x, tipo: e.target.value } : x)))}>
                  {TIPOS_DOCUMENTO_ADJUNTO.map((t) => <option key={t}>{t}</option>)}
                </select>
                <button type="button" className="btn btn-link" onClick={() => setAdjuntos(adjuntos.filter((_, j) => j !== i))}>Quitar</button>
              </li>
            ))}
          </ul>
        )}
        <div className="acciones">
          <button className="btn btn-primario" disabled={enviando}>{enviando ? 'Registrando…' : 'Registrar solicitud'}</button>
          <Link className="btn btn-claro" to="/solicitudes">Cancelar</Link>
        </div>
      </form>
    </>
  );
}
