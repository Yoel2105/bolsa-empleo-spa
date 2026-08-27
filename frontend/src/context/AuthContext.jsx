import { createContext, useContext, useState, useEffect } from 'react'
import { flushSync } from 'react-dom'

// Contexto global de autenticación.
// Cualquier componente puede llamar useAuth() para saber si hay un usuario logueado
// y para hacer login/logout sin prop drilling.
const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  // Estado del usuario logueado (null = no autenticado)
  const [usuario, setUsuario] = useState(null)

  // Al montar la app, intentar recuperar la sesión guardada en localStorage
  useEffect(() => {
    const guardado = localStorage.getItem('usuario')
    if (guardado) {
      try {
        setUsuario(JSON.parse(guardado))
      } catch {
        localStorage.removeItem('usuario')
      }
    }
  }, [])

  // Guarda los datos del usuario y el token después de un login exitoso.
  // flushSync garantiza que el estado se aplica ANTES de que el llamador
  // ejecute navigate(), evitando que ProtectedRoute vea usuario=null.
  const loginGuardar = (datos) => {
    localStorage.setItem('token', datos.token)
    localStorage.setItem('usuario', JSON.stringify(datos))
    flushSync(() => setUsuario(datos))
  }

  // Elimina la sesión y redirige al inicio
  const logout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('usuario')
    setUsuario(null)
  }

  // Helpers para conocer el rol del usuario
  const esAdmin    = () => usuario?.rol === 'ADMIN'
  const esEmpresa  = () => usuario?.rol === 'EMPRESA'
  const esOferente = () => usuario?.rol === 'OFERENTE'

  return (
    <AuthContext.Provider value={{ usuario, loginGuardar, logout, esAdmin, esEmpresa, esOferente }}>
      {children}
    </AuthContext.Provider>
  )
}

// Hook para consumir el contexto fácilmente en cualquier componente
export function useAuth() {
  return useContext(AuthContext)
}
