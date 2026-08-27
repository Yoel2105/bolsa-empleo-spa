import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { getEmpresasPendientes, getOferentesPendientes, getReportes, descargarReportePDF } from '../../api/admin'

// Panel de control del administrador con estadísticas y accesos rápidos.
function AdminDashboard() {
  const { usuario } = useAuth()
  const [empresasPendientes, setEmpresasPendientes] = useState([])
  const [oferentesPendientes, setOferentesPendientes] = useState([])
  const [reportes, setReportes] = useState([])

  useEffect(() => {
    getEmpresasPendientes().then((r) => setEmpresasPendientes(r.data)).catch(() => {})
    getOferentesPendientes().then((r) => setOferentesPendientes(r.data)).catch(() => {})
    getReportes().then((r) => setReportes(r.data)).catch(() => {})
  }, [])

  const handleDescargarPDF = async () => {
    try {
      const res = await descargarReportePDF()
      const url = URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }))
      const a = document.createElement('a')
      a.href = url
      a.download = 'reporte-puestos.pdf'
      a.click()
      URL.revokeObjectURL(url)
    } catch {
      alert('Error al generar el PDF')
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1>Dashboard <span style={{ color: '#c0392b' }}>Admin</span></h1>
      </div>

      <div className="alerta alerta-info">
        Bienvenido, <strong>{usuario?.nombre}</strong>
      </div>

      {/* ── ESTADÍSTICAS ── */}
      <div className="dashboard-grid">
        <div className="stat-card">
          <div className="numero">{empresasPendientes.length}</div>
          <div className="etiqueta">Empresas pendientes</div>
        </div>
        <div className="stat-card">
          <div className="numero">{oferentesPendientes.length}</div>
          <div className="etiqueta">Oferentes pendientes</div>
        </div>
        <div className="stat-card">
          <div className="numero">
            {reportes.length > 0 ? reportes[reportes.length - 1].cantidad : 0}
          </div>
          <div className="etiqueta">Puestos este mes</div>
        </div>
        <div className="stat-card">
          <div className="numero">
            {reportes.reduce((acc, r) => acc + Number(r.cantidad), 0)}
          </div>
          <div className="etiqueta">Total puestos</div>
        </div>
      </div>

      {/* ── ACCESOS RÁPIDOS ── */}
      <div className="card">
        <div className="card-header"><div className="card-title">Acciones rápidas</div></div>
        <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
          <Link to="/admin/empresas"        className="btn btn-primario">Aprobar empresas</Link>
          <Link to="/admin/oferentes"       className="btn btn-primario">Aprobar oferentes</Link>
          <Link to="/admin/caracteristicas" className="btn btn-secundario">Gestionar características</Link>
          <button onClick={handleDescargarPDF} className="btn btn-exito">
            Descargar reporte PDF
          </button>
        </div>
      </div>

      {/* ── REPORTES MENSUALES ── */}
      {reportes.length > 0 && (
        <div className="card">
          <div className="card-header"><div className="card-title">Puestos publicados por mes</div></div>
          <div className="tabla-contenedor">
            <table>
              <thead>
                <tr>
                  <th>Año</th>
                  <th>Mes</th>
                  <th>Puestos publicados</th>
                </tr>
              </thead>
              <tbody>
                {reportes.map((r, i) => (
                  <tr key={i}>
                    <td>{r.anio}</td>
                    <td>{r.mesNombre}</td>
                    <td><strong>{r.cantidad}</strong></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  )
}

export default AdminDashboard
