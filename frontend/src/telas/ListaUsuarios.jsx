import { useEffect, useState } from 'react'
import { Link, Navigate } from 'react-router-dom'
import api from '../api'
import { lerSessao } from '../sessao'
import { formatarData } from '../rotulos'

export default function ListaUsuarios() {
  const sessao = lerSessao()
  const [nome, setNome] = useState('')
  const [perfil, setPerfil] = useState('')
  const [pagina, setPagina] = useState(0)
  const [dados, setDados] = useState(null)
  const [recarregar, setRecarregar] = useState(0) // aumenta para refazer a busca após excluir
  const [erro, setErro] = useState('')

  useEffect(() => {
    const params = { page: pagina, size: 10 }
    if (nome) params.nome = nome
    if (perfil) params.perfil = perfil

    api.get('/usuarios', { params })
      .then((r) => { setDados(r.data); setErro('') })
      .catch(() => setErro('Não foi possível carregar os usuários.'))
  }, [nome, perfil, pagina, recarregar])

  if (sessao.perfil !== 'TECNICO') return <Navigate to="/" replace />

  async function excluir(u) {
    if (!window.confirm(`Excluir o usuário ${u.nome}?`)) return
    try {
      await api.delete(`/usuarios/${u.id}`)
      setRecarregar(recarregar + 1)
    } catch (e) {
      setErro(e.response?.status === 409
        ? 'Não dá para excluir: este usuário é técnico responsável por equipamentos ou tem movimentações.'
        : 'Não foi possível excluir o usuário.')
    }
  }

  const lista = dados?.content ?? []

  return (
    <>
      <h2>USUÁRIOS</h2>

      <div className="filtros">
        <input placeholder="Buscar por nome" value={nome}
          onChange={(e) => { setNome(e.target.value); setPagina(0) }} />
        <select value={perfil} onChange={(e) => { setPerfil(e.target.value); setPagina(0) }}>
          <option value="">Todos os perfis</option>
          <option value="TECNICO">Técnico</option>
          <option value="COLABORADOR">Colaborador</option>
        </select>
      </div>

      {erro && <p className="mensagem-erro">{erro}</p>}

      <table className="tabela">
        <thead><tr><th>NOME</th><th>E-MAIL</th><th>PERFIL</th><th>CADASTRO</th><th>AÇÃO</th></tr></thead>
        <tbody>
          {lista.map((u) => (
            <tr key={u.id}>
              <td>{u.nome}</td>
              <td>{u.email}</td>
              <td>{u.perfil}</td>
              <td>{formatarData(u.criadoEm)}</td>
              <td>
                {u.id === sessao.id
                  ? '(você)'
                  : <button type="button" className="link-acao inline" onClick={() => excluir(u)}>[EXCLUIR]</button>}
              </td>
            </tr>
          ))}
          {dados && lista.length === 0 && <tr><td colSpan={5}>Nenhum usuário encontrado.</td></tr>}
        </tbody>
      </table>

      <div className="paginacao">
        <button type="button" className="link-acao" disabled={pagina === 0}
          onClick={() => setPagina(pagina - 1)}>[ &lt; ANTERIOR ]</button>
        <span>página {pagina + 1} de {Math.max(dados?.totalPages ?? 1, 1)}</span>
        <button type="button" className="link-acao"
          disabled={!dados || pagina + 1 >= dados.totalPages}
          onClick={() => setPagina(pagina + 1)}>[ PRÓXIMO &gt; ]</button>
      </div>

      <div className="botoes">
        <Link className="botao-entrar link-botao" to="/usuarios/novo">CADASTRAR USUÁRIO</Link>
      </div>
    </>
  )
}
