import { useEffect, useState } from 'react'
import { getOferentesPendientes, aprobarOferente } from '../../api/admin'

// Lista de oferentes cuyo registro está pendiente de aprobación.
function OferentesPendientes() {
  const [oferentes, setOferentes] = useState([])
  const [cargando, setCargando] = useState(true)
  const [mensaje, setMensaje] = useState('')

  const cargar = () => {
    setCargando(true)
    getOferentesPendientes()
      .then((r) => setOferentes(r.data))
      .finally(() => setCargando(false))
  }

  useEffect(() => { cargar() }, [])

  const handleAprobar = async (id) => {
    try {
      await aprobarOferente(id)
      setMensaje('Oferente aprobado correctamente.')
      cargar()
    } catch {
      setMensaje('Error al aprobar el oferente.')
    }
    setTimeout(() => setMensaje(''), 3000)
  }

  return (
    <div>
      <div className="page-header">
        <h1>Oferentes <span style={{ color: '#c0392b' }}>Pendientes</span></h1>
      </div>

      {mensaje && <div className="alerta alerta-exito">{mensaje}</div>}
      {cargando && <div className="cargando">Cargando oferentes...</div>}

      {!cargando && oferentes.length === 0 && (
        <div className="alerta alerta-info">No hay oferentes pendientes de aprobación.</div>
      )}

      {!cargando && oferentes.length > 0 && (
        <div className="tabla-contenedor">
          <table>
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Correo</th>
                <th>Teléfono</th>
                <th>Residencia</th>
                <th>Nacionalidad</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {oferentes.map((o) => (
                <tr key={o.id}>
                  <td><strong>{o.nombre} {o.primerApellido}</strong></td>
                  <td>{o.correo}</td>
                  <td>{o.telefono}</td>
                  <td>{o.lugarResidencia}</td>
                  <td>{o.nacionalidad}</td>
                  <td className="acciones">
                    <button
                      className="btn btn-exito btn-sm"
                      onClick={() => handleAprobar(o.id)}
                    >
                      Aprobar
                    </button>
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

export default OferentesPendientes
