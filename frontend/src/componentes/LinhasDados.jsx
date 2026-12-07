// Caixa de detalhes: uma linha "RÓTULO  valor" para cada par de `linhas`.
// O que for colocado dentro da tag (children) aparece no fim da caixa.
export default function LinhasDados({ linhas, children }) {
  return (
    <div className="bloco">
      {linhas.map(([rotulo, valor]) => (
        <div className="linha-dado" key={rotulo}><h3>{rotulo}</h3><p>{valor}</p></div>
      ))}
      {children}
    </div>
  )
}
