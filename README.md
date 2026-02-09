<div align="center">

# Getnet - Car API

API REST de cadastro de veiculos desenvolvida com Spring Boot.

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.10-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)

</div>

---

## Sobre o Projeto

CRUD completo de veiculos com paginacao, validacao de campos, tratamento centralizado de erros e documentacao interativa via Swagger UI.

## Stack

| Tecnologia | Versao | Descricao |
|:---:|:---:|---|
| Java | 21 | Linguagem principal |
| Spring Boot | 3.5.10 | Framework web |
| Spring Data JPA | - | ORM (Hibernate) |
| PostgreSQL | 17 | Banco de dados relacional |
| Bean Validation | - | Validacao de campos (Jakarta) |
| Springdoc OpenAPI | 2.8.6 | Documentacao da API (Swagger UI) |
| JUnit 5 + Mockito | - | Testes unitarios |

## Arquitetura

O projeto segue uma arquitetura em camadas:

```
com.squirrelcode.getnet
├── config/              # Configuracoes (Swagger)
├── controller/          # Endpoints REST
├── dto/                 # Objetos de transferencia (Request/Response)
├── exception/           # Tratamento centralizado de erros
├── model/               # Entidades JPA
├── repository/          # Acesso a dados (Spring Data)
├── service/             # Regras de negocio
└── GetnetApplication.java
```

| Camada | Responsabilidade |
|---|---|
| **Controller** | Recebe requisicoes HTTP e retorna respostas |
| **Service** | Logica de negocio e validacoes |
| **Repository** | Operacoes no banco de dados via JPA |
| **DTO** | Contratos de entrada e saida da API |
| **Exception** | Tratamento global de erros com status correto |

## Pre-requisitos

- **Java** 21+
- **PostgreSQL** rodando em `localhost:5432`
- Banco de dados criado (ex: `getnet_db`)

## Configuracao

Edite o arquivo `src/main/resources/application.yml` com suas credenciais:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/getnet_db
    username: postgres
    password: sua_senha
```

## Como rodar

```bash
# Clonar o repositorio
git clone https://github.com/seu-usuario/getnet.git
cd getnet

# Rodar a aplicacao
./mvnw spring-boot:run
```

> A aplicacao sobe em `http://localhost:8080`

## Documentacao da API (Swagger)

Com a aplicacao rodando, acesse:

```
http://localhost:8080/swagger-ui.html
```

## Endpoints

Base path: `/api/v1/cars`

| Metodo | Endpoint | Descricao | Status |
|:---:|---|---|:---:|
| `GET` | `/api/v1/cars` | Listar carros (paginado) | `200` |
| `GET` | `/api/v1/cars/{id}` | Buscar carro por ID (UUID) | `200` |
| `POST` | `/api/v1/cars` | Cadastrar novo carro | `201` |
| `PUT` | `/api/v1/cars/{id}` | Atualizar carro | `200` |
| `DELETE` | `/api/v1/cars/{id}` | Deletar carro | `204` |

### Exemplo de request (POST/PUT)

```json
{
  "brand": "Toyota",
  "model": "Corolla",
  "year": 2024,
  "color": "Prata",
  "licensePlate": "ABC-1234",
  "price": 120000.00
}
```

### Exemplo de response

```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "brand": "Toyota",
  "model": "Corolla",
  "year": 2024,
  "color": "Prata",
  "licensePlate": "ABC-1234",
  "price": 120000.00
}
```

### Paginacao

```
GET /api/v1/cars?page=0&size=10&sort=brand,asc
```

## Tratamento de erros

Todas as respostas de erro seguem um formato padronizado:

| Status | Cenario |
|:---:|---|
| `400` | Validacao de campos / JSON invalido |
| `404` | Carro nao encontrado |
| `409` | Placa ja cadastrada |
| `500` | Erro interno do servidor |

<details>
<summary>Exemplo de erro (409 - Placa duplicada)</summary>

```json
{
  "status": 409,
  "message": "License plate already exists: ABC-1234",
  "timestamp": "2026-02-09T15:22:02",
  "fields": null
}
```

</details>

<details>
<summary>Exemplo de erro (400 - Validacao)</summary>

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-02-09T15:22:02",
  "fields": {
    "brand": "Brand is required",
    "price": "Price must be positive"
  }
}
```

</details>

## Testes

O projeto possui **30 testes unitarios** com cobertura de **90%+**.

```bash
./mvnw test
```

| Classe de Teste | Testes | Tipo |
|---|:---:|---|
| `CarServiceTest` | 11 | Unitario (Mockito) |
| `CarControllerTest` | 11 | MockMvc + `@WebMvcTest` |
| `GlobalExceptionHandlerTest` | 6 | Unitario |
| `CarResponseDTOTest` | 1 | Unitario |
| `PageResponseDTOTest` | 1 | Unitario |

<details>
<summary>Cobertura por camada</summary>

| Camada | Cobertura |
|---|---|
| Service | 100% - todos os metodos e branches |
| Controller | 100% - todos os endpoints e status codes |
| Exception Handler | ~85% - 6 de 7 handlers testados diretamente |
| DTOs | 100% - fromEntity, fromPage |
| Model/Entity | coberto indiretamente via Service e DTO |
| Repository | interface JPA, sem necessidade de teste unitario |

</details>

## Postman

Importe a collection `Getnet_Cars_API.postman_collection.json` na raiz do projeto para testar todos os endpoints.
