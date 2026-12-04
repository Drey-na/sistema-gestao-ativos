import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api'
import { lerSessao } from '../sessao'
import { ESTADOS } from '../rotulos'

// Serve para o técnico (todos os equipamentos) e para o colaborador (só os dele):
// quem decide isso é o backend, pelo token.
export default function Equipamentos() {
  const tecnico = lerSessao().perfil === 'TECNICO'
  const [tipo, setTipo] = useState('')
  const [estado, setEstado] = useState('')
  const [busca, setBusca] = useState('')
  const [pagina, setPagina] = useState(0)
  const [dados, setDados] = useState(null)
  const [erro, setErro] = useState('')

  // Refaz a busca sempre que um filtro ou a página mudar
  useEffect(() => {
    const params = { page: pagina, size: 10 }
    if (tipo) params.tipo = tipo
    if (estado) params.estado = estado
    if (busca) params.numeroSerie = busca

    api.get('/equipamentos', { params })
      .then((r) => { setDados(r.data); setErro('') })
      .catch(() => setErro('Não foi possível carregar os equipamentos.'))
  }, [tipo, estado, busca, pagina])

  function filtrar(setter) {
    return (e) => { setter(e.target.value); setPagina(0) }
  }

  const lista = dados?.content ?? []

  return (
    <>
      <h2>{tecnico ? 'EQUIPAMENTOS' : 'MEUS EQUIPAMENTOS'}</h2>

      <div className="filtros">
        <input placeholder="Tipo (ex.: Notebook)" value={tipo} onChange={filtrar(setTipo)} />
        <select value={estado} onChange={filtrar(setEstado)}>
          <option value="">Todos os estados</option>
          {Object.entries(ESTADOS).map(([valor, texto]) => (
            <option key={valor} value={valor}>{texto}</option>
          ))}
        </select>
        <input placeholder="Buscar nº de série" value={busca} onChange={filtrar(setBusca)} />
      </div>

      {erro && <p className="mensagem-erro">{erro}</p>}

      <table className="tabela">
        <thead>
          <tr><th>Nº SÉRIE</th><th>TIPO</th><th>MODELO</th><th>ESTADO</th><th>AÇÃO</th></tr>
        </thead>
        <tbody>
          {lista.map((e) => (
            <tr key={e.id}>
              <td>{e.numeroSerie ?? '—'}</td>
              <td>{e.tipo}</td>
              <td>{e.modelo}</td>
              <td>{ESTADOS[e.estadoAtual]}</td>
              <td><Link className="link-tabela" to={`/equipamentos/${e.id}`}>[VER]</Link></td>
            </tr>
          ))}
          {dados && lista.length === 0 && (
            <tr><td colSpan={5}>Nenhum equipamento encontrado.</td></tr>
          )}
        </tbody>
      </table>

      <div className="paginacao">
        <button type="button" className="link-acao" disabled={pagina === 0}
          onClick={() => setPagina(pagina - 1)}>[ &lt; ANTERIOR ]</button>
        <span>página {pagina + 1} de {Math.max(dados?.totalPages ?? 1, 1)}</span>
        <button type="button" className="link-acao"
          disabled={!dados || pagina + 1 >= dados.totalPages}
          onClick={() => setPagina(pagina + 1)}>[ PRÓXIMO &gt; ]</button>
      </div>
    </>
  )
}
