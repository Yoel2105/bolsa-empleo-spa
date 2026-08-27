import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { crearPuesto } from '../../api/empresa'
import { getArbolCaracteristicas } from '../../api/publico'
import ArbolCaracteristicas from '../../components/ArbolCaracteristicas'

const NIVELES = ['', 'Básico', 'Intermedio', 'Avanzado', 'Experto']

// Formulario para crear un nuevo puesto.
// Incluye selector de características con nivel mínimo requerido.
function PuestoCrear() {
  const navigate = useNavigate()
  const [form, setForm] = useState({ descripcion: '', salario: '', esPublico: true })
  const [arbol, setArbol] = useState([])
  const [seleccionados, setSeleccionados] = useState(new Set())
  const [niveles, setNiveles] = useState({}) // { caracteristicaId: nivel }
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  useEffect(() => {
    getArbolCaracteristicas().then((r) => setArbol(r.data)).catch(() => {})
  }, [])

  const toggleCaracteristica = (id) => {
    setSeleccionados((prev) => {
      const nuevo = new Set(prev)
      if (nuevo.has(id)) {
        nuevo.delete(id)
        const n = { ...niveles }
        delete n[id]
        setNiveles(n)
      } else {
        nuevo.add(id)
        setNiveles((n) => ({ ...n, [id]: 1 })) // nivel por defecto: Básico
      }
      return nuevo
    })
  }

  const handleNivel = (id, nivel) => {
    setNiveles((prev) => ({ ...prev, [id]: Number(nivel) }))
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setCargando(true)
    setError('')
    try {
      const caracteristicas = Array.from(seleccionados).map((id) => ({
        caracteristicaId: id,
        nivel: niveles[id] || 1,
      }))
      await crearPuesto({
        descripcion: form.descripcion,
        salario: Number(form.salario),
        esPublico: form.esPublico,
        caracteristicas,
      })
      navigate('/empresa/puestos')
    } catch (err) {
      setError(err.response?.data?.mensaje || 'Error al crear el puesto.')
    } finally {
      setCargando(false)
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1>Publicar <span style={{ color: '#c0392b' }}>Puesto</span></h1>
      </div>

      {error && <div className="alerta alerta-error">{error}</div>}

      <form onSubmit={handleSubmit}>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0 1.5rem' }}>
          {/* ── DATOS DEL PUESTO ── */}
          <div className="card" style={{ gridColumn: '1 / -1' }}>
            <div className="card-header"><div className="card-title">Datos del puesto</div></div>
            <div className="form-group">
              <label>Descripción *</label>
              <textarea
                value={form.descripcion}
                onChange={(e) => setForm({ ...form, descripcion: e.target.value })}
                required maxLength={500} rows={3}
                placeholder="Descripción del puesto..."
              />
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0 1rem' }}>
              <div className="form-group">
                <label>Salario (₡) *</label>
                <input
                  type="number" min="0" step="1000"
                  value={form.salario}
                  onChange={(e) => setForm({ ...form, salario: e.target.value })}
                  required placeholder="1500000"
                />
              </div>
              <div className="form-group">
                <label>Visibilidad</label>
                <select value={form.esPublico} onChange={(e) => setForm({ ...form, esPublico: e.target.value === 'true' })}>
                  <option value="true">Público (visible sin login)</option>
                  <option value="false">Privado (solo oferentes)</option>
                </select>
              </div>
            </div>
          </div>
        </div>

        {/* ── CARACTERÍSTICAS ── */}
        <div style={{ display: 'grid', gridTemplateColumns: '280px 1fr', gap: '1.5rem', marginTop: '0' }}>
          <div className="card">
            <div className="card-header"><div className="card-title">Características requeridas</div></div>
            <ArbolCaracteristicas nodos={arbol} seleccionados={seleccionados} onToggle={toggleCaracteristica} />
          </div>

          <div className="card">
            <div className="card-header"><div className="card-title">Nivel mínimo requerido</div></div>
            {seleccionados.size === 0 ? (
              <p style={{ color: '#7f8c8d' }}>Selecciona características del panel izquierdo.</p>
            ) : (
              Array.from(seleccionados).map((id) => {
                // Buscar el nombre de la característica en el árbol
                const nombre = buscarNombre(arbol, id)
                return (
                  <div key={id} className="form-group" style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                    <span style={{ flex: 1 }}>{nombre}</span>
                    <select
                      value={niveles[id] || 1}
                      onChange={(e) => handleNivel(id, e.target.value)}
                      style={{ width: 140 }}
                    >
                      {NIVELES.slice(1).map((n, i) => (
                        <option key={i+1} value={i+1}>{n}</option>
                      ))}
                    </select>
                  </div>
                )
              })
            )}
          </div>
        </div>

        <div style={{ marginTop: '1rem', display: 'flex', gap: '0.8rem' }}>
          <button type="submit" className="btn btn-primario" disabled={cargando}>
            {cargando ? 'Publicando...' : 'Publicar puesto'}
          </button>
          <button type="button" className="btn btn-secundario" onClick={() => navigate('/empresa/puestos')}>
            Cancelar
          </button>
        </div>
      </form>
    </div>
  )
}

// Busca el nombre de una característica por su id en el árbol
function buscarNombre(nodos, id) {
  for (const n of nodos) {
    if (n.id === id) return n.nombre
    if (n.hijos) {
      const encontrado = buscarNombre(n.hijos, id)
      if (encontrado) return encontrado
    }
  }
  return `Característica ${id}`
}

export default PuestoCrear
