# Build stage
FROM golang:1.22-alpine AS builder

WORKDIR /app
COPY go.mod ./
COPY internal/ internal/
COPY cmd/ cmd/

RUN CGO_ENABLED=0 GOOS=linux go build -ldflags="-w -s" -o /validator ./cmd/validator/main.go

# Run stage
FROM alpine:3.20

RUN apk --no-cache add ca-certificates curl

WORKDIR /app
COPY --from=builder /validator /app/validator

EXPOSE 50052

HEALTHCHECK --interval=5s --timeout=3s --retries=5 \
  CMD ["/app/validator", "-healthcheck"]

ENTRYPOINT ["/app/validator"]
