package main

import (
	"context"
	"fmt"
	"log/slog"
	"net"
	"os"
	"os/signal"
	"syscall"
	"time"

	"github.com/sislogica/services/parser/internal/domain"
	"github.com/sislogica/services/parser/internal/grpcserver"
	"google.golang.org/grpc"
	"google.golang.org/grpc/credentials/insecure"
	"google.golang.org/grpc/health/grpc_health_v1"
)

func main() {
	port := os.Getenv("GRPC_PORT")
	if port == "" {
		port = "50051"
	}

	if len(os.Args) > 1 && (os.Args[1] == "-healthcheck" || os.Args[1] == "--healthcheck") {
		if err := runHealthCheck(port); err != nil {
			fmt.Fprintf(os.Stderr, "healthcheck falhou: %v\n", err)
			os.Exit(1)
		}
		os.Exit(0)
	}

	logger := slog.New(slog.NewJSONHandler(os.Stdout, nil))

	lis, err := net.Listen("tcp", ":"+port)
	if err != nil {
		logger.Error("falha ao abrir porta gRPC", "port", port, "error", err)
		os.Exit(1)
	}

	engine := domain.NewLogicEngine(nil)
	srv, healthSrv := grpcserver.NewServer(engine)

	ctx, stop := signal.NotifyContext(context.Background(), os.Interrupt, syscall.SIGTERM)
	defer stop()

	serveErr := make(chan error, 1)
	go func() {
		logger.Info("Sílógica Logic Parser gRPC Service iniciado", "port", port, "service", grpcserver.ServiceName)
		serveErr <- srv.Serve(lis)
	}()

	select {
	case err := <-serveErr:
		if err != nil {
			logger.Error("servidor gRPC encerrado com erro", "error", err)
			os.Exit(1)
		}
	case <-ctx.Done():
		logger.Info("sinal de encerramento recebido; iniciando GracefulStop")
		healthSrv.Shutdown()
		srv.GracefulStop()
		logger.Info("servidor gRPC encerrado graciosamente")
	}
}

func runHealthCheck(port string) error {
	ctx, cancel := context.WithTimeout(context.Background(), 2*time.Second)
	defer cancel()

	conn, err := grpc.NewClient(
		"127.0.0.1:"+port,
		grpc.WithTransportCredentials(insecure.NewCredentials()),
	)
	if err != nil {
		return err
	}
	defer conn.Close()

	client := grpc_health_v1.NewHealthClient(conn)
	resp, err := client.Check(ctx, &grpc_health_v1.HealthCheckRequest{
		Service: grpcserver.ServiceName,
	})
	if err != nil {
		return err
	}
	if resp.GetStatus() != grpc_health_v1.HealthCheckResponse_SERVING {
		return fmt.Errorf("status inesperado: %v", resp.GetStatus())
	}
	return nil
}
