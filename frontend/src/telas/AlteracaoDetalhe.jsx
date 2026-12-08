import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import LinhasDados from '../componentes/LinhasDados'
import { formatarData } from '../rotulos'

// Tela aberta pelo [VER] de um cadastro/alteração no Histórico Geral.
// Os dados vêm prontos da lista (state), igual à tela de detalhes da movimentação.
export default function AlteracaoDetalhe() {
  const { state } = useLocation()
  const navigate = useNavigate()

  if (!state?.evento) return <Navigate to="/historico" replace />
  const { evento, mudancas } = state

  return (
    <>
      <h2>{evento.acao === 'CADASTRO' ? 'DETALHES DO CADASTRO' : 'DETALHES DA ALTERAÇÃO'}</h2>

      <LinhasDados linhas={[
        ['EQUIPAMENTO', evento.equipamento],
        ['AÇÃO', evento.acao],
        ['EXECUTADO POR', evento.usuario],
        ['DATA', formatarData(evento.data)],
      ]}>
        <Link className="link-tabela" to={`/equipamentos/${evento.equipamentoId}`}>[VER EQUIPAMENTO]</Link>
      </LinhasDados>

      <h3 className="titulo-secao">{evento.acao === 'CADASTRO' ? 'DADOS CADASTRADOS' : 'O QUE MUDOU'}</h3>
      <table className="tabela">
        <thead><tr><th>CAMPO</th><th>ANTES</th><th>DEPOIS</th></tr></thead>
        <tbody>
          {mudancas.map((m) => (
            <tr key={m.campo}><td>{m.campo}</td><td>{m.de}</td><td>{m.para}</td></tr>
          ))}
          {mudancas.length === 0 && <tr><td colSpan={3}>Nenhuma diferença nos campos acompanhados.</td></tr>}
        </tbody>
      </table>

      <div className="botoes">
        <button type="button" className="botao-secundario" onClick={() => navigate(-1)}>VOLTAR</button>
      </div>
    </>
  )
}
