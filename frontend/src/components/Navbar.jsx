import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useState } from 'react'
import LoginModal from './LoginModal'

// Barra de navegación principal.
// Muestra links distintos según si hay usuario logueado y su rol.
function Navbar() {
  const { usuario, logout } = useAuth()
  const navigate = useNavigate()
  const [mostrarLogin, setMostrarLogin] = useState(false)

  const handleLogout = () => {
    logout()
    navigate('/')
  }

  // Links del menú según el rol del usuario
  const linksEmpresa = [
    { to: '/empresa/dashboard',  label: 'Dashboard' },
    { to: '/empresa/puestos',    label: 'Mis Puestos' },
    { to: '/empresa/candidatos', label: 'Candidatos' },
  ]

  const linksOferente = [
    { to: '/oferente/dashboard',   label: 'Dashboard' },
    { to: '/oferente/habilidades', label: 'Mis Habilidades' },
    { to: '/oferente/cv',          label: 'Mi CV' },
    { to: '/oferente/puestos',     label: 'Puestos' },
  ]

  // Nota: /oferente/puestos también lo manejamos en App.jsx
  // pero en el router se llama desde OferenteDashboard
  const linksAdmin = [
    { to: '/admin/dashboard',       label: 'Dashboard' },
    { to: '/admin/empresas',        label: 'Empresas' },
    { to: '/admin/oferentes',       label: 'Oferentes' },
    { to: '/admin/caracteristicas', label: 'Características' },
  ]

  let links = []
  if (usuario?.rol === 'EMPRESA')  links = linksEmpresa
  if (usuario?.rol === 'OFERENTE') links = linksOferente
  if (usuario?.rol === 'ADMIN')    links = linksAdmin

  return (
    <>
      <nav className="navbar">
        {/* Marca / Logo */}
        <Link to="/" className="navbar-brand">
          Bolsa <span>Empleo</span>
        </Link>

        {/* Links de navegación */}
        <ul className="navbar-links">
          {/* Siempre visible: Inicio y Buscar */}
          <li><Link to="/">Inicio</Link></li>
          <li><Link to="/buscar">Buscar Puestos</Link></li>

          {/* Links del rol actual */}
          {links.map((l) => (
            <li key={l.to}><Link to={l.to}>{l.label}</Link></li>
          ))}

          {/* Sin sesión: botones de login y registro */}
          {!usuario && (
            <>
              <li>
                <button onClick={() => setMostrarLogin(true)}>Iniciar sesión</button>
              </li>
              <li><Link to="/registro/empresa">Registrar Empresa</Link></li>
              <li><Link to="/registro/oferente">Registrar Oferente</Link></li>
            </>
          )}

          {/* Con sesión: nombre y logout */}
          {usuario && (
            <>
              <li style={{ color: '#bdc3c7', fontSize: '0.85rem' }}>
                {usuario.nombre}
              </li>
              <li>
                <button className="btn-logout" onClick={handleLogout}>Salir</button>
              </li>
            </>
          )}
        </ul>
      </nav>

      {/* Modal de login — aparece al hacer clic en "Iniciar sesión" */}
      {mostrarLogin && <LoginModal onCerrar={() => setMostrarLogin(false)} />}
    </>
  )
}

export default Navbar
