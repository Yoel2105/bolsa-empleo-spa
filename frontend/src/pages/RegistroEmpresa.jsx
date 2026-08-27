import { useState } from 'react'
import { Link } from 'react-router-dom'
import { registrarEmpresa } from '../api/auth'

// Formulario de registro para nuevas empresas.
// Al registrarse, la cuenta queda pendiente de aprobación por el admin.
function RegistroEmpresa() {
  const [form, setForm] = useState({
    nombre: '', localizacion: '', correo: '', telefono: '',
    descripcion: '', clave: '', confirmarClave: '',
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
      const res = await registrarEmpresa(form)
      setExito(res.data.mensaje)
      setForm({ nombre: '', localizacion: '', correo: '', telefono: '', descripcion: '', clave: '', confirmarClave: '' })
    } catch (err) {
      setError(err.response?.data?.mensaje || 'Error al registrar la empresa.')
    } finally {
      setCargando(false)
    }
  }

  return (
    <div style={{ maxWidth: 600, margin: '0 auto' }}>
      <div className="card">
        <div className="card-header">
          <div className="card-title">Registro de Empresa</div>
        </div>

        {error  && <div className="alerta alerta-error">{error}</div>}
        {exito  && <div className="alerta alerta-exito">{exito}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Nombre de la empresa *</label>
            <input name="nombre" value={form.nombre} onChange={handleChange} required placeholder="TechCorp Solutions" />
          </div>
          <div className="form-group">
            <label>Localización *</label>
            <input name="localizacion" value={form.localizacion} onChange={handleChange} required placeholder="San José, Costa Rica" />
          </div>
          <div className="form-group">
            <label>Correo electrónico *</label>
            <input type="email" name="correo" value={form.correo} onChange={handleChange} required placeholder="rh@empresa.com" />
          </div>
          <div className="form-group">
            <label>Teléfono *</label>
            <input name="telefono" value={form.telefono} onChange={handleChange} required placeholder="2222-1111" />
          </div>
          <div className="form-group">
            <label>Descripción (máx. 500 caracteres) *</label>
            <textarea name="descripcion" value={form.descripcion} onChange={handleChange} required rows={3} maxLength={500} placeholder="Descripción de la empresa..." />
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
            {cargando ? 'Registrando...' : 'Registrar empresa'}
          </button>
        </form>

        <p style={{ marginTop: '1rem', fontSize: '0.9rem', color: '#7f8c8d' }}>
          ¿Ya tienes cuenta? <Link to="/" style={{ color: '#c0392b' }}>Inicia sesión</Link>
        </p>
      </div>
    </div>
  )
}

export default RegistroEmpresa
