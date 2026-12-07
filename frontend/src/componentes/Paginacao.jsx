// Botões "anterior / próximo" usados em todas as listas
export default function Paginacao({ pagina, totalPaginas, onMudar }) {
  return (
    <div className="paginacao">
      <button type="button" className="link-acao" disabled={pagina === 0}
        onClick={() => onMudar(pagina - 1)}>[ &lt; ANTERIOR ]</button>
      <span>página {pagina + 1} de {Math.max(totalPaginas, 1)}</span>
      <button type="button" className="link-acao" disabled={pagina + 1 >= totalPaginas}
        onClick={() => onMudar(pagina + 1)}>[ PRÓXIMO &gt; ]</button>
    </div>
  )
}
