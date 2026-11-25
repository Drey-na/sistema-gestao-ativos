import { useState } from 'react'
import api from './api'

function App() {
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(false)
  const [usuario, setUsuario] = useState(null) // NOVO: quem entrou (null = ninguém)

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')
    setCarregando(true)

    try {
      const resposta = await api.post('/auth/login', { email, senha })
      setUsuario(resposta.data) // NOVO: guarda os dados que o backend devolveu
    } catch (e) {
      if (e.response) {
        setErro('E-mail ou senha incorretos.')
      } else {
        setErro('Não foi possível conectar ao servidor.')
      }
    } finally {
      setCarregando(false)
    }
  }

  // NOVO: função do botão "Sair"
  function handleSair() {
    setUsuario(null)
    setSenha('')
  }

  // NOVO: se alguém entrou, mostra a tela de boas-vindas
  if (usuario) {
    return (
      <div className="pagina">
        <header className="topo">
          <h1>GESTÃO DE ATIVOS</h1>
        </header>

        <main className="conteudo">
          <section className="formulario">
            <h2>BEM-VINDO, {usuario.nome}!</h2>
            <p className="subtitulo">{usuario.email}</p>
            {usuario.perfil && <p className="subtitulo">Perfil: {usuario.perfil}</p>}

            <button className="botao-entrar" onClick={handleSair}>SAIR</button>
          </section>
        </main>
      </div>
    )
  }

  // Se ninguém entrou, mostra a tela de login (igual antes)
  return (
    <div className="pagina">
      <header className="topo">
        <h1>GESTÃO DE ATIVOS</h1>
        <button className="ajuda" type="button">?</button>
      </header>

      <main className="conteudo">
        <form className="formulario" onSubmit={handleSubmit}>
          <h2>ENTRAR NO SISTEMA</h2>
          <p className="subtitulo">Informe suas credenciais</p>

          <label htmlFor="email">E-mail</label>
          <input
            id="email"
            type="email"
            placeholder="digite seu e-mail"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />

          <label htmlFor="senha">Senha</label>
          <input
            id="senha"
            type="password"
            placeholder="digite sua senha"
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
            required
          />

          <button className="botao-entrar" type="submit" disabled={carregando}>
            {carregando ? 'ENTRANDO...' : 'ENTRAR'}
          </button>

          {erro && <p className="mensagem-erro">{erro}</p>}

          <a className="link-esqueci" href="#">esqueci minha senha</a>
        </form>

        <section className="imagem">
          <p>[ Imagem representativa ]</p>
        </section>
      </main>

      <footer className="rodape">
        <p>versionamento - última atualização - rodapé</p>
      </footer>
    </div>
  )
}

export default App