import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { getPerfil, getPuestos } from '../../api/empresa'

// Panel de control de la empresa logueada.
// Muestra estadísticas y accesos rápidos a las funciones principales.
function EmpresaDashboard() {
  const { usuario } = useAuth()
  const [perfil, setPerfil] = useState(null)
  const [puestos, setPuestos] = useState([])

  useEffect(() => {
    getPerfil().then((r) => setPerfil(r.data)).catch(() => {})
    getPuestos().then((r) => setPuestos(r.data)).catch(() => {})
  }, [])

  const activos   = puestos.filter((p) => p.activo).length
  const inactivos = puestos.filter((p) => !p.activo).length
  const publicos  = puestos.filter((p) => p.esPublico && p.activo).length

  return (
    <div>
      <div className="page-header">
        <h1>Dashboard <span style={{ color: '#c0392b' }}>Empresa</span></h1>
      </div>

      <div className="alerta alerta-info">
        Bienvenido, <strong>{usuario?.nombre}</strong>
      </div>

      {/* ── ESTADÍSTICAS ── */}
      <div className="dashboard-grid">
        <div className="stat-card">
          <div className="numero">{puestos.length}</div>
          <div className="etiqueta">Total de puestos</div>
        </div>
        <div className="stat-card">
          <div className="numero">{activos}</div>
          <div className="etiqueta">Puestos activos</div>
        </div>
        <div className="stat-card">
          <div className="numero">{publicos}</div>
          <div className="etiqueta">Puestos públicos</div>
        </div>
        <div className="stat-card">
          <div className="numero">{inactivos}</div>
          <div className="etiqueta">Puestos inactivos</div>
        </div>
      </div>

      {/* ── ACCESOS RÁPIDOS ── */}
      <div className="card">
        <div className="card-header"><div className="card-title">Acciones rápidas</div></div>
        <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
          <Link to="/empresa/puestos/crear" className="btn btn-primario">+ Publicar nuevo puesto</Link>
          <Link to="/empresa/puestos"       className="btn btn-secundario">Ver mis puestos</Link>
          <Link to="/empresa/candidatos"    className="btn btn-secundario">Buscar candidatos</Link>
        </div>
      </div>

      {/* ── DATOS DEL PERFIL ── */}
      {perfil && (
        <div className="card">
          <div className="card-header"><div className="card-title">Datos de la empresa</div></div>
          <table>
            <tbody>
              <tr><td><strong>Nombre</strong></td><td>{perfil.nombre}</td></tr>
              <tr><td><strong>Localización</strong></td><td>{perfil.localizacion}</td></tr>
              <tr><td><strong>Correo</strong></td><td>{perfil.correo}</td></tr>
              <tr><td><strong>Teléfono</strong></td><td>{perfil.telefono}</td></tr>
              <tr><td><strong>Descripción</strong></td><td>{perfil.descripcion}</td></tr>
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}

export default EmpresaDashboard
