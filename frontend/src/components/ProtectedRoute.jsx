import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

// Componente que protege rutas según el rol del usuario logueado.
// Si no hay sesión o el rol no coincide, redirige al inicio.
//
// Uso en App.jsx:
//   <ProtectedRoute roles={['EMPRESA']}>
//     <DashboardEmpresa />
//   </ProtectedRoute>
function ProtectedRoute({ children, roles }) {
  const { usuario } = useAuth()

  // Sin sesión → redirigir al inicio (la Navbar muestra el modal de login)
  if (!usuario) {
    return <Navigate to="/" replace />
  }

  // Rol incorrecto → redirigir al dashboard del rol actual
  if (roles && !roles.includes(usuario.rol)) {
    const dashboards = {
      ADMIN:    '/admin/dashboard',
      EMPRESA:  '/empresa/dashboard',
      OFERENTE: '/oferente/dashboard',
    }
    return <Navigate to={dashboards[usuario.rol] || '/'} replace />
  }

  return children
}

export default ProtectedRoute
