// Guarda no navegador os dados de quem fez login (id, token, nome, email, perfil)
const CHAVE = 'sga_sessao'

// O backend não devolve o id no login, mas ele está dentro do token (campo "sub")
function idDoToken(token) {
  try {
    const parte = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')
    return Number(JSON.parse(atob(parte)).sub)
  } catch {
    return null
  }
}

export function salvarSessao(dados) {
  localStorage.setItem(CHAVE, JSON.stringify({ ...dados, id: idDoToken(dados.token) }))
}

export function lerSessao() {
  try {
    return JSON.parse(localStorage.getItem(CHAVE))
  } catch {
    return null
  }
}

export function limparSessao() {
  localStorage.removeItem(CHAVE)
}
