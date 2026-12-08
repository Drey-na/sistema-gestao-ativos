import api from './api'

// A movimentação só traz ids. Aqui buscamos os nomes para mostrar na tela.
// O colaborador só enxerga os próprios equipamentos e não consulta outros usuários,
// então onde não der para descobrir o nome, mostramos "#id".
export async function carregarNomes(movs, tecnico, eu) {
  const equip = {}
  const usr = { [eu.id]: eu.nome }
  const eqIds = [...new Set(movs.map((m) => m.equipamentoId))]
  const usIds = tecnico
    ? [...new Set(movs.flatMap((m) => [m.solicitanteId, m.usuarioDestinoId, m.tecnicoAprovadorId]).filter(Boolean))]
    : []

  await Promise.all([
    ...eqIds.map((id) =>
      api.get(`/equipamentos/${id}`).then((r) => { equip[id] = r.data }).catch(() => {})),
    ...usIds.filter((id) => !usr[id]).map((id) =>
      api.get(`/usuarios/${id}`).then((r) => { usr[id] = r.data.nome }).catch(() => {})),
  ])
  return { equip, usr }
}

export function nomeEquip(nomes, id) {
  const e = nomes.equip[id]
  return e ? `${e.tipo} ${e.numeroSerie ?? ''}`.trim() : `Equipamento #${id}`
}

export function nomeUsr(nomes, id) {
  return id ? (nomes.usr[id] ?? `Usuário #${id}`) : '—'
}
