import { ESTADOS } from './rotulos'

// Campos do equipamento que aparecem no "o que mudou": [chave, rótulo, como mostrar o valor]
function camposAcompanhados(nomeUsuario) {
  return [
    ['tipo', 'Tipo'],
    ['modelo', 'Modelo'],
    ['numeroSerie', 'Nº de série'],
    ['fornecedor', 'Fornecedor'],
    ['estadoAtual', 'Estado', (v) => ESTADOS[v]],
    ['tecnicoResponsavelId', 'Técnico responsável', nomeUsuario],
    ['usuarioAtualId', 'Usuário atual', nomeUsuario],
  ]
}

// Compara duas revisões do histórico e devolve só o que mudou: [{ campo, de, para }].
// Sem `anterior` (cadastro), lista todos os campos preenchidos.
export function descreverMudancas(anterior, atual, nomeUsuario) {
  const mostrar = (valor, formatar = (v) => v) => (valor == null ? '—' : formatar(valor))

  return camposAcompanhados(nomeUsuario)
    .filter(([chave]) => (anterior ? anterior[chave] !== atual[chave] : atual[chave] != null))
    .map(([chave, rotulo, formatar]) => ({
      campo: rotulo,
      de: anterior ? mostrar(anterior[chave], formatar) : '—',
      para: mostrar(atual[chave], formatar),
    }))
}
