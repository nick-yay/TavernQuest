# TavernQuest API

API REST para gerenciar aventureiros e missões de um RPG. O backend usa Java 21, Spring Boot, Spring Data JPA e PostgreSQL. Swagger UI permite explorar e chamar os endpoints pelo navegador.

## Requisitos

- Java 21
- Maven Wrapper (`mvnw` / `mvnw.cmd`)
- PostgreSQL

## Executar com PostgreSQL

Crie o banco `tavernquest` e configure a URL, o usuário e a senha do PostgreSQL em `application.properties` ou nas variáveis de ambiente usadas pelo projeto. Depois inicie a aplicação:

```bash
./mvnw spring-boot:run
```

Não versione credenciais reais. Use variáveis de ambiente ou um arquivo local ignorado pelo Git.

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
| GET | `/api/adventurers/{id}/missions` | Lista missões do aventureiro |
| POST | `/api/adventurers` | Cria um aventureiro |
| PUT | `/api/adventurers/{id}` | Atualiza nome e classe |
| DELETE | `/api/adventurers/{id}` | Exclui aventureiro e suas missões associadas |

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

O endpoint de listagem aceita parâmetros como:

```text
/api/missions?completed=false&page=0&size=10&sort=goldReward,desc
```

`completed` pode ser `true` ou `false`. As páginas começam em `0`.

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
