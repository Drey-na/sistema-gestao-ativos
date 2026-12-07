import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import api from '../api'
import { lerSessao } from '../sessao'

export default function RegistroUsuario() {
  const [nome, setNome] = useState('')
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [perfil, setPerfil] = useState('')
  const [erro, setErro] = useState('')
  const [ok, setOk] = useState('')
  const [carregando, setCarregando] = useState(false)
  const navigate = useNavigate()

  // Só técnico cadastra usuário
  if (lerSessao()?.perfil !== 'TECNICO') return <Navigate to="/" replace />

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')
    setOk('')
    setCarregando(true)

    try {
      await api.post('/usuarios', { nome, email, senha, perfil })
      setOk(`Usuário ${nome} cadastrado com sucesso!`)
      setNome('')
      setEmail('')
      setSenha('')
      setPerfil('')
    } catch (e) {
      if (e.response?.status === 409) setErro('Este e-mail já está cadastrado.')
      else if (e.response?.status === 403) setErro('Você não tem permissão para cadastrar usuários.')
      else if (e.response) setErro('Confira os dados. A senha precisa de pelo menos 6 caracteres.')
      else setErro('Não foi possível conectar ao servidor.')
    } finally {
      setCarregando(false)
    }
  }

  return (
    <form className="formulario largo" onSubmit={handleSubmit}>
      <h2>REGISTRO DE USUÁRIO</h2>
      <p className="subtitulo">Preencha os dados do novo usuário</p>

      <label htmlFor="nome">Nome</label>
      <input id="nome" type="text" placeholder="nome completo"
        value={nome} onChange={(e) => setNome(e.target.value)} maxLength={100} required />

      <label htmlFor="email">E-mail</label>
      <input id="email" type="email" placeholder="e-mail do usuário"
        value={email} onChange={(e) => setEmail(e.target.value)} maxLength={150} required />

      <label htmlFor="senha">Senha provisória</label>
      <input id="senha" type="password" placeholder="mínimo 6 caracteres"
        value={senha} onChange={(e) => setSenha(e.target.value)} minLength={6} required />

      <label htmlFor="perfil">Perfil</label>
      <select id="perfil" value={perfil} onChange={(e) => setPerfil(e.target.value)} required>
        <option value="">Selecione o perfil</option>
        <option value="TECNICO">Técnico</option>
        <option value="COLABORADOR">Colaborador</option>
      </select>

      {erro && <p className="mensagem-erro">{erro}</p>}
      {ok && <p className="mensagem-ok">{ok}</p>}

      <div className="botoes">
        <button type="button" className="botao-secundario" onClick={() => navigate('/')}>CANCELAR</button>
        <button type="submit" className="botao-principal" disabled={carregando}>
          {carregando ? 'SALVANDO...' : 'SALVAR'}
        </button>
      </div>
    </form>
  )
}
