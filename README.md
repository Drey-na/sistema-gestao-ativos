# Sistema de Gestão de Ativos (SGA)

Sistema acadêmico para gerenciar usuários, equipamentos e movimentações de ativos de uma organização. O projeto contém uma API REST em Java com Spring Boot e uma interface web em React.

## Funcionalidades

### Usuários e autenticação

- Login com token JWT e autorização por perfil: `TECNICO` e `COLABORADOR`.
- Cadastro, consulta, atualização e exclusão de usuários.
- Alteração e recuperação de senha por e-mail.
- Armazenamento de senhas com BCrypt.

### Equipamentos

- Cadastro, consulta, atualização e exclusão de equipamentos.
- Alocação e liberação de equipamentos por técnicos.
- Colaboradores consultam os equipamentos atribuídos a eles.

### Movimentações

- Colaboradores solicitam reserva, empréstimo, devolução ou transferência.
- Técnicos aprovam ou reprovam as solicitações.

### Auditoria e banco de dados

- Hibernate Envers registra alterações em usuários, equipamentos e movimentações.
- Flyway aplica e versiona as migrações do banco PostgreSQL.

## Tecnologias

### Backend

- Java 25
- Spring Boot 4
- Spring Web MVC
- Spring Data JPA e Hibernate
- Spring Security e JWT
- Bean Validation
- Spring Mail
- Hibernate Envers
- Flyway
- PostgreSQL
- Maven

### Frontend

- React
- Vite
- React Router
- Axios
- JavaScript

## Estrutura do projeto

```text
sistema/
├── src/                 # Código e recursos do backend
├── frontend/            # Aplicação React
├── pom.xml              # Dependências e configuração Maven
└── README.md
```

## Pré-requisitos

- JDK 25
- PostgreSQL
- Node.js e npm
- Git

O projeto inclui o Maven Wrapper, então não é necessário instalar o Maven separadamente.

## Configuração do backend

1. Crie um banco PostgreSQL vazio, por exemplo, `sistema_ativos`.
2. Na raiz do projeto, copie o arquivo de exemplo:

   **PowerShell:**

   ```powershell
   Copy-Item .\src\main\resources\application.properties.example .\src\main\resources\application.properties
   ```

   **Linux ou macOS:**

   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```

3. Abra `application.properties` e informe os dados locais do PostgreSQL, o nome do banco e a chave secreta JWT.
4. Configure as credenciais SMTP para o envio de e-mails de recuperação de senha. Para Gmail, use uma senha de app.
5. Não envie `application.properties`, senhas, chaves JWT ou credenciais de e-mail ao GitHub.

A chave JWT pode ser gerada no PowerShell com:

```powershell
$b = New-Object byte[] 32; $r = [System.Security.Cryptography.RandomNumberGenerator]::Create(); $r.GetBytes($b); [Convert]::ToBase64String($b); $r.Dispose()
```

### Primeiro usuário técnico

Se ainda não houver um usuário `TECNICO` no banco, o inicializador pode criá-lo na primeira execução. Defina os dados no mesmo terminal em que iniciará o backend.

**PowerShell:**

```powershell
$env:BOOTSTRAP_TECNICO_NOME="Nome do Técnico"
$env:BOOTSTRAP_TECNICO_EMAIL="tecnico@exemplo.com"
$env:BOOTSTRAP_TECNICO_SENHA="uma-senha-local"
```

Se já houver um técnico no banco, o inicializador não cria nem altera a conta.

## Iniciar o backend

Na raiz do projeto, execute:

**PowerShell:**

```powershell
.\mvnw.cmd clean spring-boot:run
```

**Linux ou macOS:**

```bash
./mvnw clean spring-boot:run
```

O Flyway aplica as migrações disponíveis ao iniciar a aplicação. Em seguida, o Hibernate valida a estrutura do banco. A API fica disponível em:

```text
http://localhost:8080
```

O servidor PostgreSQL e o banco precisam estar ativos; o Flyway cria as tabelas, mas não instala nem inicia o PostgreSQL.

## Iniciar o frontend

Com o backend em execução, abra outro terminal:

```bash
cd frontend
npm install
npm run dev
```

O Vite mostrará o endereço local do frontend, normalmente:

```text
http://localhost:5173
```

O frontend está configurado para enviar as requisições à API em `http://localhost:8080`. O backend também permite a origem local do Vite via CORS.

## Executar os dois módulos

Mantenha dois terminais abertos:

1. Na raiz do projeto, execute o backend com `.\mvnw.cmd clean spring-boot:run`.
2. Na pasta `frontend`, execute `npm run dev`.

Acesse o endereço informado pelo Vite e entre com um usuário cadastrado. Após o login, as requisições autenticadas usam o token JWT.
- O banco precisa existir antes de iniciar a aplicação.
- Não versione `node_modules`, arquivos locais de configuração ou credenciais.
- A geração de documentos PDF não faz parte do escopo implementado.
