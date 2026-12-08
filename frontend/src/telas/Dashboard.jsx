import { Link } from 'react-router-dom'
import { lerSessao } from '../sessao'

export default function Dashboard() {
  const tecnico = lerSessao().perfil === 'TECNICO'

  return (
    <>
      <h2>{tecnico ? 'DASHBOARD TÉCNICO' : 'DASHBOARD COLABORADOR'}</h2>
      <p className="subtitulo">
        {tecnico ? 'Visão geral do painel de acompanhamento' : 'Visão geral dos seus equipamentos e solicitações'}
      </p>

      <div className="grade">
        {tecnico ? (
          <>
            <div className="bloco">
              <h3>VISÃO GERAL</h3>
              <p>Painel central para monitorar cadastros, movimentações e histórico do técnico.</p>
            </div>
            <div className="bloco">
              <h3>ACOMPANHAMENTO</h3>
              <p>Acompanhe solicitações, responsáveis e atualizações recentes do ambiente.</p>
            </div>
          </>
        ) : (
          <>
            <div className="bloco">
              <h3>MEUS EQUIPAMENTOS</h3>
              <p>Consulte os equipamentos sob sua responsabilidade.</p>
            </div>
            <div className="bloco">
              <h3>MINHAS SOLICITAÇÕES</h3>
              <p>Acompanhe suas solicitações de movimentação.</p>
            </div>
          </>
        )}
      </div>

      {!tecnico && (
        <div className="bloco">
          <h3>AÇÕES RÁPIDAS</h3>
          <Link className="link-tabela" to="/solicitacao/nova">[NOVA SOLICITAÇÃO]</Link>
        </div>
      )}

      <div className="botoes">
        <Link className="botao-principal link-botao" to={tecnico ? '/registro' : '/equipamentos'}>
          {tecnico ? 'ACESSAR REGISTRO' : 'VER EQUIPAMENTOS'}
        </Link>
      </div>
    </>
  )
}
