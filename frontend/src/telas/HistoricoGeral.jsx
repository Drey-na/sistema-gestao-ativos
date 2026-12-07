import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api'
import Paginacao from '../componentes/Paginacao'
import { descreverMudancas } from '../auditoria'
import { ESTADOS, TIPOS, formatarData } from '../rotulos'

const ACOES = ['CADASTRO', 'ALTERAÇÃO', 'SOLICITAÇÃO', 'APROVAÇÃO', 'REPROVAÇÃO']
const POR_PAGINA = 15

// O backend só tem auditoria por equipamento, então buscamos as listas
// e depois juntamos tudo em um único "diário" no front.
async function buscarDados() {
  const [eqs, us, movs] = await Promise.all(
    ['/equipamentos', '/usuarios', '/movimentacoes'].map((url) => api.get(url, { params: { size: 100 } })),
  )
  const equipamentos = eqs.data.content
  const auditorias = await Promise.all(
    equipamentos.map((e) => api.get(`/auditoria/equipamentos/${e.id}`).then((r) => r.data).catch(() => [])),
  )
  return { equipamentos, usuarios: us.data.content, movimentacoes: movs.data.content, auditorias }
}

// Transforma os dados em uma lista de eventos, do mais novo para o mais antigo.
// Cada evento sabe para onde o [VER] deve levar (`destino`).
function montarEventos({ equipamentos, usuarios, movimentacoes, auditorias }) {
  const nomesUsuarios = Object.fromEntries(usuarios.map((u) => [u.id, u.nome]))
  const nomesEquipamentos = Object.fromEntries(equipamentos.map((e) => [e.id, `${e.tipo} ${e.numeroSerie ?? e.modelo}`]))
  const nomeUsuario = (id) => (id ? (nomesUsuarios[id] ?? `Usuário #${id}`) : '—')
  const nomeEquipamento = (id) => nomesEquipamentos[id] ?? `Equipamento #${id}`

  const eventos = []

  // Solicitações, aprovações e reprovações: [VER] abre a movimentação
  movimentacoes.forEach((m) => {
    const base = {
      equipamentoId: m.equipamentoId,
      equipamento: nomeEquipamento(m.equipamentoId),
      detalhe: TIPOS[m.tipo],
      destino: { to: `/historico/solicitacao/${m.id}`, state: { mov: m } },
    }
    eventos.push({ ...base, chave: `m${m.id}-s`, data: new Date(m.criadoEm), acao: 'SOLICITAÇÃO', usuario: nomeUsuario(m.solicitanteId) })
    if (m.decididoEm) {
      eventos.push({
        ...base, chave: `m${m.id}-d`, data: new Date(m.decididoEm),
        acao: m.statusAprovacao === 'APROVADO' ? 'APROVAÇÃO' : 'REPROVAÇÃO',
        usuario: nomeUsuario(m.tecnicoAprovadorId),
      })
    }
  })

  // Cadastros e alterações: [VER] abre "o que mudou" (compara com a revisão anterior)
  auditorias.forEach((revisoes) => {
    revisoes.forEach((h, i) => {
      const cadastro = h.tipoAlteracao === 'CRIACAO'
      const mudancas = descreverMudancas(cadastro ? null : revisoes[i - 1], h, nomeUsuario)
      const evento = {
        acao: cadastro ? 'CADASTRO' : 'ALTERAÇÃO',
        data: new Date(h.dataHora),
        equipamentoId: h.equipamentoId,
        equipamento: nomeEquipamento(h.equipamentoId),
        usuario: nomeUsuario(h.alteradoPorId),
      }
      eventos.push({
        ...evento,
        chave: `e${h.equipamentoId}-${h.revisao}`,
        detalhe: cadastro ? ESTADOS[h.estadoAtual] : mudancas.map((m) => m.campo).join(', ') || '—',
        destino: { to: '/historico/alteracao', state: { evento, mudancas } },
      })
    })
  })

  return eventos.sort((a, b) => b.data - a.data)
}

export default function HistoricoGeral() {
  const [eventos, setEventos] = useState(null)
  const [acao, setAcao] = useState('')
  const [busca, setBusca] = useState('')
  const [pagina, setPagina] = useState(0)
  const [erro, setErro] = useState('')

  useEffect(() => {
    let ativo = true
    buscarDados()
      .then((dados) => ativo && setEventos(montarEventos(dados)))
      .catch(() => ativo && setErro('Não foi possível carregar o histórico.'))
    return () => { ativo = false }
  }, [])

  const texto = busca.toLowerCase()
  const filtrados = (eventos ?? []).filter((e) =>
    (!acao || e.acao === acao) &&
    (!texto || e.equipamento.toLowerCase().includes(texto) || e.usuario.toLowerCase().includes(texto)))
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
                <td><Link className="link-tabela" to={e.destino.to} state={e.destino.state}>[VER]</Link></td>
              </tr>
            ))}
            {visiveis.length === 0 && <tr><td colSpan={6}>Nenhum registro encontrado.</td></tr>}
          </tbody>
        </table>
      )}

      <Paginacao pagina={pagina} totalPaginas={Math.ceil(filtrados.length / POR_PAGINA)} onMudar={setPagina} />
    </>
  )
}
