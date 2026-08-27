import { useEffect, useState } from 'react'
import { getHabilidades, agregarHabilidad, actualizarHabilidad, eliminarHabilidad } from '../../api/oferente'
import { getArbolCaracteristicas } from '../../api/publico'
import ArbolCaracteristicas from '../../components/ArbolCaracteristicas'

const NIVELES = ['', 'Básico', 'Intermedio', 'Avanzado', 'Experto']

// Gestión de habilidades del oferente: agregar (con árbol de características), editar nivel, eliminar.
function Habilidades() {
  const [habilidades, setHabilidades] = useState([])
  const [arbol, setArbol] = useState([])
  const [seleccionados, setSeleccionados] = useState(new Set())
  const [nivelNuevo, setNivelNuevo] = useState(1)
  const [editando, setEditando] = useState(null) // { id, nivel }
  const [mensaje, setMensaje] = useState('')
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(true)

  const cargar = () => {
    setCargando(true)
    getHabilidades()
      .then((r) => setHabilidades(r.data))
      .finally(() => setCargando(false))
  }

  useEffect(() => {
    cargar()
    getArbolCaracteristicas().then((r) => setArbol(r.data)).catch(() => {})
  }, [])

  // IDs de características que el oferente ya tiene registradas
  const idsRegistrados = new Set(habilidades.map((h) => h.caracteristicaId))

  const toggleCaracteristica = (id) => {
    if (idsRegistrados.has(id)) return // ya registrada
    setSeleccionados((prev) => {
      const nuevo = new Set(prev)
      nuevo.has(id) ? nuevo.delete(id) : nuevo.add(id)
      return nuevo
    })
  }

  const handleAgregar = async () => {
    if (seleccionados.size === 0) return
    setError('')
    try {
      for (const id of seleccionados) {
        await agregarHabilidad({ caracteristicaId: id, nivel: nivelNuevo })
      }
      setMensaje('Habilidades agregadas correctamente.')
      setSeleccionados(new Set())
      setNivelNuevo(1)
      cargar()
    } catch (err) {
      setError(err.response?.data?.mensaje || 'Error al agregar habilidades.')
    }
    setTimeout(() => setMensaje(''), 3000)
  }

  const handleActualizar = async (id) => {
    if (!editando) return
    try {
      await actualizarHabilidad(id, editando.nivel)
      setMensaje('Habilidad actualizada.')
      setEditando(null)
      cargar()
    } catch {
      setError('Error al actualizar la habilidad.')
    }
    setTimeout(() => setMensaje(''), 3000)
  }

  const handleEliminar = async (id) => {
    if (!confirm('¿Eliminar esta habilidad?')) return
    try {
      await eliminarHabilidad(id)
      setMensaje('Habilidad eliminada.')
      cargar()
    } catch {
      setError('Error al eliminar la habilidad.')
    }
    setTimeout(() => setMensaje(''), 3000)
  }

  return (
    <div>
      <div className="page-header">
        <h1>Mis <span style={{ color: '#c0392b' }}>Habilidades</span></h1>
      </div>

      {mensaje && <div className="alerta alerta-exito">{mensaje}</div>}
      {error   && <div className="alerta alerta-error">{error}</div>}

      {/* ── HABILIDADES ACTUALES ── */}
      <div className="card">
        <div className="card-header"><div className="card-title">Habilidades registradas</div></div>
        {cargando && <div className="cargando">Cargando...</div>}
        {!cargando && habilidades.length === 0 && (
          <p style={{ color: '#7f8c8d' }}>No tienes habilidades registradas todavía.</p>
        )}
        {!cargando && habilidades.length > 0 && (
          <div className="tabla-contenedor">
            <table>
              <thead>
                <tr>
                  <th>Característica</th>
                  <th>Nivel</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {habilidades.map((h) => (
                  <tr key={h.id}>
                    <td>{h.caracteristicaNombre}</td>
                    <td>
                      {editando?.id === h.id ? (
                        <select
                          value={editando.nivel}
                          onChange={(e) => setEditando({ ...editando, nivel: Number(e.target.value) })}
                          style={{ width: 140 }}
                        >
                          {NIVELES.slice(1).map((n, i) => (
                            <option key={i + 1} value={i + 1}>{n}</option>
                          ))}
                        </select>
                      ) : (
                        <span className="tag">{NIVELES[h.nivel]}</span>
                      )}
                    </td>
                    <td className="acciones">
                      {editando?.id === h.id ? (
                        <>
                          <button className="btn btn-exito btn-sm" onClick={() => handleActualizar(h.id)}>
                            Guardar
                          </button>
                          <button className="btn btn-secundario btn-sm" onClick={() => setEditando(null)}>
                            Cancelar
                          </button>
                        </>
                      ) : (
                        <>
                          <button
                            className="btn btn-secundario btn-sm"
                            onClick={() => setEditando({ id: h.id, nivel: h.nivel })}
                          >
                            Editar nivel
                          </button>
                          <button className="btn btn-peligro btn-sm" onClick={() => handleEliminar(h.id)}>
                            Eliminar
                          </button>
                        </>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* ── AGREGAR HABILIDADES ── */}
      <div style={{ display: 'grid', gridTemplateColumns: '280px 1fr', gap: '1.5rem' }}>
        <div className="card">
          <div className="card-header"><div className="card-title">Agregar habilidades</div></div>
          <p style={{ fontSize: '0.85rem', color: '#7f8c8d', marginBottom: '0.5rem' }}>
            Las características ya registradas aparecen deshabilitadas.
          </p>
          <ArbolCaracteristicas
            nodos={arbol}
            seleccionados={seleccionados}
            onToggle={toggleCaracteristica}
            deshabilitados={idsRegistrados}
          />
        </div>

        <div className="card">
          <div className="card-header"><div className="card-title">Nivel para las nuevas habilidades</div></div>
          {seleccionados.size === 0 ? (
            <p style={{ color: '#7f8c8d' }}>Selecciona características del panel izquierdo.</p>
          ) : (
            <>
              <div className="form-group">
                <label>Nivel a asignar</label>
                <select
                  value={nivelNuevo}
                  onChange={(e) => setNivelNuevo(Number(e.target.value))}
                  style={{ width: 180 }}
                >
                  {NIVELES.slice(1).map((n, i) => (
                    <option key={i + 1} value={i + 1}>{n}</option>
                  ))}
                </select>
              </div>
              <p style={{ color: '#7f8c8d', marginBottom: '0.8rem' }}>
                Se agregarán {seleccionados.size} habilidad(es) con nivel <strong>{NIVELES[nivelNuevo]}</strong>.
              </p>
              <button className="btn btn-primario" onClick={handleAgregar}>
                Agregar habilidades
              </button>
            </>
          )}
        </div>
      </div>
    </div>
  )
}

export default Habilidades
