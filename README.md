# API de Reserva de Salas

API REST para cadastrar as salas de uma instituição e gerenciar suas reservas. Ela impede reservas incompatíveis com a sala (inativa ou com capacidade excedida) e conflitos de horário.

Stack: Java 21, Spring Boot 3.5, Spring Data JPA, Spring Security (HTTP Basic), Flyway e PostgreSQL.

## Requisitos

- Java 21
- PostgreSQL (testado com a versão 17) em `localhost:5432`
- Maven não precisa estar instalado: o projeto usa o Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Banco de dados

Crie um banco vazio. Tabelas, colunas, chaves e relacionamentos são criados pelo Flyway quando a aplicação sobe.

```sql
CREATE DATABASE reserva_salas;
```

Credenciais do banco (variáveis de ambiente, com valores padrão):

| Variável      | Padrão     |
|---------------|------------|
| `DB_USER`     | `postgres` |
| `DB_PASSWORD` | `postgres` |

Migrations em `src/main/resources/db/migration`:

| Versão | Arquivo                         | Conteúdo                                                                 |
|--------|---------------------------------|--------------------------------------------------------------------------|
| V1     | `V1__criar_tabela_sala.sql`     | Tabela `sala` (estrutura inicial)                                        |
| V2     | `V2__criar_tabela_reserva.sql`  | Tabela `reserva` com FK para `sala`, CHECKs de status/período e índice em `(sala_id, status)` |

O Hibernate não cria nem altera o schema: `spring.jpa.hibernate.ddl-auto=validate`.

## Como rodar

Windows (PowerShell):

```powershell
$env:DB_PASSWORD = "sua_senha"
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
DB_PASSWORD=sua_senha ./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Para usar outra porta, acrescente `-Dspring-boot.run.arguments=--server.port=8081`.

Também dá para gerar o jar: `.\mvnw.cmd package -DskipTests` e depois `java -jar target/reserva-salas-0.0.1-SNAPSHOT.jar`.

## Autenticação

HTTP Basic, com um único usuário em memória e senha codificada com BCrypt:

- **Usuário:** `avaliador`
- **Senha:** `senai123`

`GET /status` é público. Todas as rotas de `/salas` e `/reservas` exigem credenciais. Sem credenciais, ou com credenciais inválidas, a resposta é `401 Unauthorized`.

## Endpoints

| Método  | Rota                            | Descrição                                   | Sucesso | Erros possíveis         |
|---------|---------------------------------|---------------------------------------------|---------|-------------------------|
| `GET`   | `/status`                       | Verifica se a aplicação está no ar (público) | 200     | —                       |
| `POST`  | `/salas`                        | Cadastra uma sala                           | 201 + `Location` | 400, 401       |
| `GET`   | `/salas`                        | Lista as salas                              | 200     | 401                     |
| `GET`   | `/salas/{id}`                   | Busca uma sala                              | 200     | 400, 401, 404           |
| `POST`  | `/reservas`                     | Cadastra uma reserva (status `AGENDADA`)    | 201 + `Location` | 400, 401, 404, 409, 422 |
| `GET`   | `/reservas?salaId=&status=`     | Lista reservas (filtros opcionais)          | 200     | 400, 401                |
| `GET`   | `/reservas/{id}`                | Busca uma reserva                           | 200     | 400, 401, 404           |
| `PUT`   | `/reservas/{id}`                | Atualiza uma reserva (preserva id e status) | 200     | 400, 401, 404, 409, 422 |
| `PATCH` | `/reservas/{id}/cancelamento`   | Cancela uma reserva                         | 200     | 401, 404, 409           |

As listas vazias retornam `200 []`.

### Exemplos de corpo

`POST /salas` (o campo `ativa` é opcional; se não for enviado, vale `true`):

```json
{ "nome": "Sala de Reuniões 1", "localizacao": "Bloco A - Segundo andar", "capacidade": 12, "ativa": true }
```

`POST /reservas` e `PUT /reservas/{id}`:

```json
{
  "responsavel": "Maria da Silva",
  "emailResponsavel": "maria.silva@email.com",
  "quantidadeParticipantes": 10,
  "dataHoraInicio": "2026-12-10T14:00:00",
  "dataHoraFim": "2026-12-10T16:00:00",
  "finalidade": "Reunião de planejamento",
  "salaId": 1
}
```

O arquivo [`requests.http`](requests.http) tem todos os cenários de teste (VS Code REST Client ou IntelliJ HTTP Client), na ordem de execução e com o código esperado em cada um.

## Regras de negócio

Ao cadastrar ou atualizar uma reserva, o service valida nesta ordem:

1. O início deve ser anterior ao término. Caso contrário: **400**.
2. A sala informada deve existir. Caso contrário: **404**.
3. A sala deve estar ativa. Caso contrário: **422**.
4. A quantidade de participantes não pode passar da capacidade da sala. Caso contrário: **422**.
5. Não pode haver conflito de horário. Caso contrário: **409**.

Há conflito quando as duas reservas são da mesma sala, ambas estão `AGENDADA` e os períodos se cruzam (`inicioExistente < fimNovo AND fimExistente > inicioNovo`). Períodos que só se encostam, como 14:00–16:00 e 16:00–18:00, não conflitam. A verificação é feita por consulta no banco. Na atualização, a própria reserva é desconsiderada. Reservas canceladas não bloqueiam horários.

A linha da sala é bloqueada (`SELECT ... FOR UPDATE`) durante a validação. Assim, duas requisições simultâneas não conseguem reservar o mesmo horário.

No cancelamento, uma reserva `CANCELADA` ou `CONCLUIDA` não pode ser cancelada de novo: a resposta é **409**.

## Códigos HTTP adotados

| Código | Quando                                                                                       |
|--------|----------------------------------------------------------------------------------------------|
| 200    | Consultas, atualização (`PUT`) e cancelamento (`PATCH`) bem-sucedidos                        |
| 201    | Criação (`POST`), com header `Location` apontando para o novo recurso                        |
| 400    | Dados inválidos ou ausentes, JSON malformado, tipo errado em parâmetro (`status=XYZ`, `id=abc`), início ≥ término |
| 401    | Credenciais ausentes ou inválidas                                                            |
| 404    | Sala ou reserva inexistente, inclusive o `salaId` informado no corpo da reserva              |
| 409    | Conflito de horário; cancelar reserva já cancelada; cancelar reserva concluída               |
| 422    | Sala inativa; participantes acima da capacidade da sala                                      |

O cancelamento usa **PATCH** porque altera só uma parte do recurso (o status) e não substitui a reserva inteira.

Formato dos erros:

```json
{ "status": 404, "erro": "Not Found", "mensagem": "Sala não encontrada: id 999", "timestamp": "2026-12-07T20:51:24" }
```

Em erros de validação, a resposta inclui também `"campos": { "nome": "O nome da sala é obrigatório" }`.

## Estrutura

```
com.senai.reservasalas
├── config      SecurityConfig (HTTP Basic, usuário em memória, BCrypt)
├── controller  StatusController, SalaController, ReservaController (só DTOs, delegam ao service)
├── service     SalaService, ReservaService (regras de negócio, transações)
├── repository  SalaRepository, ReservaRepository (Spring Data JPA, consulta de conflito)
├── entity      Sala, Reserva, StatusReserva (Sala 1 ── N Reserva)
├── dto         records de entrada e saída (entidades nunca saem na API)
└── exception   exceções de negócio, ErroResponse e GlobalExceptionHandler
```
