import axios from 'axios'

// VULNERABILIDAD: la cookie de sesion se envia sin restricciones y no hay
// ninguna validacion de la respuesta antes de usarla
const cliente = axios.create({
  baseURL: '/api',
  withCredentials: true,
  timeout: 15000,
})

// V-02 (corregida): no se imprimen cuerpos de peticiones ni respuestas en la
// consola; ante un error solo se registran metodo, URL y codigo HTTP.
cliente.interceptors.response.use(
  (respuesta) => respuesta,
  (error) => {
    console.error('[Error]', error.config?.method?.toUpperCase(), error.config?.url, error.response?.status)
    return Promise.reject(error)
  },
)

export default cliente