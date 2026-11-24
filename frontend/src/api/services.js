// Funciones de acceso a la API agrupadas por recurso (cada una llama a un Controller del backend).
import http from './http';

export const authApi = {
  login: (nombreUsuario, contrasena) => http.post('/auth/login', { nombreUsuario, contrasena }).then((r) => r.data),
};

export const clienteApi = {
  registrar: (cliente) => http.post('/clientes', cliente).then((r) => r.data),
  buscar: (params) => http.get('/clientes', { params }).then((r) => r.data),
  porDocumento: (numero) => http.get(`/clientes/documento/${encodeURIComponent(numero)}`).then((r) => r.data),
  solicitudes: (id) => http.get(`/clientes/${id}/solicitudes`).then((r) => r.data),
};

export const solicitudApi = {
  tiposCredito: () => http.get('/solicitudes/tipos-credito').then((r) => r.data),
  resumen: () => http.get('/solicitudes/resumen').then((r) => r.data),
  listar: (params) => http.get('/solicitudes', { params }).then((r) => r.data),
  detalle: (id) => http.get(`/solicitudes/${id}`).then((r) => r.data),
  cambiarEstado: (id, estado, comentario) => http.put(`/solicitudes/${id}/estado`, { estado, comentario }).then((r) => r.data),
  /** CU04: envía los datos como JSON y los archivos en un solo multipart/form-data. */
  registrar: (solicitud, adjuntos) => {
    const fd = new FormData();
    fd.append('solicitud', new Blob([JSON.stringify(solicitud)], { type: 'application/json' }));
    adjuntos.forEach((a) => {
      fd.append('archivos', a.archivo);
      fd.append('tiposDocumento', a.tipo);
    });
    return http.post('/solicitudes', fd).then((r) => r.data);
  },
  descargarDocumento: (idDocumento) =>
    http.get(`/solicitudes/documentos/${idDocumento}`, { responseType: 'blob' }).then((r) => r.data),
};

export const evaluacionApi = {
  registrar: (datos) => http.post('/evaluaciones', datos).then((r) => r.data),
  resultado: (idSolicitud, resultado, motivo) =>
    http.post(`/evaluaciones/solicitud/${idSolicitud}/resultado`, { resultado, motivo }).then((r) => r.data),
};

export const reporteApi = {
  porEstado: (params) => http.get('/reportes/por-estado', { params }).then((r) => r.data),
  solicitudes: (params) => http.get('/reportes/solicitudes', { params }).then((r) => r.data),
  csv: (params) => http.get('/reportes/csv', { params, responseType: 'blob' }).then((r) => r.data),
};

export const usuarioApi = {
  listar: () => http.get('/usuarios').then((r) => r.data),
  roles: () => http.get('/usuarios/roles').then((r) => r.data),
  crear: (u) => http.post('/usuarios', u).then((r) => r.data),
  actualizar: (id, u) => http.put(`/usuarios/${id}`, u).then((r) => r.data),
  cambiarEstado: (id, estado) => http.patch(`/usuarios/${id}/estado`, { estado }).then((r) => r.data),
};
