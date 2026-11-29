# ==============================================================================
# Stage 1: Build da API Quarkus (com geração de stubs gRPC/Protobuf)
# ==============================================================================
FROM eclipse-temurin:21-jdk AS build

WORKDIR /workspace

# Copia o Maven Wrapper e o pom.xml primeiro para aproveitar cache de camadas
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copia o código-fonte e contratos .proto e empacota em modo fast-jar
COPY src/ src/
RUN ./mvnw package -DskipTests -B

# ==============================================================================
# Stage 2: Imagem final mínima de execução (JRE 21 Alpine)
# ==============================================================================
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

# Usuário não-root por segurança
RUN addgroup -S sislogica && adduser -S sislogica -G sislogica

# Copia apenas os artefatos do fast-jar gerados pelo Quarkus
COPY --from=build --chown=sislogica:sislogica /workspace/target/quarkus-app/lib/ /app/lib/
COPY --from=build --chown=sislogica:sislogica /workspace/target/quarkus-app/*.jar /app/
COPY --from=build --chown=sislogica:sislogica /workspace/target/quarkus-app/app/ /app/app/
COPY --from=build --chown=sislogica:sislogica /workspace/target/quarkus-app/quarkus/ /app/quarkus/

USER sislogica

EXPOSE 8080

HEALTHCHECK --interval=10s --timeout=5s --start-period=15s --retries=5 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/health || exit 1

ENTRYPOINT ["java", "-Dquarkus.http.host=0.0.0.0", "-jar", "/app/quarkus-run.jar"]
