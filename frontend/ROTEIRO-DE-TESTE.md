# Roteiro de teste do frontend

Pré-requisitos: backend rodando (porta 8080), banco criado, técnico inicial
configurado (BOOTSTRAP_TECNICO_*), SMTP configurado (só para o teste 2).

    cd frontend
    npm install
    npm run dev      # abrir http://localhost:5173

## 1. Login e sessão
- [ ] Senha errada mostra "E-mail ou senha incorretos."
- [ ] Login do técnico abre o "Painel do Técnico"
- [ ] F5 na página mantém logado; botão SAIR (em [PERFIL]) volta ao login

## 2. Recuperação de senha (precisa de SMTP)
- [ ] "esqueci minha senha" -> informar e-mail -> chega código por e-mail
- [ ] "já tenho o código" -> colar código + nova senha -> login com a nova senha
- [ ] Reutilizar o mesmo código deve dar "Código inválido ou expirado."

## 3. Usuários (como técnico)
- [ ] Cadastrar Usuário: criar 1 colaborador (ex.: colab1@teste.com) e 1 segundo (colab2)
- [ ] Repetir o e-mail mostra "Este e-mail já está cadastrado."
- [ ] [PERFIL] > ALTERAR SENHA com senha atual errada mostra erro

- [ ] Usuários (aba do técnico): lista todos, filtra por nome/perfil, exclui um colaborador (o próprio técnico aparece como "(você)")

## 4. Equipamentos (como técnico)
- [ ] Registro: criar um equipamento SEM usuário (fica EM ESTOQUE) e outro COM colaborador (EM USO)
- [ ] Nº de série repetido mostra erro de duplicidade
- [ ] Equipamento: filtros (tipo, estado, nº de série) e paginação
- [ ] VER: dados + histórico; [EDITAR] salva; [ALTERAR USUÁRIO] troca o colaborador
- [ ] [EXCLUIR] só funciona em equipamento em estoque e sem usuário

## 5. Movimentações (como colaborador, depois como técnico)
Colaborador:
- [ ] Meus Equipamentos mostra só os dele; VER abre detalhes
- [ ] Nova Solicitação DEVOLUÇÃO de um equipamento dele (dois cliques iguais = erro de pendente repetida)
- [ ] Nova Solicitação EMPRÉSTIMO informando o ID de um equipamento em estoque
- [ ] Nova Solicitação TRANSFERÊNCIA informando o ID de outro colaborador
- [ ] Minhas Movimentações lista as pendentes; Meu Histórico lista as decididas
Técnico:
- [ ] Movimentações lista as pendentes; VER > APROVAR (estado do equipamento muda)
- [ ] Outra pendente > REPROVAR com justificativa
- [ ] Movimentações: o filtro de status (pendentes/aprovadas/reprovadas) só afeta esta tela
- [ ] Histórico (diferente de Movimentações): mostra cadastros, alterações, solicitações, aprovações e reprovações, com filtro por ação e busca
- [ ] Colaborador vê o resultado em Meu Histórico

## 6. Permissões
- [ ] Colaborador abrindo /registro ou /usuarios/novo é levado ao início
- [ ] Token vencido (2h) ou apagado volta ao login
