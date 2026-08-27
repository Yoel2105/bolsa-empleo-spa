import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { getPerfil, getHabilidades, getPuestosCoincidentes } from '../../api/oferente'

// Panel principal del oferente: muestra perfil, habilidades y puestos con mayor coincidencia.
function OferenteDashboard() {
  const { usuario } = useAuth()
  const [perfil, setPerfil] = useState(null)
  const [habilidades, setHabilidades] = useState([])
  const [puestos, setPuestos] = useState([])

  useEffect(() => {
    getPerfil().then((r) => setPerfil(r.data)).catch(() => {})
    getHabilidades().then((r) => setHabilidades(r.data)).catch(() => {})
    getPuestosCoincidentes().then((r) => setPuestos(r.data)).catch(() => {})
  }, [])

  const top3 = [...puestos].sort((a, b) => b.coincidencia - a.coincidencia).slice(0, 3)

  return (
    <div>
      <div className="page-header">
        <h1>Dashboard <span style={{ color: '#c0392b' }}>Oferente</span></h1>
      </div>

      <div className="alerta alerta-info">
        Bienvenido, <strong>{usuario?.nombre}</strong>
      </div>

      {/* ── ESTADÍSTICAS ── */}
      <div className="dashboard-grid">
        <div className="stat-card">
          <div className="numero">{habilidades.length}</div>
          <div className="etiqueta">Habilidades registradas</div>
        </div>
        <div className="stat-card">
          <div className="numero">{puestos.length}</div>
          <div className="etiqueta">Puestos disponibles</div>
        </div>
        <div className="stat-card">
          <div className="numero">
            {puestos.length > 0 ? Math.max(...puestos.map((p) => p.coincidencia)) : 0}%
          </div>
          <div className="etiqueta">Mayor coincidencia</div>
        </div>
        <div className="stat-card">
          <div className="numero">{perfil?.tieneCV ? '✓' : '✗'}</div>
          <div className="etiqueta">CV cargado</div>
        </div>
      </div>

      {/* ── ACCESOS RÁPIDOS ── */}
      <div className="card">
        <div className="card-header"><div className="card-title">Acciones rápidas</div></div>
        <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
          <Link to="/oferente/habilidades" className="btn btn-primario">Gestionar habilidades</Link>
          <Link to="/oferente/cv"          className="btn btn-secundario">
            {perfil?.tieneCV ? 'Actualizar CV' : 'Subir CV'}
          </Link>
          <Link to="/buscar"               className="btn btn-secundario">Ver puestos disponibles</Link>
        </div>
      </div>

      {/* ── TOP PUESTOS ── */}
      {top3.length > 0 && (
        <div className="card">
          <div className="card-header"><div className="card-title">Tus mejores coincidencias</div></div>
          <div className="tabla-contenedor">
            <table>
              <thead>
                <tr>
                  <th>Puesto</th>
                  <th>Salario</th>
                  <th>Coincidencia</th>
                </tr>
              </thead>
              <tbody>
                {top3.map((p) => (
                  <tr key={p.id}>
                    <td>{p.descripcion}</td>
                    <td>
                      {new Intl.NumberFormat('es-CR', { style: 'currency', currency: 'CRC', minimumFractionDigits: 0 })
                        .format(p.salario)}
                    </td>
                    <td>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                        <div className="barra-coincidencia" style={{ width: 80 }}>
                          <div className="barra-coincidencia-fill" style={{ width: `${p.coincidencia}%` }} />
                        </div>
                        <span style={{ fontWeight: 700, color: '#c0392b' }}>{p.coincidencia}%</span>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* ── DATOS DEL PERFIL ── */}
      {perfil && (
        <div className="card">
          <div className="card-header"><div className="card-title">Mis datos</div></div>
          <table>
            <tbody>
              <tr><td><strong>Nombre</strong></td><td>{perfil.nombre} {perfil.primerApellido}</td></tr>
              <tr><td><strong>Correo</strong></td><td>{perfil.correo}</td></tr>
              <tr><td><strong>Teléfono</strong></td><td>{perfil.telefono}</td></tr>
              <tr><td><strong>Residencia</strong></td><td>{perfil.lugarResidencia}</td></tr>
              <tr><td><strong>Nacionalidad</strong></td><td>{perfil.nacionalidad}</td></tr>
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}

export default OferenteDashboard
