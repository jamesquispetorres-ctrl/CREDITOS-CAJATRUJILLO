// Menú lateral por rol (CU01: el menú depende del rol autenticado).
export const MENU = [
  { ruta: '/', texto: 'Dashboard', icono: '▦', roles: ['ASESOR', 'ANALISTA', 'APROBADOR', 'ADMIN'] },
  { ruta: '/clientes', texto: 'Clientes', icono: '👤', roles: ['ASESOR', 'ANALISTA'] },
  { ruta: '/solicitudes/nueva', texto: 'Nueva solicitud', icono: '＋', roles: ['ASESOR'] },
  { ruta: '/solicitudes', texto: 'Solicitudes', icono: '☰', roles: ['ASESOR', 'ANALISTA', 'APROBADOR'] },
  { ruta: '/evaluacion', texto: 'Evaluación', icono: '✎', roles: ['ANALISTA'] },
  { ruta: '/resultado', texto: 'Resultado', icono: '✔', roles: ['APROBADOR'] },
  { ruta: '/reportes', texto: 'Reportes', icono: '📊', roles: ['APROBADOR', 'ADMIN'] },
  { ruta: '/usuarios', texto: 'Usuarios', icono: '⚙', roles: ['ADMIN'] },
];

export const ESTADOS = ['Registrada', 'En evaluación', 'Observada', 'Aprobada', 'Rechazada'];

export const COLOR_ESTADO = {
  Registrada: '#2563eb',
  'En evaluación': '#d97706',
  Observada: '#7c3aed',
  Aprobada: '#15803d',
  Rechazada: '#c8102e',
};

export const TIPOS_DOCUMENTO_ADJUNTO = ['DNI', 'Boleta de pago', 'Recibo de servicios', 'Ficha RUC', 'Declaración jurada', 'Otro'];

export const soles = (n) =>
  'S/ ' + Number(n || 0).toLocaleString('es-PE', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

export const fecha = (f) => {
  if (!f) return '';
  const [a, m, d] = String(f).substring(0, 10).split('-');
  return `${d}/${m}/${a}`;
};

export const fechaHora = (f) => (f ? `${fecha(f)} ${String(f).substring(11, 16)}` : '');

export function descargarBlob(blob, nombre) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = nombre;
  a.click();
  URL.revokeObjectURL(url);
}
