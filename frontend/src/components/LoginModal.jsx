import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { login } from '../api/auth'

// Modal de inicio de sesión.
// Se muestra cuando el usuario hace clic en "Iniciar sesión" en la Navbar.
// Al autenticarse con éxito redirige al dashboard del rol correspondiente.
function LoginModal({ onCerrar }) {
  const { loginGuardar } = useAuth()
  const navigate = useNavigate()

  const [form, setForm] = useState({ correo: '', clave: '', rol: 'EMPRESA' })
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value })
    setError('')
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setCargando(true)
    setError('')

    try {
      const res = await login(form)
      loginGuardar(res.data) // guarda token y datos en localStorage

      onCerrar()

      // Redirigir al dashboard según el rol
      const dashboards = {
        ADMIN:    '/admin/dashboard',
        EMPRESA:  '/empresa/dashboard',
        OFERENTE: '/oferente/dashboard',
      }
      navigate(dashboards[res.data.rol] || '/')

    } catch (err) {
      const msg = err.response?.data?.mensaje || 'Error al iniciar sesión'
      setError(msg)
    } finally {
      setCargando(false)
    }
  }

  return (
    <div className="modal-overlay" onClick={onCerrar}>
      {/* Evitar que el click interno cierre el modal */}
      <div className="modal-box" onClick={(e) => e.stopPropagation()}>
        <h2>Iniciar sesión</h2>

        {error && <div className="alerta alerta-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          {/* Tipo de usuario */}
          <div className="form-group">
            <label>Tipo de cuenta</label>
            <select name="rol" value={form.rol} onChange={handleChange}>
              <option value="EMPRESA">Empresa</option>
              <option value="OFERENTE">Oferente</option>
              <option value="ADMIN">Administrador</option>
            </select>
          </div>

          {/* Correo o identificación */}
          <div className="form-group">
            <label>
              {form.rol === 'ADMIN' ? 'Identificación' : 'Correo electrónico'}
            </label>
            <input
              type={form.rol === 'ADMIN' ? 'text' : 'email'}
              name="correo"
              value={form.correo}
              onChange={handleChange}
              placeholder={form.rol === 'ADMIN' ? 'Ej: Bren01' : 'correo@ejemplo.com'}
              required
            />
          </div>

          {/* Clave */}
          <div className="form-group">
            <label>Contraseña</label>
            <input
              type="password"
              name="clave"
              value={form.clave}
              onChange={handleChange}
              placeholder="Tu contraseña"
              required
            />
          </div>

          <div style={{ display: 'flex', gap: '0.7rem', marginTop: '1rem' }}>
            <button type="submit" className="btn btn-primario" disabled={cargando}>
              {cargando ? 'Ingresando...' : 'Ingresar'}
            </button>
            <button type="button" className="btn btn-secundario" onClick={onCerrar}>
              Cancelar
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default LoginModal
