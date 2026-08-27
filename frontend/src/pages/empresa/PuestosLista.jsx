import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getPuestos, desactivarPuesto } from '../../api/empresa'

// Lista de todos los puestos de la empresa (activos e inactivos).
// Permite desactivar puestos activos.
function PuestosLista() {
  const [puestos, setPuestos] = useState([])
  const [cargando, setCargando] = useState(true)
  const [mensaje, setMensaje] = useState('')

  const cargar = () => {
    setCargando(true)
    getPuestos()
      .then((r) => setPuestos(r.data))
      .finally(() => setCargando(false))
  }

  useEffect(() => { cargar() }, [])

  const handleDesactivar = async (id) => {
    if (!confirm('¿Desactivar este puesto?')) return
    try {
      await desactivarPuesto(id)
      setMensaje('Puesto desactivado correctamente.')
      cargar()
    } catch {
      setMensaje('Error al desactivar el puesto.')
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1>Mis <span style={{ color: '#c0392b' }}>Puestos</span></h1>
        <Link to="/empresa/puestos/crear" className="btn btn-primario">+ Nuevo puesto</Link>
      </div>

      {mensaje && <div className="alerta alerta-exito">{mensaje}</div>}
      {cargando && <div className="cargando">Cargando puestos...</div>}

      {!cargando && puestos.length === 0 && (
        <div className="alerta alerta-info">No tienes puestos publicados aún.</div>
      )}

      {!cargando && puestos.length > 0 && (
        <div className="tabla-contenedor">
          <table>
            <thead>
              <tr>
                <th>Descripción</th>
                <th>Salario</th>
                <th>Tipo</th>
                <th>Estado</th>
                <th>Fecha</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {puestos.map((p) => (
                <tr key={p.id}>
                  <td>{p.descripcion}</td>
                  <td>
                    {new Intl.NumberFormat('es-CR', { style: 'currency', currency: 'CRC', minimumFractionDigits: 0 })
                      .format(p.salario)}
                  </td>
                  <td>
                    <span className={p.esPublico ? 'badge-publico' : 'badge-privado'}>
                      {p.esPublico ? 'Público' : 'Privado'}
                    </span>
                  </td>
                  <td>
                    <span className={p.activo ? 'badge-activo' : 'badge-inactivo'}>
                      {p.activo ? 'Activo' : 'Inactivo'}
                    </span>
                  </td>
                  <td>{p.fechaRegistro}</td>
                  <td className="acciones">
                    <Link to={`/empresa/candidatos?puestoId=${p.id}`} className="btn btn-secundario btn-sm">
                      Candidatos
                    </Link>
                    {p.activo && (
                      <button
                        className="btn btn-peligro btn-sm"
                        onClick={() => handleDesactivar(p.id)}
                      >
                        Desactivar
                      </button>
                    )}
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

export default PuestosLista
