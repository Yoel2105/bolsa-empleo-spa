// Componente que renderiza el árbol de características como checkboxes anidados.
// Se usa en BuscarPuestos.jsx, PuestoCrear.jsx y Habilidades.jsx.
//
// Props:
//   nodos: array de CaracteristicaDTO (raíces con sus hijos)
//   seleccionados: Set de ids seleccionados
//   onToggle: función(id) que alterna el estado de selección de un nodo
//   deshabilitados: Set de ids que deben mostrarse deshabilitados (opcional)
function ArbolCaracteristicas({ nodos, seleccionados, onToggle, deshabilitados = new Set() }) {
  if (!nodos || nodos.length === 0) return <p>Sin características disponibles.</p>

  return (
    <ul className="arbol">
      {nodos.map((nodo) => (
        <NodoCaracteristica
          key={nodo.id}
          nodo={nodo}
          seleccionados={seleccionados}
          onToggle={onToggle}
          deshabilitados={deshabilitados}
        />
      ))}
    </ul>
  )
}

// Nodo individual (recursivo: si tiene hijos, los renderiza también)
function NodoCaracteristica({ nodo, seleccionados, onToggle, deshabilitados }) {
  const tieneHijos = nodo.hijos && nodo.hijos.length > 0
  const deshabilitado = deshabilitados.has(nodo.id)

  return (
    <li>
      <label className={tieneHijos ? 'raiz' : ''} style={deshabilitado ? { opacity: 0.5 } : {}}>
        <input
          type="checkbox"
          checked={seleccionados.has(nodo.id) || deshabilitado}
          onChange={() => !deshabilitado && onToggle(nodo.id)}
          disabled={deshabilitado}
        />
        {nodo.nombre}
        {deshabilitado && <span style={{ fontSize: '0.75rem', marginLeft: '0.3rem', color: '#27ae60' }}>✓ registrada</span>}
      </label>

      {/* Renderizar hijos si existen (recursión) */}
      {tieneHijos && (
        <ul className="hijos">
          {nodo.hijos.map((hijo) => (
            <NodoCaracteristica
              key={hijo.id}
              nodo={hijo}
              seleccionados={seleccionados}
              onToggle={onToggle}
              deshabilitados={deshabilitados}
            />
          ))}
        </ul>
      )}
    </li>
  )
}

export default ArbolCaracteristicas
