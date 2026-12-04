// Moldura das telas de fora do sistema (login, esqueci senha, redefinir senha)
export default function LayoutAuth({ children }) {
  return (
    <div className="pagina">
      <header className="topo">
        <h1>GESTÃO DE ATIVOS</h1>
        <button className="ajuda" type="button">?</button>
      </header>
      <main className="conteudo">
        {children}
        <section className="imagem">
          <p>[ Imagem representativa ]</p>
        </section>
      </main>
      <footer className="rodape">
        <p>versionamento - última atualização - rodapé</p>
      </footer>
    </div>
  )
}
