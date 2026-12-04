import { useEffect, useState } from 'react'
import { Navigate, useNavigate, useSearchParams } from 'react-router-dom'
import api from '../api'
import { lerSessao } from '../sessao'
import { TIPOS, formatarData } from '../rotulos'

export default function NovaSolicitacao() {
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const equipamentoDaUrl = params.get('equipamentoId') ?? ''

  const [tipo, setTipo] = useState(equipamentoDaUrl ? 'DEVOLUCAO' : '')
  const [equipamentoId, setEquipamentoId] = useState(equipamentoDaUrl)
  const [destinoId, setDestinoId] = useState('')
  const [justificativa, setJustificativa] = useState('')
  const [meus, setMeus] = useState([])
  const [criada, setCriada] = useState(null)
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(false)

  useEffect(() => {
    api.get('/equipamentos', { params: { size: 100 } })
      .then((r) => setMeus(r.data.content)).catch(() => {})
  }, [])

  if (lerSessao().perfil !== 'COLABORADOR') return <Navigate to="/" replace />

  // Devolução e transferência são de equipamentos que já estão comigo (lista).
  // Reserva e empréstimo são de equipamentos em estoque: o backend não lista esses
  // para o colaborador, então aqui se informa o ID do equipamento.
  const doMeuAcervo = tipo === 'DEVOLUCAO' || tipo === 'TRANSFERENCIA'

  function mudarTipo(valor) {
    setTipo(valor)
    setEquipamentoId('')
    setDestinoId('')
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')
    setCarregando(true)
    try {
      const r = await api.post('/movimentacoes', {
        equipamentoId: Number(equipamentoId),
        tipo,
        usuarioDestinoId: tipo === 'TRANSFERENCIA' ? Number(destinoId) : null,
        justificativa: justificativa || null,
      })
      setCriada(r.data)
    } catch (e) {
      const s = e.response?.status
      if (s === 409) setErro('Você já tem uma solicitação igual pendente, ou o equipamento não está disponível.')
      else if (s === 403) setErro('Você só pode devolver ou transferir equipamentos que estão com você.')
      else if (s === 404) setErro('Equipamento ou usuário de destino não encontrado.')
      else if (s === 400) setErro('Confira os dados. O destino deve ser outro colaborador.')
      else setErro('Não foi possível enviar a solicitação.')
    } finally {
      setCarregando(false)
    }
  }

  // Tela 20: solicitação enviada
  if (criada) {
    const eq = meus.find((m) => m.id === criada.equipamentoId)
    return (
      <>
        <h2>SOLICITAÇÃO ENVIADA</h2>
        <p className="subtitulo">Solicitação realizada com sucesso</p>
        <div className="bloco">
          {[
            ['NÚMERO', criada.id],
            ['EQUIPAMENTO', eq ? `${eq.tipo} ${eq.numeroSerie ?? ''}` : `#${criada.equipamentoId}`],
            ['TIPO', TIPOS[criada.tipo]],
            ['STATUS', criada.statusAprovacao],
            ['DATA', formatarData(criada.criadoEm)],
          ].map(([r, v]) => <div className="linha-dado" key={r}><h3>{r}</h3><p>{v}</p></div>)}
        </div>
        <div className="botoes">
          <button type="button" className="botao-claro" onClick={() => { setCriada(null); mudarTipo('') }}>NOVA SOLICITAÇÃO</button>
          <button type="button" className="botao-entrar" onClick={() => navigate('/movimentacoes')}>VER MINHAS MOVIMENTAÇÕES</button>
        </div>
      </>
    )
  }

  return (
    <form className="formulario largo" onSubmit={handleSubmit}>
      <h2>NOVA SOLICITAÇÃO</h2>
      <p className="subtitulo">Preencha os dados da solicitação</p>

      <label htmlFor="tipo">Tipo de solicitação</label>
      <select id="tipo" value={tipo} onChange={(e) => mudarTipo(e.target.value)} required>
        <option value="">Selecione</option>
        {Object.entries(TIPOS).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
      </select>

      {tipo && (
        <>
          <label htmlFor="equip">Equipamento</label>
          {doMeuAcervo ? (
            <select id="equip" value={equipamentoId} onChange={(e) => setEquipamentoId(e.target.value)} required>
              <option value="">Selecione um dos meus equipamentos</option>
              {meus.map((m) => (
                <option key={m.id} value={m.id}>{m.tipo} - {m.modelo} ({m.numeroSerie ?? 'sem série'})</option>
              ))}
            </select>
          ) : (
            <input id="equip" type="number" min="1" placeholder="ID do equipamento em estoque"
              value={equipamentoId} onChange={(e) => setEquipamentoId(e.target.value)} required />
          )}
        </>
      )}

      {tipo === 'TRANSFERENCIA' && (
        <>
          <label htmlFor="destino">Novo responsável</label>
          <input id="destino" type="number" min="1" placeholder="ID do colaborador que vai receber"
            value={destinoId} onChange={(e) => setDestinoId(e.target.value)} required />
        </>
      )}

      <label htmlFor="just">Justificativa</label>
      <textarea id="just" rows={3} maxLength={500} placeholder="Descreva o motivo (opcional)"
        value={justificativa} onChange={(e) => setJustificativa(e.target.value)} />

      {erro && <p className="mensagem-erro">{erro}</p>}

      <div className="botoes">
        <button type="button" className="botao-claro" onClick={() => navigate('/')}>CANCELAR</button>
        <button type="submit" className="botao-entrar" disabled={carregando || !tipo}>
          {carregando ? 'ENVIANDO...' : 'ENVIAR SOLICITAÇÃO'}
        </button>
      </div>
    </form>
  )
}
