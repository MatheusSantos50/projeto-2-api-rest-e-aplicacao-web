# Projeto 2 — API REST e Aplicação Web

Aplicação Spring Boot para consultar, filtrar e gerenciar os dados do Projeto 1.

## Requisito 01 — Aplicação HTTP

A aplicação expõe `GET /api/status`, que responde com HTTP 200 e um objeto JSON informando que a API está online.

### Executar

Requisitos: JDK 17 ou superior e Apache Maven 3.6.3 ou superior.

```powershell
mvn spring-boot:run
```

Depois, acesse `http://localhost:8080/api/status`. A resposta esperada é:

```json
{
  "status": "online",
  "projeto": "Projeto 2 - API REST e Aplicação Web"
}
```
