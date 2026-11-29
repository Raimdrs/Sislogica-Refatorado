# Registro de Uso de Inteligência Artificial — Sílógica

**Disciplina:** DIM0547 — Desenvolvimento de Sistemas Web II (2026.2)  
**Equipe:** Samuel Ótton Nogueira Maia · Raí de Medeiros Cunha · Moab Fred dos Santos Varela

---

## 1. Ferramentas Utilizadas

Durante o desenvolvimento das Sprints 0, 1 e 2 do projeto **Sílógica**, a equipe utilizou assistentes de IA generativa como ferramentas de apoio à engenharia de software:

- **Google Gemini / Antigravity (CLI & IDE Agent):** apoio na escrita de testes automatizados, configuração de containers Docker multi-stage, contrato Protobuf v1 com `buf lint`, integração do cliente gRPC no Quarkus e revisão de documentação técnica (ADRs e OpenAPI).
- **Gemini PR Review (GitHub Actions — `.github/workflows/gemini-pr-review.yml`):** revisão automatizada de Pull Requests no repositório para identificar acoplamentos acidentais entre camadas de Clean Architecture e sugerir melhorias de código.

---

## 2. Como a IA foi Utilizada (e como a Equipe Validou)

| Área / Tarefa | Papel da Ferramenta de IA | Validação e Autoria da Equipe |
|---|---|---|
| **Domínio de Silogismos e Lógica Proposicional (`api/` e `services/parser/`)** | Geração de casos de teste parametrizados para os 256 modos silogísticos, tabelas-verdade ($2^n$) e leis clássicas (De Morgan, Implicação Material, Contraposição). | A modelagem das regras formais aristotélicas (`SilogismoDetalhe`, `Proposicao`, `Reducao`) e da gramática *recursive-descent* foi revisada linha a linha e validada contra a suíte de testes JUnit 5 e `go test`. |
| **Contrato Protobuf e Integração gRPC (`T2–T6`)** | Apoio na estruturação de `protos/sislogica/parser/v1/parser.proto`, mapeamento de erros de domínio para códigos gRPC (`INVALID_ARGUMENT`, `DEADLINE_EXCEEDED`, `UNAVAILABLE`) e configuração do `GrpcLogicParserAdapter` com deadline e fallback local. | Verificação manual com `buf lint` (`STANDARD` + `COMMENTS`), testes de pilha gRPC com `bufconn` (Go) e `InProcessServerBuilder` (Java/Quarkus), além de chamadas reais via `grpcurl`. |
| **Testes de Integração e ArchUnit (`T7`)** | Diagnóstico do conflito entre `PanacheEntity` (sequências `_SEQ` do Hibernate 6) e colunas `BIGSERIAL` (`GenerationType.IDENTITY`) do Flyway no PostgreSQL real. | Validação proposital do `ArchitectureTest` introduzindo uma violação (`@Entity` no pacote `domain.model`) para comprovar que o ArchUnit falha quando a arquitetura é violada. |
| **Infraestrutura, Docker Compose e CI (`T8–T10`)** | Estruturação dos `Dockerfile` multi-stage para Java 21 e Go 1.22, health checks nativos e manifesto `render.yaml` para deploy com banco gerenciado Neon. | Execução completa de `./mvnw test`, `go test -v ./...` e `docker compose up --build` para confirmar que todos os serviços sobem com status `healthy`. |
| **Documentação e ADRs (`T2, T10, T11`)** | Estruturação e revisão gramatical das ADRs (`001-servico-go.md` e `002-implantacao.md`), guia de funcionalidades e exemplos `curl`. | Revisão técnica pelos três integrantes garantindo fidelidade exata às portas, rotas, variáveis de ambiente e decisões reais do projeto. |

---

## 3. Princípios Éticos e Técnicos Adotados

1. **Nenhum código aceito às cegas:** todo trecho sugerido ou refatorado com auxílio de IA passou por compilação, execução de testes automatizados (unitários, integração com PostgreSQL via Testcontainers/Dev Services e ArchUnit) e revisão em Pull Request antes de integrar a `main`.
2. **Domínio protegido por testes:** as fronteiras da Clean Architecture são fiscalizadas automaticamente pelo `ArchitectureTest.java` em todo build local e no GitHub Actions.
3. **Zero segredos expostos:** nenhuma credencial real de banco de dados (Neon ou local) foi compartilhada em prompts ou versionada no repositório.
