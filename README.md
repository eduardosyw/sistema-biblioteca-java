# 📚 Sistema de Biblioteca

Sistema para gerenciar **livros, usuários, empréstimos e multas**, feito em **Java 17** com **PostgreSQL** (JDBC puro) e front-end em HTML/CSS/JavaScript.

| Livros | Empréstimos | Multas |
|---|---|---|
| ![Livros](docs/tela-livros.png) | ![Empréstimos](docs/tela-emprestimos.png) | ![Multas](docs/tela-multas.png) |

## Funcionalidades

- Cadastro de livros (com quantidade de exemplares) e de usuários (aluno ou professor).
- Empréstimo com prazo e limite por perfil: **aluno**, 14 dias e até 3 livros; **professor**, 30 dias e até 5 livros.
- Devolução com **multa automática** de R$ 1,00 por dia de atraso.
- Bloqueio de empréstimo para quem tem multa pendente e para livros sem exemplar disponível.

## Tecnologias

Java 17 · Maven · PostgreSQL 16 · JDBC + HikariCP · Javalin · HTML/CSS/JS · JUnit 5 · Mockito · Docker

## Destaques técnicos

- **Camadas:** `controller` → `service` → `repository` → PostgreSQL, com as entidades em `model`. Só o `repository` contém SQL.
- **Herança:** `Usuario` é abstrata; `Aluno` e `Professor` definem o próprio prazo e limite, sem `if (tipo == ...)` espalhado pelo código.
- **Encapsulamento:** o `Livro` só altera os exemplares por `emprestar()` e `devolver()`, que garantem as regras.
- **Interfaces:** os services dependem de interfaces de repositório, por isso são testados sem banco.
- **Exceções próprias:** `LivroIndisponivelException`, `UsuarioComMultaPendenteException` e outras, convertidas em respostas HTTP com mensagens claras.
- **SQL:** chaves estrangeiras, `UNIQUE`, `CHECK` e consultas com `JOIN` de até 4 tabelas ([consultas.sql](database/consultas.sql)).
- **Transações:** empréstimo e devolução são atômicos, e `SELECT ... FOR UPDATE` impede que dois pedidos simultâneos levem o último exemplar.

```mermaid
erDiagram
    USUARIO    ||--o{ EMPRESTIMO : faz
    LIVRO      ||--o{ EMPRESTIMO : "é emprestado em"
    EMPRESTIMO ||--o| MULTA      : "pode gerar"
```

## Como rodar

Pré-requisitos: **Java 17+** e **Docker**. Não é preciso instalar o Maven: o projeto usa o Maven Wrapper.

```bash
docker compose up -d                # sobe o PostgreSQL com tabelas e dados de exemplo
./mvnw package                      # no Windows: mvnw.cmd package
java -jar target/biblioteca.jar
```

Acesse **http://localhost:7070**.

Sem Docker, crie o banco `biblioteca` (usuário e senha `biblioteca`) e rode `database/schema.sql` e `database/dados.sql`. A conexão pode ser alterada pelas variáveis `DB_URL`, `DB_USER`, `DB_PASSWORD` e `PORT`.

Nos dados de exemplo, **Bruno** tem multa pendente e é bloqueado ao tentar um empréstimo, e **Diego** está com um livro atrasado, cuja devolução gera uma multa.

## Testes

```bash
./mvnw test
```

## API

| Recurso | Rotas |
|---|---|
| Livros e usuários | `GET` e `POST` em `/api/livros` e `/api/usuarios`; `DELETE` em `/api/livros/{id}` e `/api/usuarios/{id}` |
| Empréstimos | `GET /api/emprestimos?apenasAtivos=true`, `POST /api/emprestimos`, `POST /api/emprestimos/{id}/devolucao` |
| Multas | `GET /api/multas`, `POST /api/multas/{id}/pagamento` |
