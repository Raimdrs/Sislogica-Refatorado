# Sílógica — Plataforma Educacional de Lógica Formal

[![CI Pipeline](https://github.com/Raimdrs/Sislogica-Refatorado/actions/workflows/ci.yml/badge.svg)](https://github.com/Raimdrs/Sislogica-Refatorado/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> Projeto desenvolvido para a disciplina **DIM0547 — Desenvolvimento de Sistemas Web II (2026.2)** · **UFRN / IMD** · **Coorte B**
>
> - **Vídeo de Apresentação (Sprint 0):** [Assistir no Google Drive](https://drive.google.com/file/d/1NDhcFxtrJrSfdpQKHr82sNbHFNqZ2etL/view?usp=sharing)
> - **Vídeo de Apresentação (Sprint 1):** [Assistir no Google Drive](https://drive.google.com/file/d/1gedKu9fPUbhaaMCj62J4Hz8UeQ_Jnl4e/view?usp=sharing)
> - **Vídeo de Apresentação Final (Sprint 2 — 5 min):** *(Adicionar link da gravação da T12 aqui)*

---

## 1. O que é o Sílógica

O **Sílógica** é uma plataforma educacional voltada ao ensino e à prática de **Lógica Formal Clássica** (Silogística Aristotélica e Lógica Proposicional). Originalmente concebido como um sistema monolítico legado em Python/Django, o projeto foi completamente reengenheirado em uma arquitetura moderna baseada em **Clean Architecture (Ports & Adapters)** e **Microsserviços Poliglotas (Java 21/Quarkus + Go 1.22 via gRPC)**:

- **Gestão de Turmas e Silogismos Aristotélicos (`1:N`):** professores gerenciam turmas de lógica e estudantes cadastram e validam silogismos compostos por proposições categóricas (`A`, `E`, `I`, `O`), identificando automaticamente figura (`1ª` a `4ª`), modo (ex.: `AAA`, `EAE`), validade formal, falácias e regras de redução aos modos perfeitos da 1ª figura (`Barbara`, `Celarent`, `Darii`, `Ferio`).
- **Motor Formal de Lógica Proposicional (AST & Equivalências $A \equiv B$):** analisa fórmulas proposicionais em notação ASCII ou Unicode, gera a **Árvore Sintática Abstrata (AST)**, unifica variáveis, calcula tabelas-verdade comparativas ($2^n$) e aponta o primeiro **contraexemplo** em caso de divergência.
- **Banco de Exercícios com Correção Automática Instantânea:** suporta questões de `MULTIPLA_ESCOLHA`, `TABELA_VERDADE` e `EQUIVALENCIA`, registrando o histórico de submissões dos alunos e retornando pontuação e feedback passo a passo.
- **Padronização REST & Observabilidade:** respostas de erro seguem **Problem Details (RFC 9457 — `application/problem+json`)**, consultas contam com **Cache Caffeine** com invalidação seletiva e métricas expostas para **Prometheus** (`/q/metrics`).

---

## 2. Equipe

| Integrante | Matrícula | Papel Principal |
|---|---|---|
| **Samuel Ótton Nogueira Maia** | 20210055968 | Arquitetura de Domínio, Silogismos & Integração |
| **Raí de Medeiros Cunha** | 20260072994 | Backend Quarkus, Microsserviço Go gRPC, CI/CD & DevOps |
| **Moab Fred dos Santos Varela** | 20260072967 | Backend, Qualidade (QA), Testes & Documentação |

---

## 3. Arquitetura do Sistema

O sistema adota **Clean Architecture** estrita no serviço principal (`api/`, fiscalizada automaticamente via **ArchUnit** em `ArchitectureTest.java`) e delega o processamento combinatório *CPU-bound* ($O(2^n)$) de parsing AST e comparação de tabelas-verdade a um **microsserviço dedicado e *stateless* em Go** (`services/parser/`), comunicado via **gRPC / Protocol Buffers v3 (`sislogica.parser.v1`)** com prazo obrigatório (`withDeadlineAfter`) e **degradação graciosa** (fallback local quando o serviço Go está inacessível).

```mermaid
flowchart LR
    Client["Cliente / Front-end / curl"] -->|"HTTP REST / JSON\n(Problem Details RFC 9457)"| API["API Principal\n(Java 21 + Quarkus 3.15)\nPorta 8080"]
    API -->|"SQL / JDBC + Flyway V1-V5\n+ Cache Caffeine"| DB[("PostgreSQL 16\n(Local Docker / Neon Cloud)\nPorta 5432")]
    API -->|"gRPC / Protobuf v3\nsislogica.parser.v1\n(Deadline + Fallback Local)"| GO["Microsserviço Parser Lógico\n(Go 1.22 Stateless)\nPorta 50051"]
```

### Estrutura do Monorepo

```text
.
├── .github/workflows/ci.yml       # Pipeline de CI: buf lint + Go tests + Quarkus tests (Dev Services + ArchUnit)
├── api/                           # Serviço Principal (Java 21 + Quarkus 3.15)
│   ├── Dockerfile                 # Build multi-stage (JDK 21 -> JRE 21 Alpine não-root + HEALTHCHECK)
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/sislogica/api/
│       │   │   ├── controller/    # Adaptadores de entrada REST + OpenAPI
│       │   │   ├── service/       # Casos de uso / Serviços de aplicação + Cache Caffeine
│       │   │   ├── dto/           # Objetos de transferência + ProblemDetails (RFC 9457)
│       │   │   ├── domain/        # Camada 100% pura (model, logic, repository ports) — Zero frameworks/gRPC
│       │   │   └── infrastructure/# Adaptadores de saída (Panache/JPA, cliente gRPC com deadline/fallback, ExceptionMappers)
│       │   ├── proto/             # Contrato Protobuf sincronizado para geração de stubs quarkus-grpc
│       │   └── resources/
│       │       └── db/migration/  # Migrações versionadas Flyway (V1 a V5)
│       └── test/                  # Testes unitários, integração PostgreSQL (@QuarkusTest), gRPC e ArchUnit
├── protos/                        # Contrato canônico Protocol Buffers (sislogica.parser.v1) + buf.yaml + buf.gen.yaml
├── services/parser/               # Microsserviço Go (Parser AST + Validador 2^n + Servidor gRPC + Health + Reflection)
│   ├── Dockerfile                 # Build multi-stage (golang:1.22-alpine -> alpine:3.20 + healthcheck gRPC nativo)
│   ├── internal/domain/           # Domínio 100% Go puro (context.Context, errors.Is, %w, AST e testes de prazo)
│   ├── internal/grpcserver/       # Adaptador gRPC + Health Check (SERVING) + Reflection + testes bufconn
│   └── main.go                    # Entrypoint com GracefulStop (SIGTERM/SIGINT) e flag -healthcheck
├── docs/
│   ├── decisoes/                  # ADRs (001-servico-go.md e 002-implantacao.md)
│   ├── funcionalidades.md         # Guia detalhado das rotas REST
│   ├── funcionalidades-go-grpc.md # Guia detalhado do servidor gRPC em Go
│   └── uso-de-ia.md               # Registro de uso de ferramentas de IA
├── docker-compose.yml             # Orquestração completa: postgres + parser (Go) + api (Quarkus) todos com healthcheck
├── render.yaml                    # Blueprint declarativo para deploy da API no Render com banco Neon
└── LICENSE                        # Licença MIT
```

---

## 4. Sistema no Ar (Implantação em Nuvem — Render + Neon PostgreSQL)

A arquitetura de implantação em nuvem está detalhada na [**ADR 002 — Implantação da API com PostgreSQL Gerenciado (Neon)**](docs/decisoes/002-implantacao.md) e automatizada pelo manifesto [`render.yaml`](render.yaml):

- **Banco de Dados Gerenciado:** **Neon Serverless PostgreSQL 16** com conexão TLS (`?sslmode=require`) e credenciais injetadas exclusivamente por variáveis de ambiente secretas na plataforma (nenhum segredo no repositório).
- **Aplicação Automática de Migrações:** ao iniciar o container (`api/Dockerfile`), o **Flyway** (`quarkus.flyway.migrate-at-start=true`) aplica automaticamente as migrações `V1` a `V5` no banco Neon antes da liberação do health check `/health`.
- **Operação Resiliente sem o Microsserviço Go:** no ambiente de nuvem gratuita (onde redes privadas gRPC HTTP/2 entre containers não estão disponíveis no plano free), o adaptador [`GrpcLogicParserAdapter`](api/src/main/java/com/sislogica/api/infrastructure/grpc/GrpcLogicParserAdapter.java) aplica **degradação graciosa** após o deadline (`500ms`), executando o fallback no motor puro de domínio e garantindo que **100% dos endpoints** (`/health`, `/api/v1/turmas`, `/api/v1/silogismos`, `/api/v1/exercicios` e `/api/v1/equivalencia`) respondam normalmente sem erro `500`.
- **Rotas Públicas de Saúde e Especificação OpenAPI:**
  - **Health Check:** `/health` → `{"status":"UP","name":"sislogica-api","version":"1.0.0-SNAPSHOT"}`
  - **Swagger UI Interativo:** `/q/swagger-ui/`
  - **Especificação OpenAPI (YAML/JSON):** `/q/openapi`
  - **Métricas Prometheus:** `/q/metrics`

---

## 5. Pré-requisitos (com Versões)

Para subir toda a pilha via container, você precisa **apenas de Docker**:
- **Docker Engine** `24.0+` e **Docker Compose** `v2.20+`

Para desenvolvimento e execução local fora do Docker:
- **Java JDK** `21+` *(o Maven já está embutido via `./mvnw`)*
- **Go** `1.22+`
- *(Opcional)* **Buf CLI** `1.45+` (para lint e geração de stubs Protobuf) e **grpcurl** `1.9+` (para chamadas gRPC de linha de comando)

---

## 6. Como Rodar Tudo do Zero (< 5 minutos)

### Opção A — Pilha Completa via Docker Compose (Recomendado)

Em um clone limpo, **não é necessário criar `.env` nem instalar Java ou Go**. Um único comando compila e sobe o **PostgreSQL 16**, o **Microsserviço Go (gRPC)** e a **API Quarkus (REST)**, aguardando os health checks (`service_healthy`):

```bash
docker compose up -d --build
```

Verifique que os 3 serviços estão saudáveis (`healthy`):

```bash
docker compose ps
```

Saída esperada:
```text
NAME                 IMAGE               STATUS                   PORTS
sislogica-postgres   postgres:16-alpine  Up (healthy)             0.0.0.0:5432->5432/tcp
sislogica-parser     sislogica-parser    Up (healthy)             0.0.0.0:50051->50051/tcp
sislogica-api        sislogica-api       Up (healthy)             0.0.0.0:8080->8080/tcp
```

- **API REST:** `http://localhost:8080`
- **Swagger UI (OpenAPI):** `http://localhost:8080/q/swagger-ui/`
- **Especificação OpenAPI:** `http://localhost:8080/q/openapi`
- **Health Check HTTP:** `http://localhost:8080/health`
- **Métricas Prometheus:** `http://localhost:8080/q/metrics`
- **Servidor gRPC Go:** `localhost:50051`

Para encerrar os containers:
```bash
docker compose down
```

### Variáveis de Ambiente Suportadas

O [`docker-compose.yml`](docker-compose.yml) e o [`application.properties`](api/src/main/resources/application.properties) já possuem valores padrão para todas as variáveis. Caso queira customizá-las, copie o [`example.env`](example.env):

| Variável | Valor Padrão | Descrição |
|---|---|---|
| `DB_HOST` | `localhost` (`postgres` no Compose) | Host do banco PostgreSQL / Neon |
| `DB_PORT` | `5432` | Porta do PostgreSQL |
| `DB_NAME` | `sislogica_db` | Nome do banco de dados |
| `DB_USER` | `sislogica_user` | Usuário do banco de dados |
| `DB_PASSWORD` | `sislogica_password` | Senha do banco de dados |
| `DB_SSL_PARAMS` | *(vazio)* (`?sslmode=require` no Neon) | Parâmetros extras da conexão JDBC |
| `PARSER_GRPC_HOST` | `localhost` (`parser` no Compose) | Host do microsserviço Go gRPC |
| `PARSER_GRPC_PORT` | `50051` | Porta do microsserviço Go gRPC |
| `PARSER_GRPC_DEADLINE_MS` | `2000` | Prazo máximo (em ms) de cada chamada gRPC antes do fallback |

---

## 7. Como Executar os Testes e o Linter Protobuf

### 1. Suíte Completa da API Quarkus (Unitários + Integração PostgreSQL + gRPC + ArchUnit)
```bash
cd api
./mvnw test
```
*(O Quarkus Dev Services / Testcontainers sobe automaticamente um PostgreSQL descartável, aplica as migrações Flyway `V1`–`V5` e executa todos os 89+ testes automatizados.)*

### 2. Testes do Microsserviço Go (Domínio Puro + Prazo `context.Context` + Pilha gRPC `bufconn`)
```bash
cd services/parser
go test -v -race ./...
```

### 3. Linter do Contrato Protocol Buffers (`buf lint`)
```bash
cd protos
buf lint
```

---

## 8. Exemplos Práticos de Uso (`curl` e `grpcurl`)

### Exemplo 1 — Criar uma Turma (`POST /api/v1/turmas`)

```bash
curl -i -X POST http://localhost:8080/api/v1/turmas \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "DIM0547-2026.2",
    "professor": "Prof. João Marcos",
    "descricao": "Turma de Lógica Clássica e Silogística Aristotélica"
  }'
```

**Resposta esperada (`201 Created` + header `Location: http://localhost:8080/api/v1/turmas/1`):**
```json
{
  "id": 1,
  "codigo": "DIM0547-2026.2",
  "professor": "Prof. João Marcos",
  "descricao": "Turma de Lógica Clássica e Silogística Aristotélica",
  "criadoEm": "2026-11-28T23:00:00"
}
```

### Exemplo 2 — Validar Equivalência Lógica e Gerar AST via gRPC (`POST /api/v1/equivalencia/validar`)

```bash
curl -s -X POST http://localhost:8080/api/v1/equivalencia/validar \
  -H "Content-Type: application/json" \
  -d '{
    "formulaA": "P -> Q",
    "formulaB": "Q -> P"
  }'
```

**Resposta esperada (`200 OK` — identifica que não são equivalentes e devolve o contraexemplo `P=true, Q=false`):**
```json
{
  "formulaA": "P -> Q",
  "formulaB": "Q -> P",
  "equivalentes": false,
  "variaveis": ["P", "Q"],
  "contraexemplo": {
    "P": true,
    "Q": false
  },
  "tabelaVerdade": [
    { "valoracao": { "P": true,  "Q": true  }, "resultadoA": true,  "resultadoB": true,  "equivalente": true  },
    { "valoracao": { "P": true,  "Q": false }, "resultadoA": false, "resultadoB": true,  "equivalente": false },
    { "valoracao": { "P": false, "Q": true  }, "resultadoA": true,  "resultadoB": false, "equivalente": false },
    { "valoracao": { "P": false, "Q": false }, "resultadoA": true,  "resultadoB": true,  "equivalente": true  }
  ]
}
```

### Exemplo 3 — Cadastrar e Submeter Exercício com Correção Automática (`POST /api/v1/exercicios/{id}/submeter`)

```bash
# 1. Cadastrar exercício de equivalência lógica
curl -s -X POST http://localhost:8080/api/v1/exercicios \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Primeira Lei de De Morgan",
    "enunciado": "Escreva uma fórmula logicamente equivalente a ~(P ^ Q)",
    "tipo": "EQUIVALENCIA",
    "gabarito": "~(P ^ Q)",
    "pontuacaoMaxima": 10
  }'

# 2. Submeter resposta do estudante para correção automática instantânea
curl -s -X POST http://localhost:8080/api/v1/exercicios/1/submeter \
  -H "Content-Type: application/json" \
  -d '{
    "estudante": "moab.varela@ufrn.edu.br",
    "respostaAluno": "~P v ~Q"
  }'
```

**Resposta esperada (`200 OK`):**
```json
{
  "submissaoId": 1,
  "exercicioId": 1,
  "estudante": "moab.varela@ufrn.edu.br",
  "correto": true,
  "pontuacaoObtida": 10,
  "pontuacaoMaxima": 10,
  "explicacao": "Resposta correta! A fórmula submetida ('~P v ~Q') é logicamente equivalente ao gabarito ('~(P ^ Q)') em todas as 4 linhas da tabela-verdade para as variáveis [P, Q]."
}
```

### Exemplo 4 — Chamada Direta ao Microsserviço Go via `grpcurl`

```bash
# Health check gRPC (retorna status: "SERVING")
grpcurl -plaintext -d '{"service":"sislogica.parser.v1.LogicParserService"}' \
  localhost:50051 grpc.health.v1.Health/Check

# Geração de AST formal
grpcurl -plaintext -d '{"expression":"(P & Q) -> R"}' \
  localhost:50051 sislogica.parser.v1.LogicParserService/ParseExpression
```

---

## 9. Documentação Técnica e ADRs

- [**ADR 001 — Responsabilidade e Isolamento do Microsserviço Go**](docs/decisoes/001-servico-go.md)
- [**ADR 002 — Implantação da API em Container com PostgreSQL Gerenciado (Neon)**](docs/decisoes/002-implantacao.md)
- [**Guia Completo de Funcionalidades e Endpoints REST da API**](docs/funcionalidades.md)
- [**Guia Técnico do Microsserviço Go e Contrato gRPC**](docs/funcionalidades-go-grpc.md)
- [**Registro de Uso de Inteligência Artificial**](docs/uso-de-ia.md)
- [**Planejamento e Cartões da Sprint 2 (T1–T12)**](docs/sprints/sprint-2.md)
- [**Backlog e Histórias de Usuário**](docs/backlog.md)

---

## 10. Licença

Este projeto é distribuído sob a licença **MIT**. Consulte o arquivo [`LICENSE`](LICENSE) na raiz do repositório para mais detalhes.
