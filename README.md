# 📚 Sistema de Biblioteca

Sistema para gerenciar **livros, usuários, empréstimos e multas**, feito em **Java** com banco **PostgreSQL** e um front-end simples em HTML/CSS/JavaScript.

O objetivo do projeto é mostrar, de forma clara, fundamentos de programação orientada a objetos, arquitetura em camadas, tratamento de exceções e SQL com chaves estrangeiras e `JOIN`.

| Livros | Empréstimos | Multas |
|---|---|---|
| ![Livros](docs/tela-livros.png) | ![Empréstimos](docs/tela-emprestimos.png) | ![Multas](docs/tela-multas.png) |

## O que o sistema faz

- Cadastro e remoção de **livros** (com quantidade de exemplares) e de **usuários** (aluno ou professor).
- **Empréstimo** de livros com prazo e limite que dependem do perfil do usuário.
- **Devolução** de livros; se houver atraso, a **multa** (R$ 1,00 por dia) é gerada automaticamente.
- **Pagamento** de multas.

### Regras de negócio

| Regra | Onde está |
|---|---|
| Aluno: 14 dias de prazo, até 3 livros ao mesmo tempo. Professor: 30 dias, até 5 livros. | `model/Aluno`, `model/Professor` |
| Não é possível emprestar um livro sem exemplares disponíveis. | `model/Livro`, `LivroIndisponivelException` |
| Usuário com multa pendente não pode pegar novos livros. | `service/EmprestimoService` |
| Não é possível devolver duas vezes, nem pagar uma multa duas vezes. | `model/Emprestimo`, `model/Multa` |
| Multa = dias de atraso × R$ 1,00. | `model/Multa` |

## Tecnologias

- **Java 17+** (testado com Java 21) e **Maven**
- **PostgreSQL 16** acessado com **JDBC puro** + pool de conexões (HikariCP), sem ORM, para o SQL ficar visível
- **Javalin**: servidor HTTP leve que expõe a API REST e serve o front-end
- **HTML + CSS + JavaScript** puros no front-end (sem framework)
- **JUnit 5** e **Mockito** nos testes

## Como o projeto demonstra cada requisito

### Programação orientada a objetos
- **Encapsulamento:** os atributos são `private` e só mudam por métodos que protegem as regras. Exemplo: em [`Livro`](src/main/java/com/biblioteca/model/Livro.java) os exemplares disponíveis só mudam por `emprestar()` e `devolver()`, então nunca ficam negativos nem passam do total. Os construtores também validam os dados.
- **Herança com propósito real:** [`Usuario`](src/main/java/com/biblioteca/model/Usuario.java) é uma classe abstrata; `Aluno` e `Professor` compartilham o cadastro mas têm **prazo e limite de empréstimos diferentes**. O resto do sistema chama `usuario.getPrazoEmprestimoDias()` sem nenhum `if (tipo == ...)`. Para um novo perfil (ex.: Visitante), basta criar mais uma subclasse.
- **Interfaces com propósito real:** os `service` dependem das interfaces de repositório (`LivroRepository` etc.), e não do JDBC. Por isso os testes do service rodam com repositórios falsos, sem banco. `Transacao` segue a mesma ideia.

### Camadas
```
Navegador (front-end)
      │  HTTP / JSON
      ▼
controller/   → recebe a requisição e devolve JSON (sem regra de negócio)
      ▼
service/      → regras de negócio e controle de transação
      ▼
repository/   → único lugar com SQL (interfaces + implementações JDBC)
      ▼
PostgreSQL
```
`model/` contém as entidades e é usado por todas as camadas. O `App.java` monta tudo (repository → service → controller).

### Exceções próprias
Todas herdam de [`BibliotecaException`](src/main/java/com/biblioteca/exception/BibliotecaException.java): `LivroIndisponivelException`, `LimiteEmprestimosException`, `UsuarioComMultaPendenteException`, `EmprestimoJaDevolvidoException`, `MultaJaPagaException`, `EntidadeNaoEncontradaException`, `DadosInvalidosException`, `RegistroDuplicadoException`, `RemocaoNaoPermitidaException` e `ErroDeAcessoADadosException`.

O [`ApiController`](src/main/java/com/biblioteca/controller/ApiController.java) converte cada uma em um código HTTP adequado (404, 400, 409, 500) com uma mensagem clara que aparece na tela. Erros técnicos do banco (`SQLException`) são traduzidos em [`Database`](src/main/java/com/biblioteca/repository/Database.java): por exemplo, e-mail repetido vira `RegistroDuplicadoException`.

### SQL: chaves estrangeiras e JOIN
Modelo do banco ([`database/schema.sql`](database/schema.sql)):

```mermaid
erDiagram
    USUARIO    ||--o{ EMPRESTIMO : "faz"
    LIVRO      ||--o{ EMPRESTIMO : "é emprestado em"
    EMPRESTIMO ||--o| MULTA      : "pode gerar"
    USUARIO {
        bigint id PK
        varchar nome
        varchar email UK
        varchar tipo "ALUNO | PROFESSOR"
    }
    LIVRO {
        bigint id PK
        varchar titulo
        varchar autor
        varchar isbn UK
        int exemplares_total
        int exemplares_disponiveis
    }
    EMPRESTIMO {
        bigint id PK
        bigint usuario_id FK
        bigint livro_id FK
        date data_emprestimo
        date data_prevista
        date data_devolucao
    }
    MULTA {
        bigint id PK
        bigint emprestimo_id FK
        numeric valor
        boolean paga
        date data_geracao
    }
```

Além das chaves estrangeiras, o banco tem `UNIQUE` (e-mail, ISBN) e `CHECK` (tipo de usuário, exemplares entre 0 e o total, datas coerentes).

