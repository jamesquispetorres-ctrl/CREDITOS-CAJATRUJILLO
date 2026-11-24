// CU11 Gestionar usuarios y roles (Admin): crear, editar, desactivar y asignar rol.
import { useEffect, useState } from 'react';
import { usuarioApi } from '../api/services';
import { erroresCampos, mensajeError } from '../api/http';
import { useAuth } from '../context/AuthContext';
import { Alerta, Campo } from '../components/Comunes';

const VACIO = { idUsuario: null, nombreUsuario: '', contrasena: '', nombres: '', apellidos: '', idRol: '', estado: 'ACTIVO' };

export default function Usuarios() {
  const { usuario: actual } = useAuth();
  const [usuarios, setUsuarios] = useState([]);
  const [roles, setRoles] = useState([]);
  const [form, setForm] = useState(VACIO);
  const [errores, setErrores] = useState({});
  const [msg, setMsg] = useState({ tipo: '', texto: '' });

  const cargar = () => usuarioApi.listar().then(setUsuarios).catch((e) => setMsg({ tipo: 'error', texto: mensajeError(e) }));

  useEffect(() => {
    cargar();
    usuarioApi.roles().then((r) => {
      setRoles(r);
      setForm((f) => ({ ...f, idRol: r[0]?.idRol ?? '' }));
    });
  }, []);

  const editando = form.idUsuario !== null;

  const guardar = async (e) => {
    e.preventDefault();
    const errs = {};
    if (!/^[A-Za-z0-9._]{4,30}$/.test(form.nombreUsuario)) errs.nombreUsuario = 'De 4 a 30 caracteres (letras, números, punto o guion bajo)';
    if (!editando && form.contrasena.length < 6) errs.contrasena = 'Mínimo 6 caracteres';
    if (editando && form.contrasena && form.contrasena.length < 6) errs.contrasena = 'Mínimo 6 caracteres';
    if (!form.nombres.trim()) errs.nombres = 'Obligatorio';
    if (!form.apellidos.trim()) errs.apellidos = 'Obligatorio';
    setErrores(errs);
    if (Object.keys(errs).length) return;
    const datos = { ...form, idRol: Number(form.idRol) };
    try {
      if (editando) await usuarioApi.actualizar(form.idUsuario, datos);
      else await usuarioApi.crear(datos);
      setMsg({ tipo: 'exito', texto: editando ? 'Usuario actualizado correctamente.' : 'Usuario creado correctamente.' });
      setForm({ ...VACIO, idRol: roles[0]?.idRol ?? '' });
      cargar();
    } catch (err) {
      setErrores(erroresCampos(err));
      setMsg({ tipo: 'error', texto: mensajeError(err) });
    }
  };

  const editar = (u) => {
    setErrores({});
    setForm({ idUsuario: u.idUsuario, nombreUsuario: u.nombreUsuario, contrasena: '', nombres: u.nombres,
              apellidos: u.apellidos, idRol: u.idRol, estado: u.estado });
  };

  const alternarEstado = async (u) => {
    const nuevo = u.estado === 'ACTIVO' ? 'INACTIVO' : 'ACTIVO';
    if (!window.confirm(`¿Confirma ${nuevo === 'INACTIVO' ? 'desactivar' : 'activar'} al usuario ${u.nombreUsuario}?`)) return;
    try {
      await usuarioApi.cambiarEstado(u.idUsuario, nuevo);
      setMsg({ tipo: 'exito', texto: `Usuario ${u.nombreUsuario} ${nuevo === 'INACTIVO' ? 'desactivado' : 'activado'}.` });
      cargar();
    } catch (err) {
      setMsg({ tipo: 'error', texto: mensajeError(err) });
    }
  };

  const set = (c) => (e) => setForm({ ...form, [c]: e.target.value });

  return (
    <>
      <h1>Usuarios y roles</h1>
      <Alerta tipo={msg.tipo} onClose={() => setMsg({})}>{msg.texto}</Alerta>
      <div className="grid-2 grid-form-lista">
        <form className="tarjeta" onSubmit={guardar} noValidate>
          <h2>{editando ? `Editar usuario: ${form.nombreUsuario}` : 'Nuevo usuario'}</h2>
          <Campo label="Nombre de usuario *" error={errores.nombreUsuario}>
            <input value={form.nombreUsuario} onChange={set('nombreUsuario')} disabled={editando} maxLength={30} />
          </Campo>
          <Campo label={editando ? 'Nueva contraseña (dejar vacío para no cambiar)' : 'Contraseña *'} error={errores.contrasena}>
            <input type="password" value={form.contrasena} onChange={set('contrasena')} autoComplete="new-password" />
          </Campo>
          <Campo label="Nombres *" error={errores.nombres}><input value={form.nombres} onChange={set('nombres')} maxLength={60} /></Campo>
          <Campo label="Apellidos *" error={errores.apellidos}><input value={form.apellidos} onChange={set('apellidos')} maxLength={60} /></Campo>
          <div className="fila">
            <Campo label="Rol *" error={errores.idRol}>
              <select value={form.idRol} onChange={set('idRol')}>
                {roles.map((r) => <option key={r.idRol} value={r.idRol}>{r.nombre}</option>)}
              </select>
            </Campo>
            <Campo label="Estado">
              <select value={form.estado} onChange={set('estado')} disabled={editando && form.idUsuario === actual.idUsuario}>
                <option>ACTIVO</option><option>INACTIVO</option>
              </select>
            </Campo>
          </div>
          <div className="acciones">
            <button className="btn btn-primario">{editando ? 'Guardar cambios' : 'Crear usuario'}</button>
            {editando && <button type="button" className="btn btn-claro" onClick={() => setForm({ ...VACIO, idRol: roles[0]?.idRol })}>Cancelar</button>}
          </div>
        </form>

        <div className="tarjeta tabla-contenedor">
          <table>
            <thead><tr><th>Usuario</th><th>Nombre</th><th>Rol</th><th>Estado</th><th /></tr></thead>
            <tbody>
              {usuarios.map((u) => (
                <tr key={u.idUsuario}>
                  <td>{u.nombreUsuario}</td>
                  <td>{u.nombres} {u.apellidos}</td>
                  <td>{u.nombreRol}</td>
                  <td><span className={`estado-usuario ${u.estado === 'ACTIVO' ? 'activo' : 'inactivo'}`}>{u.estado}</span></td>
                  <td className="acciones-tabla">
                    <button className="btn btn-link" onClick={() => editar(u)}>Editar</button>
                    {u.idUsuario !== actual.idUsuario && (
                      <button className="btn btn-link" onClick={() => alternarEstado(u)}>
                        {u.estado === 'ACTIVO' ? 'Desactivar' : 'Activar'}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}
