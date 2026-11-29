package main

import (
	"encoding/json"
	"flag"
	"fmt"
	"io"
	"log/slog"
	"net/http"
	"os"

	"github.com/sislogica/services/syllogism/internal/logic"
)

// RequestDTO modelo da requisição HTTP de redução
type RequestDTO struct {
	Major      PropositionDTO `json:"major"`
	Minor      PropositionDTO `json:"minor"`
	Conclusion PropositionDTO `json:"conclusion"`
}

// PropositionDTO modelo de proposição categórica
type PropositionDTO struct {
	Quantifier string `json:"quantifier"`
	Subject    string `json:"subject"`
	Predicate  string `json:"predicate"`
}

func main() {
	port := os.Getenv("PORT")
	if port == "" {
		port = "50053"
	}

	healthCheck := flag.Bool("healthcheck", false, "Executa verificação de saúde local")
	flag.Parse()

	if *healthCheck {
		resp, err := http.Get("http://127.0.0.1:" + port + "/health")
		if err != nil || resp.StatusCode != http.StatusOK {
			fmt.Fprintf(os.Stderr, "healthcheck falhou: %v\n", err)
			os.Exit(1)
		}
		os.Exit(0)
	}

	logger := slog.New(slog.NewJSONHandler(os.Stdout, nil))
	reducer := logic.NewReducer()

	mux := http.NewServeMux()

	// Health Check
	mux.HandleFunc("GET /health", func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("Content-Type", "application/json")
		_ = json.NewEncoder(w).Encode(map[string]string{
			"status":  "UP",
			"service": "sislogica-syllogism-reducer",
		})
	})

	// Endpoint de Redução
	mux.HandleFunc("POST /reduce", func(w http.ResponseWriter, r *http.Request) {
		body, err := io.ReadAll(r.Body)
		if err != nil {
			http.Error(w, `{"error":"falha ao ler corpo da requisição"}`, http.StatusBadRequest)
			return
		}
		defer r.Body.Close()

		var req RequestDTO
		if err := json.Unmarshal(body, &req); err != nil {
			http.Error(w, fmt.Sprintf(`{"error":"JSON inválido: %v"}`, err), http.StatusBadRequest)
			return
		}

		qMajor, errM := logic.ParseQuantifier(req.Major.Quantifier)
		qMinor, errm := logic.ParseQuantifier(req.Minor.Quantifier)
		qConc, errC := logic.ParseQuantifier(req.Conclusion.Quantifier)

		if errM != nil || errm != nil || errC != nil {
			w.Header().Set("Content-Type", "application/json")
			w.WriteHeader(http.StatusBadRequest)
			_ = json.NewEncoder(w).Encode(map[string]interface{}{
				"error": "Quantificador inválido (deve ser A, E, I ou O)",
			})
			return
		}

		syllogism := logic.Syllogism{
			Major: logic.Proposition{
				Quantifier: qMajor,
				Subject:    req.Major.Subject,
				Predicate:  req.Major.Predicate,
			},
			Minor: logic.Proposition{
				Quantifier: qMinor,
				Subject:    req.Minor.Subject,
				Predicate:  req.Minor.Predicate,
			},
			Conclusion: logic.Proposition{
				Quantifier: qConc,
				Subject:    req.Conclusion.Subject,
				Predicate:  req.Conclusion.Predicate,
			},
		}

		result, err := reducer.Reduce(syllogism)
		if err != nil {
			w.Header().Set("Content-Type", "application/json")
			w.WriteHeader(http.StatusBadRequest)
			_ = json.NewEncoder(w).Encode(map[string]interface{}{
				"error": err.Error(),
			})
			return
		}

		w.Header().Set("Content-Type", "application/json")
		w.WriteHeader(http.StatusOK)
		_ = json.NewEncoder(w).Encode(result)
	})

	server := &http.Server{
		Addr:    ":" + port,
		Handler: mux,
	}

	logger.Info("Sílógica Syllogism Reducer Microservice iniciado", "port", port)
	if err := server.ListenAndServe(); err != nil && err != http.ErrServerClosed {
		logger.Error("falha ao iniciar servidor HTTP", "error", err)
		os.Exit(1)
	}
}
