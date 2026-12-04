import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api'
import { lerSessao } from '../sessao'
import { TIPOS, formatarData } from '../rotulos'
import { carregarNomes, nomeEquip, nomeUsr } from '../nomes'

// modo="pendentes" -> Movimentações (técnico: todas / colaborador: as minhas pendentes)
// modo="historico" -> Histórico (solicitações já decididas)
export default function ListaMovimentacoes({ modo }) {
  const { id: meuId, nome: meuNome, perfil } = lerSessao()
  const tecnico = perfil === 'TECNICO'
  const historico = modo === 'historico'

  const [status, setStatus] = useState(historico ? 'APROVADO' : 'PENDENTE')
  const [pagina, setPagina] = useState(0)
  const [dados, setDados] = useState(null)
  const [nomes, setNomes] = useState({ equip: {}, usr: {} })
  const [erro, setErro] = useState('')

  useEffect(() => {
    let ativo = true

    const busca = tecnico
      ? api.get('/movimentacoes', { params: { status: status || undefined, page: pagina, size: 10 } })
          .then((r) => ({ lista: r.data.content, totalPages: r.data.totalPages }))
      : api.get('/movimentacoes/minhas', { params: { page: 0, size: 200 } })
          .then((r) => ({
            lista: r.data.content.filter((m) =>
              historico ? m.statusAprovacao !== 'PENDENTE' : m.statusAprovacao === 'PENDENTE'),
            totalPages: 1,
          }))

    busca
      .then(async (d) => {
        const n = await carregarNomes(d.lista, tecnico, { id: meuId, nome: meuNome })
        if (ativo) { setDados(d); setNomes(n); setErro('') }
      })
      .catch(() => ativo && setErro('Não foi possível carregar as movimentações.'))

    return () => { ativo = false }
  }, [status, pagina, tecnico, historico, meuId, meuNome])

  const titulo = tecnico
    ? (historico ? 'HISTÓRICO' : 'MOVIMENTAÇÕES')
    : (historico ? 'MEU HISTÓRICO' : 'MINHAS MOVIMENTAÇÕES')
  const lista = dados?.lista ?? []

  return (
    <>
      <h2>{titulo}</h2>

      {tecnico && (
        <div className="filtros">
          <select value={status} onChange={(e) => { setStatus(e.target.value); setPagina(0) }}>
            {!historico && <option value="">Todos os status</option>}
            {!historico && <option value="PENDENTE">Pendentes</option>}
            <option value="APROVADO">Aprovadas</option>
            <option value="REPROVADO">Reprovadas</option>
          </select>
        </div>
      )}

      {erro && <p className="mensagem-erro">{erro}</p>}

      <table className="tabela">
        <thead>
          <tr>
            <th>DATA</th><th>EQUIPAMENTO</th>{tecnico && <th>SOLICITANTE</th>}
            <th>TIPO</th><th>STATUS</th><th>AÇÃO</th>
          </tr>
        </thead>
        <tbody>
          {lista.map((m) => (
            <tr key={m.id}>
              <td>{formatarData(m.criadoEm)}</td>
              <td>{nomeEquip(nomes, m.equipamentoId)}</td>
              {tecnico && <td>{nomeUsr(nomes, m.solicitanteId)}</td>}
              <td>{TIPOS[m.tipo]}</td>
              <td>{m.statusAprovacao}</td>
              <td><Link className="link-tabela" to={`/movimentacoes/${m.id}`} state={{ mov: m }}>[VER]</Link></td>
            </tr>
          ))}
          {dados && lista.length === 0 && <tr><td colSpan={6}>Nenhuma movimentação encontrada.</td></tr>}
        </tbody>
      </table>

      {tecnico && (
        <div className="paginacao">
          <button type="button" className="link-acao" disabled={pagina === 0}
            onClick={() => setPagina(pagina - 1)}>[ &lt; ANTERIOR ]</button>
          <span>página {pagina + 1} de {Math.max(dados?.totalPages ?? 1, 1)}</span>
          <button type="button" className="link-acao"
            disabled={!dados || pagina + 1 >= dados.totalPages}
            onClick={() => setPagina(pagina + 1)}>[ PRÓXIMO &gt; ]</button>
        </div>
      )}

      {!tecnico && !historico && (
        <div className="botoes">
          <Link className="botao-entrar link-botao" to="/solicitacao/nova">NOVA SOLICITAÇÃO</Link>
        </div>
      )}
    </>
  )
}
