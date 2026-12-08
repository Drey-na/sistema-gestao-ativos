import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import api from '../api'
import LinhasDados from '../componentes/LinhasDados'
import { lerSessao } from '../sessao'
import { ESTADOS, formatarData } from '../rotulos'

export default function EquipamentoDetalhe() {
  const { id } = useParams()
  const navigate = useNavigate()
  const tecnico = lerSessao().perfil === 'TECNICO'
  const [eq, setEq] = useState(null)
  const [historico, setHistorico] = useState([])
  const [versao, setVersao] = useState(0) // aumenta a cada alteração, para recarregar o histórico
  const [colaboradores, setColaboradores] = useState(null) // null = painel de troca fechado
  const [novoUsuario, setNovoUsuario] = useState('')
  const [erro, setErro] = useState('')

  useEffect(() => {
    api.get(`/equipamentos/${id}`)
      .then((r) => setEq(r.data))
      .catch(() => setErro('Equipamento não encontrado ou sem permissão para vê-lo.'))
  }, [id])

  // O histórico (auditoria) só existe para o técnico
  useEffect(() => {
    if (!tecnico) return
    api.get(`/auditoria/equipamentos/${id}`)
      .then((r) => setHistorico(r.data))
      .catch(() => setHistorico([]))
  }, [id, tecnico, versao])

  // Depois de alterar o equipamento: mostra o resultado e atualiza o histórico
  function aplicarResultado(equipamento) {
    setEq(equipamento)
    setVersao(versao + 1)
  }

  function abrirTroca() {
    api.get('/usuarios', { params: { perfil: 'COLABORADOR', size: 100 } })
      .then((r) => setColaboradores(r.data.content))
      .catch(() => setErro('Não foi possível carregar os colaboradores.'))
  }

  async function salvarUsuario(event) {
    event.preventDefault()
    setErro('')
    // Sem ninguém e em estoque = primeira alocação; senão, troca de usuário
    const primeira = !eq.usuarioAtualId && eq.estadoAtual === 'EM_ESTOQUE'
    try {
      const r = await api.put(
        `/equipamentos/${id}/${primeira ? 'alocacao-inicial' : 'usuario-atual'}`,
        { usuarioId: Number(novoUsuario) },
      )
      aplicarResultado(r.data)
      setColaboradores(null)
      setNovoUsuario('')
    } catch {
      setErro('Não foi possível alterar o usuário do equipamento.')
    }
  }

  // Tira o usuário atual e devolve o equipamento ao estoque
  // (ex.: o colaborador perdeu o acesso à conta e não consegue pedir a devolução)
  async function liberar() {
    if (!window.confirm('Liberar este equipamento? Ele volta para o estoque, sem usuário atual.')) return
    setErro('')
    try {
      const r = await api.put(`/equipamentos/${id}/liberar`)
      aplicarResultado(r.data)
    } catch (e) {
      setErro([404, 405].includes(e.response?.status)
        ? 'O servidor ainda não tem a função de liberar equipamento (PUT /equipamentos/{id}/liberar).'
        : 'Não foi possível liberar o equipamento.')
    }
  }

  async function excluir() {
    if (!window.confirm('Excluir este equipamento? Não dá para desfazer.')) return
    try {
      await api.delete(`/equipamentos/${id}`)
      navigate('/equipamentos')
    } catch (e) {
      setErro(e.response?.status === 409
        ? 'Só é possível excluir equipamentos em estoque e sem usuário atual.'
        : 'Não foi possível excluir.')
    }
  }

  return (
    <>
      <h2>DETALHES DO EQUIPAMENTO</h2>
      {erro && <p className="mensagem-erro">{erro}</p>}

      {eq && (
        <LinhasDados linhas={[
          ['Nº SÉRIE', eq.numeroSerie ?? '—'],
          ['TIPO', eq.tipo],
          ['MODELO', eq.modelo],
          ['FORNECEDOR', eq.fornecedor ?? '—'],
          ['ESTADO', ESTADOS[eq.estadoAtual]],
          ['USUÁRIO ATUAL', eq.usuarioAtualNome ?? '—'],
          ['RESPONSÁVEL', eq.tecnicoResponsavelNome],
          ['CADASTRADO EM', formatarData(eq.criadoEm)],
        ]}>
          <div className="linha-dado">
            <h3>AÇÃO</h3>
            <p>
              {tecnico ? (
                <>
                  <Link className="link-tabela" to={`/equipamentos/${id}/editar`}>[EDITAR]</Link>{' '}
                  <button type="button" className="link-acao inline" onClick={abrirTroca}>[ALTERAR USUÁRIO]</button>{' '}
                  {eq.usuarioAtualId && (
                    <button type="button" className="link-acao inline" onClick={liberar}>[LIBERAR]</button>
                  )}{' '}
                  <button type="button" className="link-acao inline" onClick={excluir}>[EXCLUIR]</button>
                </>
              ) : (
                <Link className="link-tabela" to={`/solicitacao/nova?equipamentoId=${id}`}>[SOLICITAR MOVIMENTAÇÃO]</Link>
              )}
            </p>
          </div>
        </LinhasDados>
      )}

      {colaboradores && (
        <form className="formulario largo" onSubmit={salvarUsuario}>
          <label htmlFor="novoUsuario">Novo usuário atual</label>
          <select id="novoUsuario" value={novoUsuario} onChange={(e) => setNovoUsuario(e.target.value)} required>
            <option value="">Selecione o colaborador</option>
            {colaboradores.map((u) => <option key={u.id} value={u.id}>{u.nome}</option>)}
          </select>
          <div className="botoes">
            <button type="button" className="botao-secundario" onClick={() => setColaboradores(null)}>CANCELAR</button>
            <button type="submit" className="botao-principal">SALVAR</button>
          </div>
        </form>
      )}

      {tecnico && historico.length > 0 && (
        <>
          <h3 className="titulo-secao">HISTÓRICO</h3>
          <table className="tabela">
            <thead><tr><th>DATA</th><th>ALTERAÇÃO</th><th>ESTADO</th><th>USUÁRIO (ID)</th></tr></thead>
            <tbody>
              {historico.map((h) => (
                <tr key={h.revisao}>
                  <td>{formatarData(h.dataHora)}</td>
                  <td>{h.tipoAlteracao}</td>
                  <td>{ESTADOS[h.estadoAtual] ?? h.estadoAtual}</td>
                  <td>{h.usuarioAtualId ?? '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </>
      )}

      <div className="botoes">
        <button type="button" className="botao-secundario" onClick={() => navigate('/equipamentos')}>VOLTAR</button>
      </div>
    </>
  )
}
