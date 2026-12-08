// Textos amigáveis para os valores que o backend devolve
export const ESTADOS = {
  EM_ESTOQUE: 'EM ESTOQUE',
  EM_USO: 'EM USO',
  EM_MANUTENCAO: 'EM MANUTENÇÃO',
  RESERVADO: 'RESERVADO',
}

export function formatarData(iso) {
  return iso ? new Date(iso).toLocaleString('pt-BR') : '—'
}

export const TIPOS = {
  RESERVA: 'RESERVA',
  EMPRESTIMO: 'EMPRÉSTIMO',
  DEVOLUCAO: 'DEVOLUÇÃO',
  TRANSFERENCIA: 'TRANSFERÊNCIA',
}
