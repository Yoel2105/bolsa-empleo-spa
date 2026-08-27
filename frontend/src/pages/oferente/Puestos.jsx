import { useEffect, useState } from 'react'
import { getPuestosCoincidentes } from '../../api/oferente'

// Muestra todos los puestos activos con el % de coincidencia del oferente logueado.
function OferentePuestos() {
  const [puestos, setPuestos] = useState([])
  const [cargando, setCargando] = useState(true)
  const [filtro, setFiltro] = useState('')

  useEffect(() => {
    getPuestosCoincidentes()
      .then((r) => setPuestos(r.data))
      .finally(() => setCargando(false))
  }, [])

  const ordenados = [...puestos].sort((a, b) => b.coincidencia - a.coincidencia)
  const filtrados = ordenados.filter((p) =>
    p.descripcion.toLowerCase().includes(filtro.toLowerCase())
  )

  return (
    <div>
      <div className="page-header">
        <h1>Puestos <span style={{ color: '#c0392b' }}>Disponibles</span></h1>
      </div>

      <div className="card">
        <div className="card-header"><div className="card-title">Filtrar</div></div>
        <input
          type="text"
          placeholder="Buscar por descripción..."
          value={filtro}
          onChange={(e) => setFiltro(e.target.value)}
          style={{ width: '100%', padding: '0.5rem 0.8rem', borderRadius: 8, border: '1px solid #dde1e7' }}
        />
      </div>

      {cargando && <div className="cargando">Cargando puestos...</div>}

      {!cargando && filtrados.length === 0 && (
        <div className="alerta alerta-info">
          {filtro ? 'No hay puestos que coincidan con la búsqueda.' : 'No hay puestos disponibles.'}
        </div>
      )}

      {!cargando && filtrados.length > 0 && (
        <div className="tabla-contenedor">
          <table>
            <thead>
              <tr>
                <th>Puesto</th>
                <th>Salario</th>
                <th>Tipo</th>
                <th>Coincidencia</th>
              </tr>
            </thead>
            <tbody>
              {filtrados.map((p) => (
                <tr key={p.id}>
                  <td>{p.descripcion}</td>
                  <td>
                    {new Intl.NumberFormat('es-CR', {
                      style: 'currency',
                      currency: 'CRC',
                      minimumFractionDigits: 0,
                    }).format(p.salario)}
                  </td>
                  <td>
                    <span className={p.esPublico ? 'badge-publico' : 'badge-privado'}>
                      {p.esPublico ? 'Público' : 'Privado'}
                    </span>
                  </td>
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                      <div className="barra-coincidencia" style={{ width: 100 }}>
                        <div className="barra-coincidencia-fill" style={{ width: `${p.coincidencia}%` }} />
                      </div>
                      <span style={{ fontWeight: 700, color: '#c0392b', minWidth: '3rem' }}>
                        {p.coincidencia}%
                      </span>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}

export default OferentePuestos
