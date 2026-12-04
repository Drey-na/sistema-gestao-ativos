import { useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api'
import LayoutAuth from '../componentes/LayoutAuth'

export default function EsqueciSenha() {
  const [email, setEmail] = useState('')
  const [erro, setErro] = useState('')
  const [enviado, setEnviado] = useState(false)
  const [carregando, setCarregando] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')
    setCarregando(true)

    try {
      await api.post('/auth/esqueci-senha', { email })
      setEnviado(true)
    } catch (e) {
      setErro(e.response ? 'Informe um e-mail válido.' : 'Não foi possível conectar ao servidor.')
    } finally {
      setCarregando(false)
    }
  }

  return (
    <LayoutAuth>
      <form className="formulario" onSubmit={handleSubmit}>
        <h2>RECUPERAR SENHA</h2>
        <p className="subtitulo">Informe o e-mail da sua conta</p>

        <label htmlFor="email">E-mail</label>
        <input id="email" type="email" placeholder="digite seu e-mail"
          value={email} onChange={(e) => setEmail(e.target.value)} required />

        <button className="botao-entrar" type="submit" disabled={carregando}>
          {carregando ? 'ENVIANDO...' : 'ENVIAR CÓDIGO'}
        </button>

        {erro && <p className="mensagem-erro">{erro}</p>}
        {enviado && (
          <p className="mensagem-ok">
            Se o e-mail estiver cadastrado, enviaremos um código de recuperação. Ele vale por 15 minutos.
          </p>
        )}

        <Link className="link-esqueci" to="/redefinir-senha">já tenho o código</Link>
        <Link className="link-esqueci" to="/login">voltar ao login</Link>
      </form>
    </LayoutAuth>
  )
}