Consulta com `JOIN` usada na tela de empréstimos ([`EmprestimoRepositoryJdbc`](src/main/java/com/biblioteca/repository/EmprestimoRepositoryJdbc.java)):

```sql
SELECT e.id, u.nome AS usuario, l.titulo AS livro,
       e.data_emprestimo, e.data_prevista, e.data_devolucao,
       GREATEST(0, COALESCE(e.data_devolucao, CURRENT_DATE) - e.data_prevista) AS dias_atraso
FROM emprestimo e
JOIN usuario u ON u.id = e.usuario_id
JOIN livro   l ON l.id = e.livro_id
ORDER BY e.data_emprestimo DESC;
```

Mais consultas (multas com `JOIN` de 4 tabelas, agregação com `LEFT JOIN`) estão em [`database/consultas.sql`](database/consultas.sql).

### Extras
- **Transações:** emprestar e devolver mexem em várias tabelas e rodam em uma única transação (tudo ou nada).
- **Concorrência:** o livro é travado com `SELECT ... FOR UPDATE` durante o empréstimo, então dois pedidos simultâneos nunca levam o mesmo último exemplar.
- **SQL seguro:** todas as consultas usam `PreparedStatement` (sem concatenar valores do usuário), e o front-end escapa o HTML exibido.
- **Dinheiro** em `BigDecimal` / `NUMERIC`, nunca `double`.

## Como rodar

### Pré-requisitos
- [Java 17 ou superior](https://adoptium.net/)
- [Maven](https://maven.apache.org/download.cgi)
- **Docker** (jeito mais fácil) **ou** um PostgreSQL instalado

### 1. Suba o banco de dados

**Opção A: com Docker (recomendado).** Cria o banco, as tabelas e os dados de exemplo automaticamente:

```bash
docker compose up -d
```

**Opção B: com PostgreSQL já instalado.** Crie o usuário e o banco, depois rode os scripts:

```bash
psql -U postgres -c "CREATE USER biblioteca WITH PASSWORD 'biblioteca';"
psql -U postgres -c "CREATE DATABASE biblioteca OWNER biblioteca;"
psql -h localhost -U biblioteca -d biblioteca -f database/schema.sql -f database/dados.sql
```

### 2. Rode a aplicação

```bash
mvn package
java -jar target/biblioteca.jar
```

Abra **http://localhost:7070** no navegador.

### Configuração (opcional)
Os padrões já funcionam com o `docker-compose.yml`. Para mudar, use variáveis de ambiente:

| Variável | Padrão |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/biblioteca` |
| `DB_USER` | `biblioteca` |
| `DB_PASSWORD` | `biblioteca` |
| `PORT` | `7070` |

### Recomeçar com os dados de exemplo
- Docker: `docker compose down -v && docker compose up -d`
- PostgreSQL local: rode `schema.sql` e `dados.sql` de novo (o `schema.sql` apaga e recria as tabelas).

### Roteiro para testar na tela
Os dados de exemplo já trazem situações interessantes:
1. **Empréstimos → Bruno Lima** tenta pegar um livro: é recusado, pois tem uma multa pendente.
2. **Multas → Marcar como paga** na multa do Bruno; agora ele consegue emprestar.
3. **Empréstimos → Devolver** o livro do Diego (atrasado 6 dias): uma multa de R$ 6,00 é criada.
4. *O Pequeno Príncipe* tem 1 exemplar e já está emprestado: tentar emprestá-lo mostra o erro de livro indisponível.

## Testes

```bash
mvn test
```

São 23 testes unitários que não precisam de banco: regras das entidades (`Livro`, `Usuario`, `Multa`, `Emprestimo`) e do `EmprestimoService`, com repositórios simulados via Mockito.

## API REST

| Método | Rota | Descrição |
|---|---|---|
| GET / POST | `/api/livros` | Lista / cadastra livro |
| DELETE | `/api/livros/{id}` | Remove livro |
| GET / POST | `/api/usuarios` | Lista / cadastra usuário |
| DELETE | `/api/usuarios/{id}` | Remove usuário |
| GET | `/api/emprestimos?apenasAtivos=true` | Lista empréstimos (consulta com JOIN) |
| POST | `/api/emprestimos` | Empresta: `{"usuarioId": 1, "livroId": 2}` |
| POST | `/api/emprestimos/{id}/devolucao` | Devolve (gera multa se atrasado) |
| GET | `/api/multas` | Lista multas (consulta com JOIN) |
| POST | `/api/multas/{id}/pagamento` | Paga a multa |

Erros voltam como `{"mensagem": "..."}` com o código HTTP correspondente.

## Estrutura de pastas

```
sistema-biblioteca/
├── database/
│   ├── schema.sql          # tabelas, chaves estrangeiras, constraints
│   ├── dados.sql           # dados de exemplo
│   └── consultas.sql       # consultas com JOIN
├── src/main/java/com/biblioteca/
│   ├── App.java            # monta as camadas e sobe o servidor
│   ├── config/             # leitura de configuração
│   ├── model/              # entidades (Usuario, Aluno, Professor, Livro, Emprestimo, Multa)
│   ├── repository/         # interfaces + implementações JDBC (todo o SQL)
│   ├── service/            # regras de negócio
│   ├── controller/         # API REST
│   └── exception/          # exceções próprias
├── src/main/resources/public/   # front-end (HTML, CSS, JS)
├── src/test/java/          # testes unitários
├── docker-compose.yml      # PostgreSQL pronto para uso
└── pom.xml
```

## Ideias para evoluir
- Login e permissões (bibliotecário × usuário)
- Reserva de livros e renovação de empréstimo
- Busca e paginação no acervo
- Testes de integração com banco real (Testcontainers)
- Migrações de banco com Flyway
