import { useEffect, useState } from 'react'
import { Navigate, useNavigate, useParams } from 'react-router-dom'
import api from '../api'
import { lerSessao } from '../sessao'
import { ESTADOS } from '../rotulos'

export default function RegistroEquipamento() {
  const sessao = lerSessao()
  const navigate = useNavigate()
  const { id } = useParams()
  const edicao = Boolean(id) // com id na URL = editando um equipamento existente
  const [tipo, setTipo] = useState('')
  const [modelo, setModelo] = useState('')
  const [numeroSerie, setNumeroSerie] = useState('')
  const [fornecedor, setFornecedor] = useState('')
  const [usuarioAtualId, setUsuarioAtualId] = useState('')
  const [tecnicoId, setTecnicoId] = useState(String(sessao.id ?? ''))
  const [tecnicos, setTecnicos] = useState([])
  const [colaboradores, setColaboradores] = useState([])
  const [criado, setCriado] = useState(null)
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(false)

  // Carrega as listas dos dois selects
  useEffect(() => {
    api.get('/usuarios', { params: { perfil: 'TECNICO', size: 100 } })
      .then((r) => setTecnicos(r.data.content)).catch(() => {})
    api.get('/usuarios', { params: { perfil: 'COLABORADOR', size: 100 } })
      .then((r) => setColaboradores(r.data.content)).catch(() => {})
  }, [])

  useEffect(() => {
    if (!id) return
    api.get(`/equipamentos/${id}`).then((r) => {
      setTipo(r.data.tipo); setModelo(r.data.modelo)
      setNumeroSerie(r.data.numeroSerie ?? ''); setFornecedor(r.data.fornecedor ?? '')
      setTecnicoId(String(r.data.tecnicoResponsavelId))
    }).catch(() => setErro('Equipamento não encontrado.'))
  }, [id])

  if (sessao.perfil !== 'TECNICO') return <Navigate to="/" replace />

  function novoCadastro() {
    setTipo(''); setModelo(''); setNumeroSerie(''); setFornecedor('')
    setUsuarioAtualId(''); setCriado(null)
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')
    setCarregando(true)
    try {
      const corpo = {
        tipo,
        modelo,
        numeroSerie: numeroSerie || null,
        fornecedor: fornecedor || null,
        tecnicoResponsavelId: Number(tecnicoId),
      }
      if (edicao) {
        await api.put(`/equipamentos/${id}`, corpo)
        navigate(`/equipamentos/${id}`)
      } else {
        const resposta = await api.post('/equipamentos', {
          ...corpo,
          usuarioAtualId: usuarioAtualId ? Number(usuarioAtualId) : null,
        })
        setCriado(resposta.data)
      }
    } catch (e) {
      if (e.response?.status === 409) setErro('Já existe um equipamento com esse número de série.')
      else if (e.response) setErro('Confira os dados informados.')
      else setErro('Não foi possível conectar ao servidor.')
    } finally {
      setCarregando(false)
    }
  }

  // Tela 4: Cadastro realizado
  if (criado) {
    return (
      <>
        <h2>CADASTRO REALIZADO</h2>
        <p className="subtitulo">Equipamento cadastrado com sucesso!</p>
        <div className="grade">
          <div className="bloco"><h3>TIPO</h3><p>{criado.tipo}</p></div>
          <div className="bloco"><h3>Nº DE SÉRIE</h3><p>{criado.numeroSerie ?? '—'}</p></div>
        </div>
        <div className="bloco"><h3>ESTADO</h3><p>{ESTADOS[criado.estadoAtual]}</p></div>
        <div className="botoes">
          <button type="button" className="botao-secundario" onClick={() => navigate(`/equipamentos/${criado.id}`)}>VER EQUIPAMENTO</button>
          <button type="button" className="botao-principal" onClick={novoCadastro}>NOVO CADASTRO</button>
        </div>
      </>
    )
  }

  return (
    <form className="formulario largo" onSubmit={handleSubmit}>
      <h2>{edicao ? 'EDITAR EQUIPAMENTO' : 'REGISTRO DE EQUIPAMENTO'}</h2>
      <p className="subtitulo">Preencha os dados do novo equipamento</p>

      <label htmlFor="tipo">Tipo</label>
      <input id="tipo" placeholder="ex.: Notebook" value={tipo} maxLength={80}
        onChange={(e) => setTipo(e.target.value)} required />

      <label htmlFor="modelo">Modelo</label>
      <input id="modelo" placeholder="ex.: Dell Latitude" value={modelo} maxLength={100}
        onChange={(e) => setModelo(e.target.value)} required />

      <label htmlFor="serie">Nº de série</label>
      <input id="serie" placeholder="opcional" value={numeroSerie} maxLength={100}
        onChange={(e) => setNumeroSerie(e.target.value)} />

      <label htmlFor="fornecedor">Fornecedor</label>
      <input id="fornecedor" placeholder="opcional" value={fornecedor} maxLength={150}
        onChange={(e) => setFornecedor(e.target.value)} />

      {!edicao && (
        <>
          <label htmlFor="usuarioAtual">Usuário atual</label>
          <select id="usuarioAtual" value={usuarioAtualId} onChange={(e) => setUsuarioAtualId(e.target.value)}>
            <option value="">Nenhum (vai para o estoque)</option>
            {colaboradores.map((u) => <option key={u.id} value={u.id}>{u.nome}</option>)}
          </select>
        </>
      )}

      <label htmlFor="tecnico">Técnico responsável</label>
      <select id="tecnico" value={tecnicoId} onChange={(e) => setTecnicoId(e.target.value)} required>
        <option value="">Selecione</option>
        {tecnicos.map((u) => <option key={u.id} value={u.id}>{u.nome}</option>)}
      </select>

      {!edicao && (
        <p className="subtitulo">
          Estado: {usuarioAtualId ? 'EM USO' : 'EM ESTOQUE'} (definido automaticamente)
        </p>
      )}

      {erro && <p className="mensagem-erro">{erro}</p>}

      <div className="botoes">
        <button type="button" className="botao-secundario" onClick={() => navigate(edicao ? `/equipamentos/${id}` : '/')}>CANCELAR</button>
        <button type="submit" className="botao-principal" disabled={carregando}>
          {carregando ? 'SALVANDO...' : 'SALVAR'}
        </button>
      </div>
    </form>
  )
}
