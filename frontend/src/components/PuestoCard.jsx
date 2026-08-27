// Tarjeta para mostrar un puesto de trabajo en listas y búsquedas.
// Props:
//   puesto: objeto PuestoDTO del backend
//   coincidencia: número del 0 al 100 (opcional, para oferentes)
//   onVerDetalle: función que se llama al hacer clic en "Ver detalle" (opcional)
function PuestoCard({ puesto, coincidencia, onVerDetalle }) {
  // Formatea el salario como moneda costarricense
  const salarioFormato = new Intl.NumberFormat('es-CR', {
    style: 'currency', currency: 'CRC', minimumFractionDigits: 0,
  }).format(puesto.salario)

  return (
    <div className="puesto-card">
      {/* Encabezado: descripción + badges */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '1rem' }}>
        <h3>{puesto.descripcion}</h3>
        <div style={{ display: 'flex', gap: '0.4rem', flexShrink: 0 }}>
          <span className={puesto.esPublico ? 'badge-publico' : 'badge-privado'}>
            {puesto.esPublico ? 'Público' : 'Privado'}
          </span>
          <span className={puesto.activo ? 'badge-activo' : 'badge-inactivo'}>
            {puesto.activo ? 'Activo' : 'Inactivo'}
          </span>
        </div>
      </div>

      {/* Empresa y salario */}
      <div className="empresa-nombre">{puesto.empresaNombre}</div>
      <div className="salario">{salarioFormato}</div>

      {/* Características requeridas */}
      {puesto.caracteristicas && puesto.caracteristicas.length > 0 && (
        <div className="tags">co
          {puesto.caracteristicas.map((c) => (
            <span key={c.id} className="tag">
              {c.caracteristicaNombre} — {c.nivelTexto || nivelTexto(c.nivel)}
            </span>
          ))}
        </div>
      )}

      {/* Barra de coincidencia (solo para oferentes) */}
      {coincidencia !== undefined && (
        <div style={{ marginTop: '0.8rem' }}>
          <div style={{ fontSize: '0.82rem', color: '#7f8c8d', marginBottom: '0.2rem' }}>
            Coincidencia: <strong>{coincidencia}%</strong>
          </div>
          <div className="barra-coincidencia">
            <div className="barra-coincidencia-fill" style={{ width: `${coincidencia}%` }} />
          </div>
        </div>
      )}

      {/* Fecha y botón */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '0.8rem' }}>
        <span style={{ fontSize: '0.8rem', color: '#95a5a6' }}>
          Publicado: {puesto.fechaRegistro}
        </span>
        {onVerDetalle && (
          <button className="btn btn-primario btn-sm" onClick={() => onVerDetalle(puesto)}>
            Ver detalle
          </button>
        )}
      </div>
    </div>
  )
}

// Convierte número de nivel a texto descriptivo
function nivelTexto(nivel) {
  return ['', 'Básico', 'Intermedio', 'Avanzado', 'Experto'][nivel] || ''
}

export default PuestoCard
