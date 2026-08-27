import { Routes, Route, Navigate } from 'react-router-dom'
import Navbar from './components/Navbar'
import Footer from './components/Footer'
import ProtectedRoute from './components/ProtectedRoute'

// Páginas públicas
import Home from './pages/Home'
import BuscarPuestos from './pages/BuscarPuestos'
import RegistroEmpresa from './pages/RegistroEmpresa'
import RegistroOferente from './pages/RegistroOferente'

// Páginas de empresa
import EmpresaDashboard from './pages/empresa/Dashboard'
import PuestosLista from './pages/empresa/PuestosLista'
import PuestoCrear from './pages/empresa/PuestoCrear'
import BuscarCandidatos from './pages/empresa/BuscarCandidatos'
import CandidatoDetalle from './pages/empresa/CandidatoDetalle'

// Páginas de oferente
import OferenteDashboard from './pages/oferente/Dashboard'
import Habilidades from './pages/oferente/Habilidades'
import SubirCV from './pages/oferente/SubirCV'
import OferentePuestos from './pages/oferente/Puestos'

// Páginas de admin
import AdminDashboard from './pages/admin/Dashboard'
import EmpresasPendientes from './pages/admin/EmpresasPendientes'
import OferentesPendientes from './pages/admin/OferentesPendientes'
import Caracteristicas from './pages/admin/Caracteristicas'

// App define todas las rutas de la aplicación.
// Las rutas protegidas usan ProtectedRoute para verificar el rol del usuario.
function App() {
  return (
    <div className="app-wrapper">
      <Navbar />
      <main className="main-content">
        <Routes>
          {/* ── RUTAS PÚBLICAS ── */}
          <Route path="/" element={<Home />} />
          <Route path="/buscar" element={<BuscarPuestos />} />
          <Route path="/registro/empresa" element={<RegistroEmpresa />} />
          <Route path="/registro/oferente" element={<RegistroOferente />} />

          {/* ── RUTAS DE EMPRESA ── */}
          <Route path="/empresa/dashboard" element={
            <ProtectedRoute roles={['EMPRESA']}><EmpresaDashboard /></ProtectedRoute>
          } />
          <Route path="/empresa/puestos" element={
            <ProtectedRoute roles={['EMPRESA']}><PuestosLista /></ProtectedRoute>
          } />
          <Route path="/empresa/puestos/crear" element={
            <ProtectedRoute roles={['EMPRESA']}><PuestoCrear /></ProtectedRoute>
          } />
          <Route path="/empresa/candidatos" element={
            <ProtectedRoute roles={['EMPRESA']}><BuscarCandidatos /></ProtectedRoute>
          } />
          <Route path="/empresa/candidatos/:id" element={
            <ProtectedRoute roles={['EMPRESA']}><CandidatoDetalle /></ProtectedRoute>
          } />

          {/* ── RUTAS DE OFERENTE ── */}
          <Route path="/oferente/dashboard" element={
            <ProtectedRoute roles={['OFERENTE']}><OferenteDashboard /></ProtectedRoute>
          } />
          <Route path="/oferente/habilidades" element={
            <ProtectedRoute roles={['OFERENTE']}><Habilidades /></ProtectedRoute>
          } />
          <Route path="/oferente/cv" element={
            <ProtectedRoute roles={['OFERENTE']}><SubirCV /></ProtectedRoute>
          } />
          <Route path="/oferente/puestos" element={
            <ProtectedRoute roles={['OFERENTE']}><OferentePuestos /></ProtectedRoute>
          } />

          {/* ── RUTAS DE ADMIN ── */}
          <Route path="/admin/dashboard" element={
            <ProtectedRoute roles={['ADMIN']}><AdminDashboard /></ProtectedRoute>
          } />
          <Route path="/admin/empresas" element={
            <ProtectedRoute roles={['ADMIN']}><EmpresasPendientes /></ProtectedRoute>
          } />
          <Route path="/admin/oferentes" element={
            <ProtectedRoute roles={['ADMIN']}><OferentesPendientes /></ProtectedRoute>
          } />
          <Route path="/admin/caracteristicas" element={
            <ProtectedRoute roles={['ADMIN']}><Caracteristicas /></ProtectedRoute>
          } />

          {/* Cualquier ruta desconocida redirige al inicio */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
      <Footer />
    </div>
  )
}

export default App
