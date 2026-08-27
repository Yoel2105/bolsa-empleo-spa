import client from './client'

// Módulo de admin — peticiones a /api/admin/**
// Requieren token JWT con rol ADMIN.

// ── EMPRESAS ──
export const getEmpresasPendientes  = () => client.get('/admin/empresas/pendientes')
export const aprobarEmpresa         = (id) => client.put(`/admin/empresas/${id}/aprobar`)

// ── OFERENTES ──
export const getOferentesPendientes = () => client.get('/admin/oferentes/pendientes')
export const aprobarOferente        = (id) => client.put(`/admin/oferentes/${id}/aprobar`)

// ── CARACTERÍSTICAS ──
export const getCaracteristicas     = () => client.get('/admin/caracteristicas')
// datos: { nombre, padreId? }
export const crearCaracteristica    = (datos) => client.post('/admin/caracteristicas', datos)
export const eliminarCaracteristica = (id) => client.delete(`/admin/caracteristicas/${id}`)

// ── REPORTES ──
export const getReportes            = () => client.get('/admin/reportes')
// Descarga el PDF con el token JWT incluido
export const descargarReportePDF    = () => client.get('/admin/reportes/pdf', { responseType: 'blob' })
// URL directa para descargar el PDF en un <a href>
export const getUrlReportePDF       = () => '/api/admin/reportes/pdf'
