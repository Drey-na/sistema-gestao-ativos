import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import Painel from './componentes/Painel'
import Login from './telas/Login'
import EsqueciSenha from './telas/EsqueciSenha'
import RedefinirSenha from './telas/RedefinirSenha'
import Dashboard from './telas/Dashboard'
import RegistroUsuario from './telas/RegistroUsuario'
import Perfil from './telas/Perfil'
import Equipamentos from './telas/Equipamentos'
import EquipamentoDetalhe from './telas/EquipamentoDetalhe'
import RegistroEquipamento from './telas/RegistroEquipamento'
import ListaMovimentacoes from './telas/ListaMovimentacoes'
import MovimentacaoDetalhe from './telas/MovimentacaoDetalhe'
import NovaSolicitacao from './telas/NovaSolicitacao'
import ListaUsuarios from './telas/ListaUsuarios'
import HistoricoGeral from './telas/HistoricoGeral'
import AlteracaoDetalhe from './telas/AlteracaoDetalhe'
import { lerSessao } from './sessao'

// Histórico: o técnico vê o diário geral; o colaborador vê as próprias solicitações decididas
function Historico() {
  return lerSessao()?.perfil === 'TECNICO' ? <HistoricoGeral /> : <ListaMovimentacoes modo="historico" />
}

// Mapa do site: cada endereço (URL) abre uma tela
export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/esqueci-senha" element={<EsqueciSenha />} />
        <Route path="/redefinir-senha" element={<RedefinirSenha />} />

        {/* Telas internas: ficam dentro do Painel (topo + menu lateral) */}
        <Route element={<Painel />}>
          <Route index element={<Dashboard />} />
          <Route path="usuarios/novo" element={<RegistroUsuario />} />
          <Route path="perfil" element={<Perfil />} />
          <Route path="registro" element={<RegistroEquipamento />} />
          <Route path="equipamentos" element={<Equipamentos />} />
          <Route path="equipamentos/:id" element={<EquipamentoDetalhe />} />
          <Route path="equipamentos/:id/editar" element={<RegistroEquipamento />} />
          <Route path="movimentacoes" element={<ListaMovimentacoes modo="pendentes" />} />
          <Route path="movimentacoes/:id" element={<MovimentacaoDetalhe />} />
          <Route path="historico" element={<Historico />} />
          <Route path="historico/solicitacao/:id" element={<MovimentacaoDetalhe />} />
          <Route path="historico/alteracao" element={<AlteracaoDetalhe />} />
          <Route path="usuarios" element={<ListaUsuarios />} />
          <Route path="solicitacao/nova" element={<NovaSolicitacao />} />
        </Route>

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}
