import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import api from '../api'
import { lerSessao } from '../sessao'
import { ESTADOS, formatarData } from '../rotulos'

export default function EquipamentoDetalhe() {
  const { id } = useParams()
  const navigate = useNavigate()
  const tecnico = lerSessao().perfil === 'TECNICO'
  const [eq, setEq] = useState(null)
  const [historico, setHistorico] = useState([])
  const [colaboradores, setColaboradores] = useState(null) // null = painel fechado
  const [novoUsuario, setNovoUsuario] = useState('')
  const [erro, setErro] = useState('')

  useEffect(() => {
    api.get(`/equipamentos/${id}`)
      .then((r) => setEq(r.data))
      .catch(() => setErro('Equipamento não encontrado ou sem permissão para vê-lo.'))

    // O histórico (auditoria) só existe para o técnico
    if (tecnico) {
      api.get(`/auditoria/equipamentos/${id}`)
        .then((r) => setHistorico(r.data))
        .catch(() => setHistorico([]))
    }
  }, [id, tecnico])

  function abrirAlteracao() {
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
      setEq(r.data)
      setColaboradores(null)
      setNovoUsuario('')
    } catch {
      setErro('Não foi possível alterar o usuário do equipamento.')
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

  const linhas = eq && [
    ['Nº SÉRIE', eq.numeroSerie ?? '—'],
    ['TIPO', eq.tipo],
    ['MODELO', eq.modelo],
    ['FORNECEDOR', eq.fornecedor ?? '—'],
    ['ESTADO', ESTADOS[eq.estadoAtual]],
    ['USUÁRIO ATUAL', eq.usuarioAtualNome ?? '—'],
    ['RESPONSÁVEL', eq.tecnicoResponsavelNome],
    ['CADASTRADO EM', formatarData(eq.criadoEm)],
  ]

  return (
    <>
      <h2>DETALHES DO EQUIPAMENTO</h2>
      {erro && <p className="mensagem-erro">{erro}</p>}

      {eq && (
        <div className="bloco">
          {linhas.map(([rotulo, valor]) => (
            <div className="linha-dado" key={rotulo}><h3>{rotulo}</h3><p>{valor}</p></div>
          ))}

          <div className="linha-dado">
            <h3>AÇÃO</h3>
            <p>
              {tecnico ? (
                <>
                  <Link className="link-tabela" to={`/equipamentos/${id}/editar`}>[EDITAR]</Link>{' '}
                  <button type="button" className="link-acao inline" onClick={abrirAlteracao}>[ALTERAR USUÁRIO]</button>{' '}
                  <button type="button" className="link-acao inline" onClick={excluir}>[EXCLUIR]</button>
                </>
              ) : (
                <Link className="link-tabela" to={`/solicitacao/nova?equipamentoId=${id}`}>[SOLICITAR MOVIMENTAÇÃO]</Link>
              )}
            </p>
          </div>
        </div>
      )}

      {colaboradores && (
        <form className="formulario largo" onSubmit={salvarUsuario}>
          <label htmlFor="novoUsuario">Novo usuário atual</label>
          <select id="novoUsuario" value={novoUsuario} onChange={(e) => setNovoUsuario(e.target.value)} required>
            <option value="">Selecione o colaborador</option>
            {colaboradores.map((u) => <option key={u.id} value={u.id}>{u.nome}</option>)}
          </select>
          <div className="botoes">
            <button type="button" className="botao-claro" onClick={() => setColaboradores(null)}>CANCELAR</button>
            <button type="submit" className="botao-entrar">SALVAR</button>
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
        <button type="button" className="botao-claro" onClick={() => navigate('/equipamentos')}>VOLTAR</button>
      </div>
    </>
  )
}
