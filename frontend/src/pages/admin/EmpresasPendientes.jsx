import { useEffect, useState } from 'react'
import { getEmpresasPendientes, aprobarEmpresa } from '../../api/admin'

// Lista de empresas cuyo registro está pendiente de aprobación.
function EmpresasPendientes() {
  const [empresas, setEmpresas] = useState([])
  const [cargando, setCargando] = useState(true)
  const [mensaje, setMensaje] = useState('')

  const cargar = () => {
    setCargando(true)
    getEmpresasPendientes()
      .then((r) => setEmpresas(r.data))
      .finally(() => setCargando(false))
  }

  useEffect(() => { cargar() }, [])

  const handleAprobar = async (id) => {
    try {
      await aprobarEmpresa(id)
      setMensaje('Empresa aprobada correctamente.')
      cargar()
    } catch {
      setMensaje('Error al aprobar la empresa.')
    }
    setTimeout(() => setMensaje(''), 3000)
  }

  return (
    <div>
      <div className="page-header">
        <h1>Empresas <span style={{ color: '#c0392b' }}>Pendientes</span></h1>
      </div>

      {mensaje && <div className="alerta alerta-exito">{mensaje}</div>}
      {cargando && <div className="cargando">Cargando empresas...</div>}

      {!cargando && empresas.length === 0 && (
        <div className="alerta alerta-info">No hay empresas pendientes de aprobación.</div>
      )}

      {!cargando && empresas.length > 0 && (
        <div className="tabla-contenedor">
          <table>
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Correo</th>
                <th>Teléfono</th>
                <th>Localización</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {empresas.map((e) => (
                <tr key={e.id}>
                  <td><strong>{e.nombre}</strong></td>
                  <td>{e.correo}</td>
                  <td>{e.telefono}</td>
                  <td>{e.localizacion}</td>
                  <td className="acciones">
                    <button
                      className="btn btn-exito btn-sm"
                      onClick={() => handleAprobar(e.id)}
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

export default EmpresasPendientes
