import { useEffect, useState } from 'react'
import { getArbolCaracteristicas, buscarPuestos } from '../api/publico'
import ArbolCaracteristicas from '../components/ArbolCaracteristicas'
import PuestoCard from '../components/PuestoCard'

// Página de búsqueda de puestos públicos por características.
// Layout de dos columnas: árbol de filtros a la izquierda, resultados a la derecha.
function BuscarPuestos() {
  const [arbol, setArbol] = useState([])
  const [seleccionados, setSeleccionados] = useState(new Set())
  const [resultados, setResultados] = useState([])
  const [cargando, setCargando] = useState(false)
  const [buscado, setBuscado] = useState(false)

  // Cargar el árbol de características al montar
  useEffect(() => {
    getArbolCaracteristicas()
      .then((res) => setArbol(res.data))
      .catch(() => setArbol([]))
  }, [])

  // Alterna la selección de una característica en el árbol
  const toggleCaracteristica = (id) => {
    setSeleccionados((prev) => {
      const nuevo = new Set(prev)
      if (nuevo.has(id)) nuevo.delete(id)
      else nuevo.add(id)
      return nuevo
    })
  }

  // Ejecuta la búsqueda con las características seleccionadas
  const buscar = async () => {
    setCargando(true)
    setBuscado(true)
    try {
      const ids = Array.from(seleccionados)
      const res = await buscarPuestos(ids)
      setResultados(res.data)
    } catch {
      setResultados([])
    } finally {
      setCargando(false)
    }
  }

  const limpiar = () => {
    setSeleccionados(new Set())
    setResultados([])
    setBuscado(false)
  }

  return (
    <div>
      <div className="page-header">
        <h1>Buscar <span style={{ color: '#c0392b' }}>Puestos</span></h1>
      </div>

      <div className="busqueda-layout">
        {/* ── PANEL DE FILTROS ── */}
        <div className="card">
          <div className="card-header">
            <div className="card-title">Filtrar por habilidades</div>
          </div>
          <ArbolCaracteristicas
            nodos={arbol}
            seleccionados={seleccionados}
            onToggle={toggleCaracteristica}
          />
          <div style={{ marginTop: '1rem', display: 'flex', gap: '0.5rem' }}>
            <button className="btn btn-primario" onClick={buscar} disabled={cargando}>
              {cargando ? 'Buscando...' : 'Buscar'}
            </button>
            <button className="btn btn-secundario" onClick={limpiar}>
              Limpiar
            </button>
          </div>
          {seleccionados.size > 0 && (
            <p style={{ fontSize: '0.82rem', color: '#7f8c8d', marginTop: '0.5rem' }}>
              {seleccionados.size} habilidad(es) seleccionada(s)
            </p>
          )}
        </div>

        {/* ── RESULTADOS ── */}
        <div>
          {!buscado && (
            <div className="alerta alerta-info">
              Selecciona habilidades del panel izquierdo y haz clic en <strong>Buscar</strong>.
            </div>
          )}

          {buscado && !cargando && resultados.length === 0 && (
            <div className="alerta alerta-info">
              No se encontraron puestos con las características seleccionadas.
            </div>
          )}

          {resultados.map((p) => (
            <PuestoCard key={p.id} puesto={p} />
          ))}
        </div>
      </div>
    </div>
  )
}

export default BuscarPuestos
