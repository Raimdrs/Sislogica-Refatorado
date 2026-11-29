# ADR 002 — Implantação da API em Container (Render) com PostgreSQL Gerenciado (Neon) e Operação Resiliente sem o Serviço Go

**Data:** 28/11/2026  
**Status:** Aceita  
**Contexto da Sprint:** Sprint 2 — DIM0547 (T10 — Sistema no Ar e Documentação)

---

## 1. Contexto

Para a entrega final da **Sprint 2**, o sistema **Sílógica** precisa ter seu serviço principal (`api/` em Java 21 + Quarkus) implantado em uma plataforma de containers na nuvem, conectado a uma instância gerenciada de **PostgreSQL**, cumprindo as seguintes restrições de engenharia e segurança:

1. **Banco gerenciado separado do container da aplicação:** os dados relacionais (turmas, silogismos, proposições, exercícios e submissões) devem residir em um serviço PostgreSQL gerenciado (**Neon**) com conexão criptografada via TLS (`sslmode=require`).
2. **Migrações de esquema automatizadas:** as migrações versionadas (`V1` a `V5` em `api/src/main/resources/db/migration/`) não podem ser aplicadas manualmente via cliente SQL; devem rodar automaticamente via **Flyway** na inicialização da task/container ou pipeline de CI.
3. **Zero segredos no repositório:** credenciais (`DB_HOST`, `DB_USER`, `DB_PASSWORD`, `DB_NAME` / connection string) devem ser injetadas exclusivamente por variáveis de ambiente e *secrets* da plataforma de hospedagem.
4. **Independência operacional em relação ao microsserviço Go:** planos gratuitos de plataformas PaaS (como o Render Free Tier) não oferecem rede privada interna (*private networking*) gratuita para tráfego **gRPC HTTP/2 em texto plano (h2c)** entre dois containers distintos sem custo adicional. Portanto, a API principal deve continuar respondendo normalmente em produção mesmo quando o microsserviço Go (`services/parser/`) não estiver acessível.

---

## 2. Decisão

Adotamos a seguinte arquitetura de implantação para o ambiente em nuvem:

1. **Banco de Dados PostgreSQL Gerenciado no Neon (`neon.tech`):**
   - Provisionamento de banco PostgreSQL 16 serverless no **Neon** com *connection pooling* (PgBouncer) e TLS obrigatório (`DB_SSL_PARAMS=?sslmode=require`).
   - As variáveis `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` e `DB_SSL_PARAMS` são configuradas exclusivamente como variáveis secretas no painel da plataforma (declaradas com `sync: false` no manifesto [`render.yaml`](../../render.yaml)).

2. **Hospedagem da API Quarkus via Container Docker no Render (`render.com`):**
   - A API é empacotada através do [`api/Dockerfile`](../../api/Dockerfile) *multi-stage* (compilação em JDK 21 com geração dos stubs Protobuf e imagem final enxuta em `eclipse-temurin:21-jre-alpine` rodando com usuário não-root `sislogica`).
   - O Render monitora continuamente a saúde do container pela rota `GET /health` (`healthCheckPath: /health`).
   - A porta HTTP se adapta automaticamente à variável `PORT` injetada pela plataforma (`quarkus.http.port=${PORT:8080}`).

3. **Aplicação Automática de Migrações Flyway (`V1` a `V5`):**
   - Com `quarkus.hibernate-orm.database.generation=none` e `quarkus.flyway.migrate-at-start=true` no `application.properties`, o **Flyway** valida o histórico na tabela `flyway_schema_history` e aplica automaticamente todas as migrações pendentes (`V1__create_turmas_table.sql` até `V5__create_exercicios_e_submissoes_tables.sql`) antes de a API começar a aceitar tráfego no `/health`.

4. **Por que o microsserviço Go não é exposto publicamente na nuvem gratuita — e como a API opera sem ele:**
   - O microsserviço Go (`services/parser/`) utiliza gRPC sobre HTTP/2 sem TLS (`plaintext`) projetado para comunicação interna de baixa latência em rede privada de containers.
   - No plano gratuito do Render, serviços gratuitos não possuem *Private Network* liberada sem cartão/plano pago, e expor um servidor gRPC interno diretamente à internet pública sem mTLS violaria boas práticas de segurança.
   - Graças ao padrão de **Degradação Graciosa (Fallback Local)** implementado no adaptador [`GrpcLogicParserAdapter`](../../api/src/main/java/com/sislogica/api/infrastructure/grpc/GrpcLogicParserAdapter.java) (T6), quando o cliente gRPC na nuvem encontra `Status.UNAVAILABLE` ou `Status.DEADLINE_EXCEEDED` (após o prazo configurado de `500ms`), ele registra um aviso estruturado em log e delega instantaneamente a análise da AST e a avaliação da tabela-verdade ao motor puro de domínio local (`ValidadorEquivalenciaDomainService`).
   - Com isso, **100% das rotas da API** (`/health`, `/api/v1/turmas`, `/api/v1/silogismos`, `/api/v1/exercicios` e `/api/v1/equivalencia`) permanecem operacionais no ar sem erro `500`, enquanto a comunicação gRPC ponta a ponta entre Quarkus e Go é validada integralmente no `docker compose up --build` e na suíte automatizada do CI.

---

## 3. Alternativas Consideradas

| Alternativa | Prós | Contras / Motivo do descarte |
|---|---|---|
| **Render (Web Service Docker) + Neon (PostgreSQL Serverless)** *(Escolhida)* | Deploy declarativo via `render.yaml` + `api/Dockerfile`, health check nativo em `/health`, PostgreSQL 16 gerenciado gratuito no Neon sem expiração rápida | *Cold start* (~30–50s) no plano gratuito após 15 minutos de inatividade |
| **Subir PostgreSQL dentro do próprio container da API** | Zero configuração externa | **Antipadrão grave:** perda total de dados a cada redeploy/reinício de container (filesystem efêmero) e acoplamento indevido entre estado e aplicação |
| **Executar SQL manualmente no painel do Neon** | Simples na primeira vez | Propenso a erro humano, sem rastreabilidade de versão e proibido pela rubrica (exigido uso de Flyway automático) |
| **Expor o serviço Go gRPC na internet pública sem autenticação/mTLS** | Permitiria chamada remota entre dois Web Services gratuitos | Inseguro e sujeito a bloqueios/limitações de proxy HTTP/1.1 em planos gratuitos; a degradação graciosa resolve o cenário de nuvem com segurança |

---

## 4. Consequências

### Positivas
- **Persistência confiável e segura:** dados armazenados no Neon com TLS ativo e schema 100% controlado pelas migrações Flyway `V1`–`V5`.
- **Segurança de credenciais:** nenhum segredo ou senha de produção consta no histórico Git; o arquivo `example.env` documenta apenas chaves locais de desenvolvimento.
- **Alta disponibilidade funcional:** mesmo sem o microsserviço Go ativo na nuvem gratuita, os endpoints de equivalência lógica e correção de exercícios respondem dentro do prazo via fallback de domínio, comprovando o desacoplamento de Clean Architecture.

### Negativas e Mitigações
- **Inatividade no plano gratuito (Spin-down):** o container no Render hiberna após períodos sem tráfego; a primeira requisição ao `/health` pode levar cerca de 40 segundos para acordar a instância, respondendo em poucos milissegundos nas chamadas seguintes.
