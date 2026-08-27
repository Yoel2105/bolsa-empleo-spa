import { useEffect, useState } from 'react'
import { useSearchParams, Link } from 'react-router-dom'
import { getPuestos, getCandidatos, descargarCV } from '../../api/empresa'

// Página para buscar candidatos que coincidan con un puesto.
// La empresa selecciona un puesto y ve la lista de oferentes con % de coincidencia.
function BuscarCandidatos() {
  const [searchParams] = useSearchParams()
  const puestoIdParam = searchParams.get('puestoId')

  const [puestos, setPuestos] = useState([])
  const [puestoId, setPuestoId] = useState(puestoIdParam || '')
  const [candidatos, setCandidatos] = useState([])
  const [cargando, setCargando] = useState(false)
  const [buscado, setBuscado] = useState(false)

  useEffect(() => {
    getPuestos().then((r) => setPuestos(r.data)).catch(() => {})
  }, [])

  // Si viene un puestoId en la URL, buscar automáticamente
  useEffect(() => {
    if (puestoIdParam) buscar(puestoIdParam)
  }, [puestoIdParam])

  const buscar = async (id) => {
    if (!id) return
    setCargando(true)
    setBuscado(true)
    try {
      const res = await getCandidatos(id)
      setCandidatos(res.data)
    } catch {
      setCandidatos([])
    } finally {
      setCargando(false)
    }
  }

  const handleDescargarCV = async (candidato) => {
    try {
      const res = await descargarCV(candidato.id)
      const url = URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }))
      const a = document.createElement('a')
      a.href = url
      a.download = `CV_${candidato.nombre}_${candidato.primerApellido}.pdf`
      a.click()
      URL.revokeObjectURL(url)
    } catch {
      alert('No se pudo descargar el CV.')
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1>Buscar <span style={{ color: '#c0392b' }}>Candidatos</span></h1>
      </div>

      {/* Selector de puesto */}
      <div className="card">
        <div className="card-header"><div className="card-title">Seleccionar puesto</div></div>
        <div style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
          <select
            value={puestoId}
            onChange={(e) => setPuestoId(e.target.value)}
            style={{ flex: 1, padding: '0.5rem 0.8rem', borderRadius: 8, border: '1px solid #dde1e7' }}
          >
            <option value="">— Selecciona un puesto —</option>
            {puestos.filter((p) => p.activo).map((p) => (
              <option key={p.id} value={p.id}>{p.descripcion}</option>
            ))}
          </select>
          <button className="btn btn-primario" onClick={() => buscar(puestoId)} disabled={!puestoId || cargando}>
            {cargando ? 'Buscando...' : 'Buscar candidatos'}
          </button>
        </div>
      </div>

      {/* Resultados */}
      {buscado && !cargando && (
        <div className="tabla-contenedor">
          {candidatos.length === 0 ? (
            <div className="alerta alerta-info">No se encontraron candidatos para este puesto.</div>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>Candidato</th>
                  <th>Correo</th>
                  <th>Teléfono</th>
                  <th>Coincidencia</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {candidatos.map((c) => (
                  <tr key={c.id}>
                    <td>{c.nombre} {c.primerApellido}</td>
                    <td>{c.correo}</td>
                    <td>{c.telefono}</td>
                    <td>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                        <div className="barra-coincidencia" style={{ width: 80 }}>
                          <div className="barra-coincidencia-fill" style={{ width: `${c.coincidencia}%` }} />
                        </div>
                        <span style={{ fontWeight: 700, color: '#c0392b' }}>{c.coincidencia}%</span>
                      </div>
                    </td>
                    <td className="acciones">
                      <Link to={`/empresa/candidatos/${c.id}`} className="btn btn-secundario btn-sm">
                        Ver perfil
                      </Link>
                      {c.tieneCV && (
                        <button
                          className="btn btn-exito btn-sm"
                          onClick={() => handleDescargarCV(c)}
                        >
                          Descargar CV
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}
    </div>
  )
}

export default BuscarCandidatos
