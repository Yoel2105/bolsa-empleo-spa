import { useEffect, useState } from 'react'
import { getCaracteristicas, crearCaracteristica, eliminarCaracteristica } from '../../api/admin'

// Gestión del árbol de características: crear (con padre opcional) y eliminar.
function Caracteristicas() {
  const [caracteristicas, setCaracteristicas] = useState([])
  const [form, setForm] = useState({ nombre: '', padreId: '' })
  const [mensaje, setMensaje] = useState('')
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(true)

  const cargar = () => {
    setCargando(true)
    getCaracteristicas()
      .then((r) => setCaracteristicas(r.data))
      .finally(() => setCargando(false))
  }

  useEffect(() => { cargar() }, [])

  const handleCrear = async (e) => {
    e.preventDefault()
    setError('')
    try {
      await crearCaracteristica({
        nombre: form.nombre,
        padreId: form.padreId ? Number(form.padreId) : null,
      })
      setMensaje('Característica creada correctamente.')
      setForm({ nombre: '', padreId: '' })
      cargar()
    } catch (err) {
      setError(err.response?.data?.mensaje || 'Error al crear la característica.')
    }
    setTimeout(() => setMensaje(''), 3000)
  }

  const handleEliminar = async (id) => {
    if (!confirm('¿Eliminar esta característica? También se eliminarán sus sub-categorías.')) return
    try {
      await eliminarCaracteristica(id)
      setMensaje('Característica eliminada.')
      cargar()
    } catch (err) {
      setError(err.response?.data?.mensaje || 'No se pudo eliminar. Puede tener habilidades asociadas.')
    }
    setTimeout(() => setMensaje(''), 4000)
  }

  // Aplanar el árbol para el selector de padre
  const aplanar = (nodos, nivel = 0) => {
    const resultado = []
    for (const n of nodos) {
      resultado.push({ id: n.id, nombre: '  '.repeat(nivel) + n.nombre })
      if (n.hijos?.length) resultado.push(...aplanar(n.hijos, nivel + 1))
    }
    return resultado
  }

  const planas = aplanar(caracteristicas)

  // Renderiza el árbol recursivamente
  const renderArbol = (nodos, nivel = 0) =>
    nodos.map((n) => (
      <div key={n.id}>
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.5rem',
            paddingLeft: `${nivel * 1.2}rem`,
            paddingTop: '0.3rem',
            paddingBottom: '0.3rem',
            borderBottom: '1px solid #f0f0f0',
          }}
        >
          <span style={{ flex: 1, fontSize: nivel === 0 ? '1rem' : '0.9rem', fontWeight: nivel === 0 ? 600 : 400 }}>
            {nivel > 0 && <span style={{ color: '#bbb', marginRight: '0.3rem' }}>└</span>}
            {n.nombre}
          </span>
          <button className="btn btn-peligro btn-sm" onClick={() => handleEliminar(n.id)}>
            Eliminar
          </button>
        </div>
        {n.hijos?.length > 0 && renderArbol(n.hijos, nivel + 1)}
      </div>
    ))

  return (
    <div>
      <div className="page-header">
        <h1>Gestión de <span style={{ color: '#c0392b' }}>Características</span></h1>
      </div>

      {mensaje && <div className="alerta alerta-exito">{mensaje}</div>}
      {error   && <div className="alerta alerta-error">{error}</div>}

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem' }}>
        {/* ── ÁRBOL ACTUAL ── */}
        <div className="card">
          <div className="card-header"><div className="card-title">Árbol de características</div></div>
          {cargando && <div className="cargando">Cargando...</div>}
          {!cargando && caracteristicas.length === 0 && (
            <p style={{ color: '#7f8c8d' }}>No hay características registradas.</p>
          )}
          {!cargando && caracteristicas.length > 0 && renderArbol(caracteristicas)}
        </div>

        {/* ── FORMULARIO ── */}
        <div className="card">
          <div className="card-header"><div className="card-title">Nueva característica</div></div>
          <form onSubmit={handleCrear}>
            <div className="form-group">
              <label>Nombre *</label>
              <input
                type="text"
                value={form.nombre}
                onChange={(e) => setForm({ ...form, nombre: e.target.value })}
                required maxLength={100}
                placeholder="Ej: Programación, Java, Nivel A2..."
              />
            </div>
            <div className="form-group">
              <label>Categoría padre (opcional)</label>
              <select
                value={form.padreId}
                onChange={(e) => setForm({ ...form, padreId: e.target.value })}
              >
                <option value="">— Sin padre (categoría raíz) —</option>
                {planas.map((c) => (
                  <option key={c.id} value={c.id}>{c.nombre}</option>
                ))}
              </select>
            </div>
            <button type="submit" className="btn btn-primario">Crear característica</button>
          </form>
        </div>
      </div>
    </div>
  )
}

export default Caracteristicas
