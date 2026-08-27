import client from './client'

// Módulo de autenticación — peticiones a /api/auth/**

// Login para cualquier rol: { correo, clave, rol }
// Retorna: { token, rol, id, nombre, correo }
export const login = (datos) => client.post('/auth/login', datos)

// Registro de nueva empresa
// Retorna: { mensaje }
export const registrarEmpresa = (datos) => client.post('/auth/registro/empresa', datos)

// Registro de nuevo oferente
// Retorna: { mensaje }
export const registrarOferente = (datos) => client.post('/auth/registro/oferente', datos)
