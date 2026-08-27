import { useEffect, useRef, useState } from 'react'
import { getPerfil, subirCV } from '../../api/oferente'

// Permite al oferente subir o reemplazar su CV en formato PDF (máx. 5 MB).
function SubirCV() {
  const [perfil, setPerfil] = useState(null)
  const [archivo, setArchivo] = useState(null)
  const [mensaje, setMensaje] = useState('')
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)
  const inputRef = useRef()

  useEffect(() => {
    getPerfil().then((r) => setPerfil(r.data)).catch(() => {})
  }, [])

  const handleArchivo = (e) => {
    const f = e.target.files[0]
    if (!f) return
    if (f.type !== 'application/pdf') {
      setError('Solo se admiten archivos PDF.')
      setArchivo(null)
      return
    }
    if (f.size > 5 * 1024 * 1024) {
      setError('El archivo no puede superar los 5 MB.')
      setArchivo(null)
      return
    }
    setError('')
    setArchivo(f)
  }

  const handleSubir = async () => {
    if (!archivo) return
    setCargando(true)
    setError('')
    setMensaje('')
    try {
      const fd = new FormData()
      fd.append('archivo', archivo)
      await subirCV(fd)
      setMensaje('CV subido correctamente.')
      setArchivo(null)
      if (inputRef.current) inputRef.current.value = ''
      getPerfil().then((r) => setPerfil(r.data)).catch(() => {})
    } catch (err) {
      setError(err.response?.data?.mensaje || 'Error al subir el CV.')
    } finally {
      setCargando(false)
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1>Mi <span style={{ color: '#c0392b' }}>Currículum</span></h1>
      </div>

      {mensaje && <div className="alerta alerta-exito">{mensaje}</div>}
      {error   && <div className="alerta alerta-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <div className="card-title">
            {perfil?.tieneCV ? 'Reemplazar CV' : 'Subir CV'}
          </div>
        </div>

        {perfil?.tieneCV && (
          <div className="alerta alerta-info" style={{ marginBottom: '1rem' }}>
            Ya tienes un CV cargado. Al subir uno nuevo se reemplazará el anterior.
          </div>
        )}

        <div className="form-group">
          <label>Archivo PDF (máx. 5 MB)</label>
          <input
            ref={inputRef}
            type="file"
            accept="application/pdf"
            onChange={handleArchivo}
            style={{ display: 'block', marginTop: '0.4rem' }}
          />
        </div>

        {archivo && (
          <p style={{ color: '#2ecc71', marginBottom: '0.8rem' }}>
            Archivo seleccionado: <strong>{archivo.name}</strong> ({(archivo.size / 1024).toFixed(0)} KB)
          </p>
        )}

        <div style={{ display: 'flex', gap: '0.8rem' }}>
          <button
            className="btn btn-primario"
            onClick={handleSubir}
            disabled={!archivo || cargando}
          >
            {cargando ? 'Subiendo...' : 'Subir CV'}
          </button>
        </div>
      </div>

      <div className="card">
        <div className="card-header"><div className="card-title">Información</div></div>
        <ul style={{ paddingLeft: '1.5rem', color: '#7f8c8d', lineHeight: 1.8 }}>
          <li>Solo se aceptan archivos en formato <strong>PDF</strong>.</li>
          <li>El tamaño máximo es de <strong>5 MB</strong>.</li>
          <li>Las empresas podrán descargar tu CV desde el listado de candidatos.</li>
          <li>Puedes actualizar tu CV en cualquier momento; el anterior será reemplazado.</li>
        </ul>
      </div>
    </div>
  )
}

export default SubirCV
