import { Link, NavLink, Navigate, Outlet } from 'react-router-dom'
import { lerSessao } from '../sessao'

// rota: null = tela que ainda vamos construir (aparece apagada)
const MENU_TECNICO = [
  { titulo: 'Registro', desc: 'Cadastrar um novo item', rota: '/registro' },
  { titulo: 'Cadastrar Usuário', desc: 'Cadastrar um novo usuário', rota: '/usuarios/novo' },
  { titulo: 'Usuários', desc: 'Consultar e administrar usuários', rota: '/usuarios', end: true },
  { titulo: 'Equipamento', desc: 'Consultar e administrar cadastros', rota: '/equipamentos' },
  { titulo: 'Movimentações', desc: 'Analisar solicitações pendentes', rota: '/movimentacoes' },
  { titulo: 'Histórico', desc: 'Consultar registros e eventos', rota: '/historico' },
]

const MENU_COLABORADOR = [
  { titulo: 'Meus Equipamentos', desc: 'Consultar meus ativos', rota: '/equipamentos' },
  { titulo: 'Minhas Movimentações', desc: 'Acompanhar solicitações', rota: '/movimentacoes' },
  { titulo: 'Meu Histórico', desc: 'Ver meus registros', rota: '/historico' },
]

// Moldura de todas as telas internas: topo + menu lateral + área da tela (Outlet)
export default function Painel() {
  const sessao = lerSessao()
  if (!sessao) return <Navigate to="/login" replace />

  const tecnico = sessao.perfil === 'TECNICO'
  const menu = tecnico ? MENU_TECNICO : MENU_COLABORADOR

  return (
    <div className="pagina">
      <header className="topo">
        <h1>GESTÃO DE ATIVOS</h1>
        <Link className="link-perfil" to="/perfil">[ PERFIL ]</Link>
      </header>

      <div className="painel">
        <nav className="menu">
          <h2>{tecnico ? 'PAINEL DO TÉCNICO' : 'PAINEL DO COLABORADOR'}</h2>
          {menu.map((item) =>
            item.rota ? (
              <NavLink
                key={item.titulo}
                to={item.rota}
                end={item.end}
                className={({ isActive }) => 'menu-item' + (isActive ? ' ativo' : '')}
              >
                <strong>{item.titulo}</strong>
                <small>{item.desc}</small>
              </NavLink>
            ) : (
              <div key={item.titulo} className="menu-item desabilitado">
                <strong>{item.titulo}</strong>
                <small>em breve</small>
              </div>
            ),
          )}
        </nav>

        <section className="cartao">
          <Outlet />
        </section>
      </div>

      <footer className="rodape">
        <p>versionamento - última atualização - rodapé</p>
      </footer>
    </div>
  )
}
