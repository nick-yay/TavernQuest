# TavernQuest API

API REST para gerenciar aventureiros e missões de um RPG. O backend usa Java 21, Spring Boot, Spring Data JPA, Flyway e PostgreSQL. Swagger UI permite explorar e chamar os endpoints pelo navegador. Docker Compose pode iniciar a API e o banco juntos.

## Requisitos

- Java 21
- Maven Wrapper (`mvnw` / `mvnw.cmd`)
- PostgreSQL
- Docker Desktop com Docker Compose, para executar em containers

## Executar com PostgreSQL

Crie o banco `tavernquest` e configure a URL, o usuário e a senha do PostgreSQL em `application.properties` ou nas variáveis de ambiente usadas pelo projeto. Depois inicie a aplicação:

```bash
./mvnw spring-boot:run
```

Não versione credenciais reais. Use variáveis de ambiente ou um arquivo local ignorado pelo Git.

## Banco de dados e migrations

O Flyway aplica as migrations SQL durante a inicialização da aplicação. Os arquivos ficam em `src/main/resources/db/migration` e seguem o padrão `V1__descricao.sql`, `V2__descricao.sql` e assim por diante.

Depois que uma migration foi aplicada, crie outra versão para mudanças futuras; não altere uma migration já aplicada. O Hibernate usa `ddl-auto=validate` para conferir se as entidades correspondem ao schema.

## Executar com Docker Compose

Na raiz do projeto, crie um arquivo `.env` com as configurações locais do banco:

```env
DB_NAME=tavernquest
DB_USERNAME=postgres
DB_PASSWORD=defina_uma_senha_local
```

Não versione o arquivo `.env`; adicione-o ao `.gitignore`. Com o Docker Desktop aberto, inicie a API e o PostgreSQL:

```bash
docker compose up --build
```

A API fica disponível em `http://localhost:8080`. Para parar os containers sem remover os dados do banco:

```bash
docker compose down
```

O PostgreSQL usa um volume do Docker para persistir os dados entre inicializações. `docker compose down -v` também remove esse volume e apaga os dados locais.

## Swagger / OpenAPI

Com a aplicação em execução, abra:

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Especificação OpenAPI em JSON: <http://localhost:8080/v3/api-docs>

No Swagger UI, expanda uma rota, clique em **Try it out**, preencha os parâmetros ou o JSON e use **Execute**.

## Endpoints

### Aventureiros

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/adventurers/status` | Verifica se a API está ativa |
| GET | `/api/adventurers` | Lista aventureiros; aceita paginação e ordenação |
| GET | `/api/adventurers/{id}` | Busca um aventureiro |
| GET | `/api/adventurers/{id}/missions` | Lista as missões do aventureiro; aceita paginação e ordenação |
| GET | `/api/adventurers/{id}/mission-summary` | Retorna o total de missões, quantas foram concluídas e quantas estão pendentes |
| POST | `/api/adventurers` | Cria um aventureiro |
| PUT | `/api/adventurers/{id}` | Atualiza nome e classe |
| DELETE | `/api/adventurers/{id}` | Exclui o aventureiro e suas missões associadas |

Exemplo de criação:

```json
{
  "name": "Aragorn",
  "advClass": "WARRIOR"
}
```

### Missões

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/missions` | Lista missões; aceita filtro, paginação e ordenação |
| GET | `/api/missions/{id}` | Busca uma missão |
| POST | `/api/missions` | Cria uma missão vinculada a um aventureiro |
| PUT | `/api/missions/{id}` | Atualiza uma missão pendente |
| PATCH | `/api/missions/{id}/complete` | Conclui a missão e entrega recompensas |
| DELETE | `/api/missions/{id}` | Cancela uma missão pendente |

Exemplo de criação:

```json
{
  "name": "Goblin Hunt",
  "description": "Defeat the goblins near the village",
  "experienceReward": 150,
  "goldReward": 200,
  "adventurerId": 1
}
```

Exemplo de listagem com filtro, paginação e ordenação:

```text
/api/missions?completed=false&page=0&size=10&sort=goldReward,desc
```

`completed` pode ser `true` ou `false`. As páginas começam em `0`.

As missões de um aventureiro também aceitam paginação:

```text
/api/adventurers/1/missions?page=0&size=10
```

## Erros

As respostas de erro usam o formato `ErrorResponse`, com campos como `timestamp`, `status`, `error` e `message`. Entre os status tratados estão `400 Bad Request`, `404 Not Found` e `409 Conflict`.

## Testes

Execute a suíte completa:

```bash
./mvnw test
```

Para executar somente os testes de um serviço:

```bash
./mvnw -Dtest=MissionServiceTest test
```

Os testes que iniciam o contexto Spring precisam que a configuração de banco usada nos testes esteja disponível.

## Integração contínua

O workflow do GitHub Actions em `.github/workflows/ci.yml` executa a compilação e os testes em pushes e pull requests para `develop` e `master`. Ele inicia um PostgreSQL temporário para os testes; não usa o banco da máquina local.
