import client from './client'

// Módulo de oferente — peticiones a /api/oferente/**
// Requieren token JWT con rol OFERENTE.

// Perfil del oferente logueado
export const getPerfil = () => client.get('/oferente/perfil')

// Actualiza datos del perfil (nombre, apellido, teléfono, etc.)
export const actualizarPerfil = (datos) => client.put('/oferente/perfil', datos)

// Lista de habilidades del oferente
export const getHabilidades = () => client.get('/oferente/habilidades')

// Agrega una nueva habilidad: { caracteristicaId, nivel }
export const agregarHabilidad = (datos) => client.post('/oferente/habilidades', datos)

// Actualiza el nivel de una habilidad existente
export const actualizarHabilidad = (id, nivel) =>
  client.put(`/oferente/habilidades/${id}`, { nivel })

// Elimina una habilidad por su id
export const eliminarHabilidad = (id) => client.delete(`/oferente/habilidades/${id}`)

// Sube el CV en formato PDF (FormData con campo "archivo")
export const subirCV = (formData) =>
  client.post('/oferente/cv', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })

// Puestos públicos con % de coincidencia con las habilidades del oferente
export const getPuestosCoincidentes = () => client.get('/oferente/puestos')
