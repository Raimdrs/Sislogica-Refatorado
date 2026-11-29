# ==============================================================================
# Stage 1: Compilação do microsserviço Go (binário estático)
# ==============================================================================
FROM golang:1.22-alpine AS build

WORKDIR /src

# Copia manifesto de módulos primeiro para cache de dependências
COPY go.mod go.sum ./
RUN go mod download

# Copia código-fonte e compila binário estático enxuto
COPY . .
RUN CGO_ENABLED=0 GOOS=linux go build -trimpath -ldflags="-s -w" -o /out/parser .

# ==============================================================================
# Stage 2: Imagem final mínima (Alpine sem dependências de compilação)
# ==============================================================================
FROM alpine:3.20 AS runtime

WORKDIR /app

RUN addgroup -S sislogica && adduser -S sislogica -G sislogica

COPY --from=build --chown=sislogica:sislogica /out/parser /app/parser

USER sislogica

ENV GRPC_PORT=50051
EXPOSE 50051

HEALTHCHECK --interval=5s --timeout=3s --start-period=5s --retries=5 \
  CMD ["/app/parser", "-healthcheck"]

ENTRYPOINT ["/app/parser"]
