import { useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api'
import LayoutAuth from '../componentes/LayoutAuth'

export default function RedefinirSenha() {
  const [codigo, setCodigo] = useState('')
  const [novaSenha, setNovaSenha] = useState('')
  const [confirmar, setConfirmar] = useState('')
  const [erro, setErro] = useState('')
  const [concluido, setConcluido] = useState(false)
  const [carregando, setCarregando] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')

    if (novaSenha.length < 6) {
      setErro('A nova senha deve ter pelo menos 6 caracteres.')
      return
    }
    if (novaSenha !== confirmar) {
      setErro('As senhas não conferem.')
      return
    }

    setCarregando(true)
    try {
      await api.post('/auth/redefinir-senha', { codigo: codigo.trim(), novaSenha })
      setConcluido(true)
    } catch (e) {
      setErro(e.response ? 'Código inválido ou expirado.' : 'Não foi possível conectar ao servidor.')
    } finally {
      setCarregando(false)
    }
  }

  if (concluido) {
    return (
      <LayoutAuth>
        <div className="formulario">
          <h2>SENHA REDEFINIDA</h2>
          <p className="mensagem-ok">Pronto! Agora você já pode entrar com a nova senha.</p>
          <Link className="link-esqueci" to="/login">ir para o login</Link>
        </div>
      </LayoutAuth>
    )
  }

  return (
    <LayoutAuth>
      <form className="formulario" onSubmit={handleSubmit}>
        <h2>NOVA SENHA</h2>
        <p className="subtitulo">Cole o código que chegou no seu e-mail</p>

        <label htmlFor="codigo">Código</label>
        <input id="codigo" type="text" placeholder="código recebido por e-mail"
          value={codigo} onChange={(e) => setCodigo(e.target.value)} required />

        <label htmlFor="novaSenha">Nova senha</label>
        <input id="novaSenha" type="password" placeholder="mínimo 6 caracteres"
          value={novaSenha} onChange={(e) => setNovaSenha(e.target.value)} required />

        <label htmlFor="confirmar">Confirmar nova senha</label>
        <input id="confirmar" type="password" placeholder="repita a nova senha"
          value={confirmar} onChange={(e) => setConfirmar(e.target.value)} required />

        <button className="botao-entrar" type="submit" disabled={carregando}>
          {carregando ? 'SALVANDO...' : 'REDEFINIR SENHA'}
        </button>

        {erro && <p className="mensagem-erro">{erro}</p>}

        <Link className="link-esqueci" to="/login">voltar ao login</Link>
      </form>
    </LayoutAuth>
  )
}
