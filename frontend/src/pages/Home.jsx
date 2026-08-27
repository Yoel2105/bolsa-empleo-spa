import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getPuestosRecientes } from '../api/publico'
import PuestoCard from '../components/PuestoCard'

// Página de inicio — visible para todos (sin login).
// Muestra los 5 puestos públicos activos más recientes.
function Home() {
  const [puestos, setPuestos] = useState([])
  const [cargando, setCargando] = useState(true)
  const [puestoDetalle, setPuestoDetalle] = useState(null) // puesto seleccionado para el modal

  useEffect(() => {
    getPuestosRecientes()
      .then((res) => setPuestos(res.data))
      .catch(() => setPuestos([]))
      .finally(() => setCargando(false))
  }, [])

  return (
    <div>
      {/* ── HERO ── */}
      <div className="hero">
        <h1>Bolsa de Empleo UNA</h1>
        <p>Conectamos empresas con el talento que están buscando.</p>
        <div style={{ display: 'flex', gap: '1rem', justifyContent: 'center', flexWrap: 'wrap' }}>
          <Link to="/buscar" className="btn btn-primario">Buscar Puestos</Link>
          <Link to="/registro/empresa" className="btn" style={{ background: 'rgba(255,255,255,0.15)', color: '#fff' }}>
            Registrar Empresa
          </Link>
          <Link to="/registro/oferente" className="btn" style={{ background: 'rgba(255,255,255,0.15)', color: '#fff' }}>
            Registrar como Oferente
          </Link>
        </div>
      </div>

      {/* ── PUESTOS RECIENTES ── */}
      <div className="page-header">
        <h2 className="seccion-titulo">Puestos publicados recientemente</h2>
        <Link to="/buscar" className="btn btn-secundario btn-sm">Ver todos</Link>
      </div>

      {cargando && <div className="cargando">Cargando puestos...</div>}

      {!cargando && puestos.length === 0 && (
        <div className="alerta alerta-info">No hay puestos públicos disponibles en este momento.</div>
      )}

      {puestos.map((p) => (
        <PuestoCard
          key={p.id}
          puesto={p}
          onVerDetalle={() => setPuestoDetalle(p)}
        />
      ))}

      {/* ── MODAL DE DETALLE ── */}
      {puestoDetalle && (
        <div className="modal-overlay" onClick={() => setPuestoDetalle(null)}>
          <div className="modal-box" style={{ maxWidth: 540 }} onClick={(e) => e.stopPropagation()}>
            <h2>{puestoDetalle.descripcion}</h2>
            <p style={{ color: '#7f8c8d', marginBottom: '0.5rem' }}>{puestoDetalle.empresaNombre}</p>

            <div className="card" style={{ marginBottom: '0.5rem' }}>
              <strong>Salario:</strong>{' '}
              {new Intl.NumberFormat('es-CR', { style: 'currency', currency: 'CRC', minimumFractionDigits: 0 })
                .format(puestoDetalle.salario)}
            </div>

            {puestoDetalle.caracteristicas?.length > 0 && (
              <div>
                <strong>Características requeridas:</strong>
                <div className="tags" style={{ marginTop: '0.5rem' }}>
                  {puestoDetalle.caracteristicas.map((c) => (
                    <span key={c.id} className="tag">
                      {c.caracteristicaNombre} — {['','Básico','Intermedio','Avanzado','Experto'][c.nivel]}
                    </span>
                  ))}
                </div>
              </div>
            )}

            <div style={{ marginTop: '1rem', textAlign: 'right' }}>
              <button className="btn btn-secundario" onClick={() => setPuestoDetalle(null)}>
                Cerrar
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default Home
