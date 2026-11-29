# Build stage
FROM golang:1.22-alpine AS builder

WORKDIR /app
COPY go.mod ./
COPY internal/ internal/
COPY cmd/ cmd/

RUN CGO_ENABLED=0 GOOS=linux go build -ldflags="-w -s" -o /app/validator ./cmd/validator/main.go
RUN CGO_ENABLED=0 GOOS=linux go build -ldflags="-w -s" -o /app/reducer ./cmd/reducer/main.go

# Run stage
FROM alpine:3.20

RUN apk --no-cache add ca-certificates curl

WORKDIR /app
COPY --from=builder /app/validator /app/validator
COPY --from=builder /app/reducer /app/reducer

EXPOSE 50052 50053

CMD ["/app/validator"]
