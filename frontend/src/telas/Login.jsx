import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import api from '../api'
import { lerSessao, salvarSessao } from '../sessao'
import LayoutAuth from '../componentes/LayoutAuth'

export default function Login() {
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(false)
  const navigate = useNavigate()

  // Quem já está logado não precisa ver o login de novo
  if (lerSessao()) return <Navigate to="/" replace />

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')
    setCarregando(true)

    try {
      const resposta = await api.post('/auth/login', { email, senha })
      salvarSessao(resposta.data) // token, tipo, nome, email, perfil
      navigate('/')
    } catch (e) {
      if (e.response?.status === 401) {
        setErro('E-mail ou senha incorretos.')
      } else if (e.response) {
        setErro('Confira os dados informados.')
      } else {
        setErro('Não foi possível conectar ao servidor.')
      }
    } finally {
      setCarregando(false)
    }
  }

  return (
    <LayoutAuth>
      <form className="formulario" onSubmit={handleSubmit}>
        <h2>ENTRAR NO SISTEMA</h2>
        <p className="subtitulo">Informe suas credenciais</p>

        <label htmlFor="email">E-mail</label>
        <input id="email" type="email" placeholder="digite seu e-mail"
          value={email} onChange={(e) => setEmail(e.target.value)} required />

        <label htmlFor="senha">Senha</label>
        <input id="senha" type="password" placeholder="digite sua senha"
          value={senha} onChange={(e) => setSenha(e.target.value)} required />

        <button className="botao-entrar" type="submit" disabled={carregando}>
          {carregando ? 'ENTRANDO...' : 'ENTRAR'}
        </button>

        {erro && <p className="mensagem-erro">{erro}</p>}

        <Link className="link-esqueci" to="/esqueci-senha">esqueci minha senha</Link>
      </form>
    </LayoutAuth>
  )
}
