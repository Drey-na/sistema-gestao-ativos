import { useEffect, useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import api from '../api'
import { lerSessao } from '../sessao'
import { ESTADOS, TIPOS, formatarData } from '../rotulos'
import { carregarNomes, nomeEquip, nomeUsr } from '../nomes'

// Cobre 3 telas do protótipo: detalhes (pendente), aprovada e rejeitada.
// O backend não tem "buscar movimentação por id", então os dados vêm da lista (state).
export default function MovimentacaoDetalhe() {
  const { state } = useLocation()
  const navigate = useNavigate()
  const sessao = lerSessao()
  const tecnico = sessao.perfil === 'TECNICO'

  const [mov, setMov] = useState(state?.mov ?? null)
  const [nomes, setNomes] = useState({ equip: {}, usr: {} })
  const [reprovando, setReprovando] = useState(false)
  const [motivo, setMotivo] = useState('')
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(false)

  useEffect(() => {
    if (!mov) return
    carregarNomes([mov], tecnico, { id: sessao.id, nome: sessao.nome }).then(setNomes)
  }, [mov, tecnico, sessao.id, sessao.nome])

  if (!mov) return <Navigate to="/movimentacoes" replace />

  async function decidir(acao, corpo) {
    setErro('')
    setCarregando(true)
    try {
      const r = await api.put(`/movimentacoes/${mov.id}/${acao}`, corpo)
      setMov(r.data)
      setReprovando(false)
    } catch (e) {
      setErro(e.response?.status === 409
        ? 'Não foi possível: a solicitação já foi decidida ou o equipamento não está mais disponível.'
        : 'Não foi possível concluir a ação.')
    } finally {
      setCarregando(false)
    }
  }

  const titulo = { PENDENTE: 'DETALHES DA SOLICITAÇÃO', APROVADO: 'SOLICITAÇÃO APROVADA', REPROVADO: 'SOLICITAÇÃO REJEITADA' }[mov.statusAprovacao]
  const eq = nomes.equip[mov.equipamentoId]

  const linhas = [
    ['EQUIPAMENTO', nomeEquip(nomes, mov.equipamentoId)],
    ['ESTADO DO EQUIP.', eq ? ESTADOS[eq.estadoAtual] : '—'],
    ['TIPO', TIPOS[mov.tipo]],
    ['SOLICITANTE', nomeUsr(nomes, mov.solicitanteId)],
    ['NOVO USUÁRIO', mov.usuarioDestinoId ? nomeUsr(nomes, mov.usuarioDestinoId) : null],
    ['JUSTIFICATIVA', mov.justificativa || '—'],
    ['STATUS', mov.statusAprovacao],
    ['SOLICITADO EM', formatarData(mov.criadoEm)],
    ['DECIDIDO POR', mov.tecnicoAprovadorId ? nomeUsr(nomes, mov.tecnicoAprovadorId) : null],
    ['DECIDIDO EM', mov.decididoEm ? formatarData(mov.decididoEm) : null],
    ['MOTIVO DA REPROVAÇÃO', mov.motivoReprovacao],
  ].filter(([, valor]) => valor)

  return (
    <>
      <h2>{titulo}</h2>

      <div className="bloco">
        {linhas.map(([rotulo, valor]) => (
          <div className="linha-dado" key={rotulo}><h3>{rotulo}</h3><p>{valor}</p></div>
        ))}
        {tecnico && <Link className="link-tabela" to={`/equipamentos/${mov.equipamentoId}`}>[VER EQUIPAMENTO]</Link>}
      </div>

      {erro && <p className="mensagem-erro">{erro}</p>}

      {tecnico && mov.statusAprovacao === 'PENDENTE' && !reprovando && (
        <div className="botoes">
          <button type="button" className="botao-claro" disabled={carregando} onClick={() => setReprovando(true)}>REPROVAR</button>
          <button type="button" className="botao-entrar" disabled={carregando} onClick={() => decidir('aprovar')}>APROVAR</button>
        </div>
      )}

      {reprovando && (
        <form className="formulario largo" onSubmit={(e) => { e.preventDefault(); decidir('reprovar', { motivo }) }}>
          <label htmlFor="motivo">Justificativa técnica</label>
          <textarea id="motivo" rows={3} maxLength={500} value={motivo}
            onChange={(e) => setMotivo(e.target.value)} required />
          <div className="botoes">
            <button type="button" className="botao-claro" onClick={() => setReprovando(false)}>CANCELAR</button>
            <button type="submit" className="botao-entrar" disabled={carregando}>CONFIRMAR REPROVAÇÃO</button>
          </div>
        </form>
      )}

      <div className="botoes">
        <button type="button" className="botao-claro" onClick={() => navigate(-1)}>VOLTAR</button>
      </div>
    </>
  )
}
