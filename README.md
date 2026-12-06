# Projeto 2 — API REST e Aplicação Web

Aplicação Spring Boot para consultar, filtrar e gerenciar os dados do Projeto 1.

## Requisito 01 — Aplicação HTTP

A aplicação expõe `GET /api/status`, que responde com HTTP 200 e um objeto JSON informando que a API está online.

## Requisito 02 — PostgreSQL e JPA

A API consulta o banco `cybersecurity`, tabela `ataque_cibernetico`, criado pelo Projeto 1. O endpoint `GET /api/ataques/primeiro` retorna o registro com menor `id` em JSON, com os campos `id`, `timestamp`, `sourceIpAddress`, `destinationIpAddress` e `attackType`. O DTO evita expor os demais campos do dataset.

O schema é validado ao iniciar (`spring.jpa.hibernate.ddl-auto=validate`); a API não altera a tabela nesta etapa. A URL padrão é `jdbc:postgresql://localhost:5432/cybersecurity`. O usuário e a senha são lidos de `DB_USERNAME` e `DB_PASSWORD`, sem credenciais salvas no projeto. Também é possível configurar `DB_URL`.

## Requisito 03 — CRUD e exclusão lógica

As rotas de leitura retornam apenas registros ativos. A rota `DELETE` marca `deleted=true` no PostgreSQL; ela não apaga fisicamente o registro. Uma migração Flyway adiciona a coluna com valor inicial `false` para os registros já existentes.

| Método | Rota | Operação |
| --- | --- | --- |
| `GET` | `/api/ataques` | Lista registros ativos (resumo paginado) |
| `GET` | `/api/ataques/{id}` | Consulta um registro ativo |
| `POST` | `/api/ataques` | Cria um registro e responde `201 Created` |
| `PUT` | `/api/ataques/{id}` | Atualiza um registro ativo |
| `DELETE` | `/api/ataques/{id}` | Marca como excluído e responde `204 No Content` |

O `POST` e o `PUT` recebem os 25 campos do registro. Os campos obrigatórios são `timestamp`, `sourceIpAddress`, `destinationIpAddress`, `sourcePort`, `destinationPort`, `protocol` e `packetLength`. Exemplo mínimo:

```json
{
  "timestamp": "2025-11-10T10:12:45",
  "sourceIpAddress": "192.0.2.10",
  "destinationIpAddress": "198.51.100.20",
  "sourcePort": 443,
  "destinationPort": 53000,
  "protocol": "TCP",
  "packetLength": 1200,
  "attackType": "Malware"
}
```

## Requisito 04 — Filtros combinados

`GET /api/ataques/busca` combina qualquer conjunto destes parâmetros com `AND`: `attackType`, `protocol`, `severityLevel`, `actionTaken`, `sourceIpAddress`, `destinationIpAddress`, `networkSegment`, `fromTimestamp`, `toTimestamp`, `minimumAnomalyScore` e `maximumAnomalyScore`. Os valores textuais são comparados sem diferenciar maiúsculas/minúsculas; timestamps e scores incluem os limites informados. Registros com `deleted=true` nunca aparecem. Um intervalo de datas invertido responde `400 Bad Request`.

Exemplo com vários filtros na mesma consulta:

```text
GET /api/ataques/busca?attackType=malware&protocol=tcp&severityLevel=high&fromTimestamp=2023-05-30T00:00:00&toTimestamp=2023-06-01T00:00:00&minimumAnomalyScore=0.5&maximumAnomalyScore=1.0&page=0&size=20
```

## Requisito 05 — Paginação e estatísticas

`GET /api/ataques` e `GET /api/ataques/busca` aceitam `page` (começa em 0), `size` (padrão 20, máximo 100) e `sort`. A resposta inclui `content` e o objeto `page` com os metadados `totalElements`, `totalPages`, `number` e `size`. Exemplo: `GET /api/ataques?page=1&size=10&sort=id,asc`.

`GET /api/ataques/estatisticas/por-tipo` executa uma consulta SQL agrupada por tipo e retorna a quantidade de registros ativos por categoria, em ordem decrescente. Tipos nulos são apresentados como `Sem tipo informado`.

```json
[
  { "attackType": "Malware", "total": 12345 },
  { "attackType": "DDoS", "total": 9876 }
]
```

## Requisito 06 — Autenticação e autorização

A API usa HTTP Basic sem sessão: consultas `GET /api/**` exigem o papel `USER` ou `ADMIN`; operações `POST`, `PUT`, `PATCH` e `DELETE` exigem `ADMIN`. `GET /api/status` permanece público.

Para execução local, as credenciais padrão são `usuario` / `usuario123` e `admin` / `admin123`. Defina `API_USER_USERNAME`, `API_USER_PASSWORD`, `API_ADMIN_USERNAME` e `API_ADMIN_PASSWORD` no ambiente para alterá-las. As senhas são armazenadas em memória com BCrypt.

```powershell
curl.exe -u usuario:usuario123 http://localhost:8080/api/ataques?page=0&size=10
curl.exe -u admin:admin123 -X DELETE http://localhost:8080/api/ataques/123
```

## Requisito 07 — Erros HTTP

As falhas da API são retornadas em JSON com `timestamp`, `status`, `error`, `message`, `path` e `details`. Validação e JSON malformado retornam `400`; rota ou registro inexistente, `404`; método não permitido, `405`; tipo de conteúdo não suportado, `415`; conflito de integridade no banco, `409`; e erro inesperado, `500` sem detalhes internos. A autenticação mantém `401` e autorização negada retorna `403`, também em JSON.

