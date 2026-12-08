import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api'
import { lerSessao, limparSessao } from '../sessao'

export default function Perfil() {
  const sessao = lerSessao()
  const navigate = useNavigate()
  const [alterando, setAlterando] = useState(false)
  const [senhaAtual, setSenhaAtual] = useState('')
  const [novaSenha, setNovaSenha] = useState('')
  const [erro, setErro] = useState('')
  const [ok, setOk] = useState('')

  function handleSair() {
    limparSessao()
    navigate('/login')
  }

  async function handleAlterarSenha(event) {
    event.preventDefault()
    setErro('')
    setOk('')

    try {
      await api.put('/usuarios/me/senha', { senhaAtual, novaSenha })
      setOk('Senha alterada com sucesso!')
      setSenhaAtual('')
      setNovaSenha('')
      setAlterando(false)
    } catch (e) {
      if (e.response?.status === 400) setErro('Senha atual incorreta ou nova senha com menos de 6 caracteres.')
      else setErro('Não foi possível alterar a senha.')
    }
  }

  return (
    <>
      <h2>MEU PERFIL</h2>

      <div className="grade">
        <div className="bloco"><h3>NOME</h3><p>{sessao.nome}</p></div>
        <div className="bloco"><h3>E-MAIL</h3><p>{sessao.email}</p></div>
      </div>

      <div className="bloco">
        <h3>PRINCIPAIS AÇÕES</h3>
        {!alterando && (
          <button type="button" className="link-acao" onClick={() => setAlterando(true)}>
            [ALTERAR SENHA]
          </button>
        )}
        {alterando && (
          <form className="formulario largo" onSubmit={handleAlterarSenha}>
            <label htmlFor="senhaAtual">Senha atual</label>
            <input id="senhaAtual" type="password" value={senhaAtual}
              onChange={(e) => setSenhaAtual(e.target.value)} required />
            <label htmlFor="novaSenha">Nova senha</label>
            <input id="novaSenha" type="password" placeholder="mínimo 6 caracteres" value={novaSenha}
              onChange={(e) => setNovaSenha(e.target.value)} minLength={6} required />
            <div className="botoes">
              <button type="button" className="botao-secundario" onClick={() => setAlterando(false)}>CANCELAR</button>
              <button type="submit" className="botao-principal">SALVAR</button>
            </div>
          </form>
        )}
        {erro && <p className="mensagem-erro">{erro}</p>}
        {ok && <p className="mensagem-ok">{ok}</p>}
      </div>

      <div className="botoes">
        <button type="button" className="botao-principal" onClick={handleSair}>SAIR</button>
      </div>
    </>
  )
}
