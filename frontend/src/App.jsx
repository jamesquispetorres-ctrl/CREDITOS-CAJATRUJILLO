// VISTA (MVC): definición de pantallas y control de acceso por rol en el frontend.
import { Navigate, Route, Routes } from 'react-router-dom';
import Layout from './components/Layout';
import RutaProtegida from './components/RutaProtegida';
import { useAuth } from './context/AuthContext';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Clientes from './pages/Clientes';
import NuevaSolicitud from './pages/NuevaSolicitud';
import Solicitudes from './pages/Solicitudes';
import DetalleSolicitud from './pages/DetalleSolicitud';
import Evaluacion from './pages/Evaluacion';
import Resultado from './pages/Resultado';
import Reportes from './pages/Reportes';
import Usuarios from './pages/Usuarios';

export default function App() {
  const { usuario } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={usuario ? <Navigate to="/" replace /> : <Login />} />
      <Route
        element={
          <RutaProtegida>
            <Layout />
          </RutaProtegida>
        }
      >
        <Route index element={<Dashboard />} />
        <Route path="clientes" element={<RutaProtegida roles={['ASESOR', 'ANALISTA']}><Clientes /></RutaProtegida>} />
        <Route path="solicitudes/nueva" element={<RutaProtegida roles={['ASESOR']}><NuevaSolicitud /></RutaProtegida>} />
        <Route path="solicitudes" element={<RutaProtegida roles={['ASESOR', 'ANALISTA', 'APROBADOR']}><Solicitudes /></RutaProtegida>} />
        <Route path="solicitudes/:id" element={<RutaProtegida roles={['ASESOR', 'ANALISTA', 'APROBADOR']}><DetalleSolicitud /></RutaProtegida>} />
        <Route path="evaluacion" element={<RutaProtegida roles={['ANALISTA']}><Evaluacion /></RutaProtegida>} />
        <Route path="evaluacion/:id" element={<RutaProtegida roles={['ANALISTA']}><Evaluacion /></RutaProtegida>} />
        <Route path="resultado" element={<RutaProtegida roles={['APROBADOR']}><Resultado /></RutaProtegida>} />
        <Route path="resultado/:id" element={<RutaProtegida roles={['APROBADOR']}><Resultado /></RutaProtegida>} />
        <Route path="reportes" element={<RutaProtegida roles={['APROBADOR', 'ADMIN']}><Reportes /></RutaProtegida>} />
        <Route path="usuarios" element={<RutaProtegida roles={['ADMIN']}><Usuarios /></RutaProtegida>} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
