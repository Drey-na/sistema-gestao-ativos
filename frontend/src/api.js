import axios from 'axios'
import { lerSessao, limparSessao } from './sessao'

const api = axios.create({
  baseURL: 'http://localhost:8080',
})

// Antes de TODA requisição: se tiver token guardado, anexa no cabeçalho
api.interceptors.request.use((config) => {
  const sessao = lerSessao()
  if (sessao?.token) {
    config.headers.Authorization = `Bearer ${sessao.token}`
  }
  return config
})

// Se o servidor responder 401 com alguém logado, o token venceu (dura 2h): volta pro login
api.interceptors.response.use(
  (resposta) => resposta,
  (erro) => {
    if (erro.response?.status === 401 && lerSessao()) {
      limparSessao()
      window.location.href = '/login'
    }
    return Promise.reject(erro)
  },
)

export default api
