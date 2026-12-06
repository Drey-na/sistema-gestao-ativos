import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api'
import { ESTADOS, TIPOS, formatarData } from '../rotulos'

const ACOES = ['CADASTRO', 'ALTERAÇÃO', 'SOLICITAÇÃO', 'APROVAÇÃO', 'REPROVAÇÃO']
const POR_PAGINA = 15

// Histórico Geral (técnico): um "diário" de TUDO que aconteceu no sistema.
// O backend só tem auditoria por equipamento, então juntamos aqui:
//  - cadastros e alterações de cada equipamento (auditoria)
//  - solicitações, aprovações e reprovações (movimentações)
export default function HistoricoGeral() {
  const [eventos, setEventos] = useState(null)
  const [acao, setAcao] = useState('')
  const [busca, setBusca] = useState('')
  const [pagina, setPagina] = useState(0)
  const [erro, setErro] = useState('')

  useEffect(() => {
    let ativo = true

    async function montar() {
      const [eqs, us, movs] = await Promise.all([
        api.get('/equipamentos', { params: { size: 100 } }),
        api.get('/usuarios', { params: { size: 100 } }),
        api.get('/movimentacoes', { params: { size: 100 } }),
      ])

      const nomeUsuario = {}
      us.data.content.forEach((u) => { nomeUsuario[u.id] = u.nome })
      const nomeEquip = {}
      eqs.data.content.forEach((e) => { nomeEquip[e.id] = `${e.tipo} ${e.numeroSerie ?? e.modelo}` })
      const usr = (id) => (id ? (nomeUsuario[id] ?? `Usuário #${id}`) : '—')
      const eq = (id) => nomeEquip[id] ?? `Equipamento #${id}`

      const lista = []

      movs.data.content.forEach((m) => {
        const base = { equipamentoId: m.equipamentoId, equipamento: eq(m.equipamentoId), detalhe: TIPOS[m.tipo] }
        lista.push({ ...base, chave: `m${m.id}-s`, data: new Date(m.criadoEm), acao: 'SOLICITAÇÃO', usuario: usr(m.solicitanteId) })
        if (m.decididoEm) {
          lista.push({
            ...base, chave: `m${m.id}-d`, data: new Date(m.decididoEm),
            acao: m.statusAprovacao === 'APROVADO' ? 'APROVAÇÃO' : 'REPROVAÇÃO',
            usuario: usr(m.tecnicoAprovadorId),
          })
        }
      })

      const auditorias = await Promise.all(
        eqs.data.content.map((e) => api.get(`/auditoria/equipamentos/${e.id}`).then((r) => r.data).catch(() => [])),
      )
      auditorias.flat().forEach((h) => {
        lista.push({
          chave: `e${h.equipamentoId}-${h.revisao}`, data: new Date(h.dataHora),
          equipamentoId: h.equipamentoId, equipamento: eq(h.equipamentoId),
          acao: h.tipoAlteracao === 'CRIACAO' ? 'CADASTRO' : 'ALTERAÇÃO',
          usuario: usr(h.alteradoPorId), detalhe: ESTADOS[h.estadoAtual] ?? '—',
        })
      })

      return lista.sort((a, b) => b.data - a.data)
    }

    montar()
      .then((l) => ativo && setEventos(l))
      .catch(() => ativo && setErro('Não foi possível carregar o histórico.'))
    return () => { ativo = false }
  }, [])

  const texto = busca.toLowerCase()
  const filtrados = (eventos ?? []).filter((e) =>
    (!acao || e.acao === acao) &&
    (!texto || e.equipamento.toLowerCase().includes(texto) || e.usuario.toLowerCase().includes(texto)))
  const totalPaginas = Math.max(Math.ceil(filtrados.length / POR_PAGINA), 1)
  const visiveis = filtrados.slice(pagina * POR_PAGINA, (pagina + 1) * POR_PAGINA)

  return (
    <>
      <h2>HISTÓRICO GERAL</h2>
      <p className="subtitulo">Tudo o que aconteceu: cadastros, alterações e movimentações</p>

      <div className="filtros">
        <select value={acao} onChange={(e) => { setAcao(e.target.value); setPagina(0) }}>
          <option value="">Todas as ações</option>
          {ACOES.map((a) => <option key={a} value={a}>{a}</option>)}
        </select>
        <input placeholder="Buscar equipamento ou usuário"
          value={busca} onChange={(e) => { setBusca(e.target.value); setPagina(0) }} />
      </div>

      {erro && <p className="mensagem-erro">{erro}</p>}
      {!eventos && !erro && <p className="subtitulo">Carregando...</p>}

      {eventos && (
        <table className="tabela">
          <thead>
            <tr><th>DATA</th><th>EQUIPAMENTO</th><th>AÇÃO</th><th>USUÁRIO</th><th>DETALHE</th><th>MAIS</th></tr>
          </thead>
          <tbody>
            {visiveis.map((e) => (
              <tr key={e.chave}>
                <td>{formatarData(e.data)}</td>
                <td>{e.equipamento}</td>
                <td>{e.acao}</td>
                <td>{e.usuario}</td>
                <td>{e.detalhe}</td>
                <td><Link className="link-tabela" to={`/equipamentos/${e.equipamentoId}`}>[VER]</Link></td>
              </tr>
            ))}
            {visiveis.length === 0 && <tr><td colSpan={6}>Nenhum registro encontrado.</td></tr>}
          </tbody>
        </table>
      )}

      <div className="paginacao">
        <button type="button" className="link-acao" disabled={pagina === 0}
          onClick={() => setPagina(pagina - 1)}>[ &lt; ANTERIOR ]</button>
        <span>página {pagina + 1} de {totalPaginas}</span>
        <button type="button" className="link-acao" disabled={pagina + 1 >= totalPaginas}
          onClick={() => setPagina(pagina + 1)}>[ PRÓXIMO &gt; ]</button>
      </div>
    </>
  )
}
