import client from './client'

// Módulo de empresa — peticiones a /api/empresa/**
// Requieren token JWT con rol EMPRESA.

// Perfil de la empresa logueada
export const getPerfil = () => client.get('/empresa/perfil')

// Lista de puestos de la empresa (activos e inactivos)
export const getPuestos = () => client.get('/empresa/puestos')

// Crea un nuevo puesto
// datos: { descripcion, salario, esPublico, caracteristicas: [{caracteristicaId, nivel}] }
export const crearPuesto = (datos) => client.post('/empresa/puestos', datos)

// Desactiva un puesto por su id
export const desactivarPuesto = (id) => client.put(`/empresa/puestos/${id}/desactivar`)

// Busca candidatos para un puesto específico (retorna lista ordenada por coincidencia)
export const getCandidatos = (puestoId) =>
  client.get('/empresa/candidatos', { params: { puestoId } })

// Perfil de un candidato específico
export const getCandidato = (id) => client.get(`/empresa/candidatos/${id}`)

// Descarga el CV de un candidato usando Axios (incluye el JWT automáticamente).
// Devuelve un Blob con el PDF para que el llamador cree un object URL de descarga.
export const descargarCV = (id) =>
  client.get(`/empresa/candidatos/${id}/cv`, { responseType: 'blob' })
