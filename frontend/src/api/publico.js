import client from './client'

// Módulo público — peticiones a /api/publico/**
// No requieren token JWT.

// Retorna los 5 puestos públicos activos más recientes
export const getPuestosRecientes = () => client.get('/publico/puestos/recientes')

// Busca puestos públicos por lista de ids de características
// caracteristicaIds: número[] (opcional — si no se envía retorna todos)
export const buscarPuestos = (caracteristicaIds = []) => {
  const params = new URLSearchParams()
  caracteristicaIds.forEach((id) => params.append('caracteristicaIds', id))
  return client.get('/publico/puestos/buscar', { params })
}

// Retorna el árbol completo de características para los filtros de búsqueda
export const getArbolCaracteristicas = () => client.get('/publico/caracteristicas/arbol')