## Requisito 08 — Relatórios assíncronos

`POST /api/relatorios/ataques` inicia a geração de um CSV em uma fila de trabalho e responde `202 Accepted` com o identificador do relatório. A consulta dos dados usa lotes paginados de 1.000 registros. `GET /api/relatorios/{id}` informa `PROCESSANDO`, `CONCLUIDO` ou `FALHOU`; quando concluir, o campo `downloadUrl` aponta para `GET /api/relatorios/{id}/download`. Os arquivos são gravados em `target/reports/`, ignorado pelo Git. Usuários `USER` e `ADMIN` podem solicitar e baixar relatórios.

```powershell
$job = curl.exe -s -u usuario:usuario123 -X POST "http://localhost:8080/api/relatorios/ataques" | ConvertFrom-Json
do {
    Start-Sleep -Seconds 1
    $job = curl.exe -s -u usuario:usuario123 "http://localhost:8080/api/relatorios/$($job.id)" | ConvertFrom-Json
} while ($job.status -eq "PROCESSANDO")
curl.exe -u usuario:usuario123 "http://localhost:8080$($job.downloadUrl)" -o ataques.csv
```

## Requisito 09 — Internacionalização e aplicação Web

As mensagens da API são mantidas em `messages.properties` (português) e `messages_en.properties` (inglês). O idioma da resposta é escolhido pelo cabeçalho HTTP `Accept-Language`; mensagens de erros, validações e relatórios usam o mesmo mecanismo. `GET /api/i18n/messages` fornece as traduções da interface.

A aplicação Web está em `src/main/resources/static/` e é servida pelo próprio Spring Boot. Ela permite entrar com as credenciais da API, consultar e paginar os registros, combinar filtros por tipo, protocolo, severidade e período, cadastrar, editar e excluir logicamente ataques, ver estatísticas e gerar/baixar o CSV assíncrono. A troca de idioma entre português e inglês atualiza a interface e as mensagens retornadas pela API. As operações de escrita exigem a conta `ADMIN`.

Depois de iniciar a aplicação conforme as instruções abaixo, abra `http://localhost:8080/`. Entre com `usuario` / `usuario123` para consultar dados ou `admin` / `admin123` para operações administrativas da API.

## Requisito 10 — Integração, testes e demonstração

Os dois projetos usam Java 25 e o banco PostgreSQL `cybersecurity`. O Projeto 1 cria e popula `ataque_cibernetico`, incluindo `csv_fingerprint`; o Projeto 2 valida as colunas existentes com `spring.jpa.hibernate.ddl-auto=validate` e o Flyway adiciona a coluna `deleted` sem apagar registros. Rode a importação antes de iniciar a API. O Projeto 1 termina após processar o CSV; a API permanece ativa na porta 8080.

### Documentação OpenAPI

Com a aplicação do Projeto 2 em execução, abra `http://localhost:8080/swagger-ui.html`. O documento OpenAPI em JSON fica em `http://localhost:8080/v3/api-docs`. A documentação descreve os grupos de endpoints, parâmetros, corpos e respostas; use o botão **Authorize** do Swagger UI com HTTP Basic. Leituras aceitam `USER` ou `ADMIN`; gravações exigem `ADMIN`.

### Testes automatizados

Cada projeto pode ser validado isoladamente, sem importar o CSV real nem alterar o PostgreSQL: os testes usam um banco H2 descartável.

```powershell
# Na pasta do Projeto 1
.\mvnw.cmd clean verify

# Na pasta do Projeto 2
.\mvnw.cmd clean verify
```

O Projeto 1 testa a importação, a rejeição de linhas inválidas, o relatório de erros e a deduplicação. O Projeto 2 testa a API com MockMvc e H2: status público, documentação OpenAPI, mensagens traduzidas, autenticação, autorização e CRUD com exclusão lógica.

### Demonstração integrada

1. Confirme que o PostgreSQL está ativo e defina `DB_USERNAME` e `DB_PASSWORD` no PowerShell.
2. Coloque o CSV real em `Projeto 1 - CSV para BD/data/cybersecurity_attacks.csv` e execute `.\mvnw.cmd spring-boot:run` na pasta do Projeto 1. Confira no console os totais de registros persistidos e duplicados ignorados.
3. Na pasta do Projeto 2, execute `.\mvnw.cmd spring-boot:run` com as mesmas variáveis de banco. O Flyway adiciona `deleted` na primeira inicialização da API.
4. Demonstre `/api/status`, a documentação Swagger UI e a página `http://localhost:8080/` nos dois idiomas. Entre como `admin` para criar, editar e excluir logicamente um registro, e como `usuario` para mostrar a leitura sem permissão de escrita.
5. Gere o relatório CSV pela página e finalize com uma consulta SQL de contagem na tabela `ataque_cibernetico`.

### Executar

Requisitos: JDK 25 e PostgreSQL com o banco do Projeto 1 disponível. O Maven Wrapper baixa o Maven 3.10.2 na primeira execução, se necessário.

```powershell
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "SUA_SENHA_LOCAL"
.\mvnw.cmd spring-boot:run
```

Consulte `http://localhost:8080/api/status` para verificar a aplicação ou `http://localhost:8080/api/ataques/primeiro` para receber um registro real do banco:

```json
{
  "id": 1,
  "timestamp": "<data e hora do registro>",
  "sourceIpAddress": "<IP de origem>",
  "destinationIpAddress": "<IP de destino>",
  "attackType": "<tipo de ataque>"
}
```
