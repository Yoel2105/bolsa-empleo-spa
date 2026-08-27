import { useState } from 'react'
import { Link } from 'react-router-dom'
import { registrarOferente } from '../api/auth'

// Formulario de registro para nuevos oferentes de empleo.
// La cuenta queda pendiente de aprobación por el admin.
function RegistroOferente() {
  const [form, setForm] = useState({
    identificacion: '', nombre: '', primerApellido: '', nacionalidad: '',
    telefono: '', correo: '', lugarResidencia: '', clave: '', confirmarClave: '',
  })
  const [error, setError] = useState('')
  const [exito, setExito] = useState('')
  const [cargando, setCargando] = useState(false)

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value })
    setError('')
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (form.clave !== form.confirmarClave) {
      setError('Las contraseñas no coinciden.')
      return
    }
    setCargando(true)
    try {
      const res = await registrarOferente(form)
      setExito(res.data.mensaje)
      setForm({ identificacion: '', nombre: '', primerApellido: '', nacionalidad: '', telefono: '', correo: '', lugarResidencia: '', clave: '', confirmarClave: '' })
    } catch (err) {
      setError(err.response?.data?.mensaje || 'Error al registrar el oferente.')
    } finally {
      setCargando(false)
    }
  }

  return (
    <div style={{ maxWidth: 600, margin: '0 auto' }}>
      <div className="card">
        <div className="card-header">
          <div className="card-title">Registro de Oferente</div>
        </div>

        {error && <div className="alerta alerta-error">{error}</div>}
        {exito && <div className="alerta alerta-exito">{exito}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Identificación *</label>
            <input name="identificacion" value={form.identificacion} onChange={handleChange} required placeholder="101110001" />
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0 1rem' }}>
            <div className="form-group">
              <label>Nombre *</label>
              <input name="nombre" value={form.nombre} onChange={handleChange} required placeholder="Carlos" />
            </div>
            <div className="form-group">
              <label>Primer apellido *</label>
              <input name="primerApellido" value={form.primerApellido} onChange={handleChange} required placeholder="Jiménez" />
            </div>
          </div>
          <div className="form-group">
            <label>Nacionalidad *</label>
            <input name="nacionalidad" value={form.nacionalidad} onChange={handleChange} required placeholder="Costarricense" />
          </div>
          <div className="form-group">
            <label>Teléfono *</label>
            <input name="telefono" value={form.telefono} onChange={handleChange} required placeholder="8801-1111" />
          </div>
          <div className="form-group">
            <label>Correo electrónico *</label>
            <input type="email" name="correo" value={form.correo} onChange={handleChange} required placeholder="correo@gmail.com" />
          </div>
          <div className="form-group">
            <label>Lugar de residencia *</label>
            <input name="lugarResidencia" value={form.lugarResidencia} onChange={handleChange} required placeholder="San José" />
          </div>
          <div className="form-group">
            <label>Contraseña *</label>
            <input type="password" name="clave" value={form.clave} onChange={handleChange} required minLength={6} />
          </div>
          <div className="form-group">
            <label>Confirmar contraseña *</label>
            <input type="password" name="confirmarClave" value={form.confirmarClave} onChange={handleChange} required />
          </div>

          <button type="submit" className="btn btn-primario" disabled={cargando}>
            {cargando ? 'Registrando...' : 'Registrarme'}
          </button>
        </form>

        <p style={{ marginTop: '1rem', fontSize: '0.9rem', color: '#7f8c8d' }}>
          ¿Ya tienes cuenta? <Link to="/" style={{ color: '#c0392b' }}>Inicia sesión</Link>
        </p>
      </div>
    </div>
  )
}

export default RegistroOferente
