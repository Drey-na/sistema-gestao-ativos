# Sistema de Gestão de Ativos (SGA)

Sistema de Gestão de Ativos desenvolvido como projeto acadêmico, com o objetivo de gerenciar usuários, equipamentos e movimentações de ativos de forma organizada e segura.

## Tecnologias utilizadas

- Java 25
- Spring Boot
- PostgreSQL
- Spring Data JPA
- Maven
- Spring Security

## Funcionalidades implementadas

- Cadastro de usuários
- Listagem de usuários com paginação
- Busca de usuários por ID e e-mail
- Filtros por nome, e-mail e perfil
- Atualização de dados cadastrais
- Exclusão de usuários
- Criptografia de senhas com BCrypt

## Funcionalidades em desenvolvimento

- Autenticação com JWT
- Controle de acesso por perfil (Técnico e Colaborador)
- Cadastro e gerenciamento de equipamentos
- Solicitações de movimentação de ativos
- Geração de termos de responsabilidade em PDF
- Histórico de movimentações

## Como executar o projeto

### Pré-requisitos

- Java JDK 25
- PostgreSQL
- Git

### Configuração

1. Clone o repositório.
2. Configure o banco de dados PostgreSQL.
3. Copie `src/main/resources/application.properties.example` para `src/main/resources/application.properties`.
4. Preencha as configurações locais do banco de dados.

### Executar a aplicação

No terminal, dentro da pasta do projeto:

.\mvnw.cmd spring-boot:run

A API estará disponível em:

`http://localhost:8080`

## Situação do projeto

O backend está em desenvolvimento. Novas funcionalidades serão adicionadas progressivamente.