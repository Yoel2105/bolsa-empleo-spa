import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { getCandidato, descargarCV } from '../../api/empresa'

const NIVELES = ['', 'Básico', 'Intermedio', 'Avanzado', 'Experto']

// Perfil detallado de un candidato (oferente aprobado).
function CandidatoDetalle() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [candidato, setCandidato] = useState(null)
  const [cargando, setCargando] = useState(true)

  useEffect(() => {
    getCandidato(id)
      .then((r) => setCandidato(r.data))
      .catch(() => navigate('/empresa/candidatos'))
      .finally(() => setCargando(false))
  }, [id])

  const handleDescargarCV = async () => {
    try {
      const res = await descargarCV(candidato.id)
      const url = URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }))
      const a = document.createElement('a')
      a.href = url
      a.download = `CV_${candidato.nombre}_${candidato.primerApellido}.pdf`
      a.click()
      URL.revokeObjectURL(url)
    } catch {
      alert('No se pudo descargar el CV.')
    }
  }

  if (cargando) return <div className="cargando">Cargando perfil...</div>
  if (!candidato) return null

  const iniciales = `${candidato.nombre?.[0] ?? '?'}${candidato.primerApellido?.[0] ?? '?'}`

  return (
    <div>
      <div className="page-header">
        <h1>Perfil del <span style={{ color: '#c0392b' }}>Candidato</span></h1>
        <button className="btn btn-secundario" onClick={() => navigate(-1)}>← Volver</button>
      </div>

      <div className="card">
        <div className="candidato-header">
          <div className="avatar">{iniciales}</div>
          <div>
            <h2>{candidato.nombre} {candidato.primerApellido}</h2>
            <p style={{ color: '#7f8c8d' }}>{candidato.nacionalidad} · {candidato.lugarResidencia}</p>
          </div>
        </div>

        <table style={{ marginBottom: '1rem' }}>
          <tbody>
            <tr><td><strong>Correo</strong></td><td>{candidato.correo}</td></tr>
            <tr><td><strong>Teléfono</strong></td><td>{candidato.telefono}</td></tr>
            <tr><td><strong>Residencia</strong></td><td>{candidato.lugarResidencia}</td></tr>
          </tbody>
        </table>

        {candidato.tieneCV && (
          <button className="btn btn-exito" onClick={handleDescargarCV}>
            Descargar CV (PDF)
          </button>
        )}
      </div>

      {/* Habilidades */}
      <div className="card">
        <div className="card-header"><div className="card-title">Habilidades</div></div>
        {candidato.habilidades && candidato.habilidades.length > 0 ? (
          <div className="tags">
            {candidato.habilidades.map((h) => (
              <span key={h.id} className="tag">
                {h.caracteristicaNombre} — {NIVELES[h.nivel]}
              </span>
            ))}
          </div>
        ) : (
          <p style={{ color: '#7f8c8d' }}>Este candidato no tiene habilidades registradas.</p>
        )}
      </div>
    </div>
  )
}

export default CandidatoDetalle
