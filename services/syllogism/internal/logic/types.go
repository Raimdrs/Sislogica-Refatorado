package logic

import (
	"fmt"
	"strings"
)

// Quantifier representa os quatro tipos clássicos de proposições categóricas aristotélicas.
type Quantifier string

const (
	QuantifierA Quantifier = "A" // Universal Afirmativa (Todo S é P)
	QuantifierE Quantifier = "E" // Universal Negativa (Nenhum S é P)
	QuantifierI Quantifier = "I" // Particular Afirmativa (Algum S é P)
	QuantifierO Quantifier = "O" // Particular Negativa (Algum S não é P)
)

// ParseQuantifier converte uma string em Quantifier válido.
func ParseQuantifier(s string) (Quantifier, error) {
	upper := strings.ToUpper(strings.TrimSpace(s))
	switch upper {
	case "A":
		return QuantifierA, nil
	case "E":
		return QuantifierE, nil
	case "I":
		return QuantifierI, nil
	case "O":
		return QuantifierO, nil
	default:
		return "", fmt.Errorf("quantificador inválido: %q (deve ser A, E, I ou O)", s)
	}
}

// IsValid verifica se o quantificador é A, E, I ou O.
func (q Quantifier) IsValid() bool {
	return q == QuantifierA || q == QuantifierE || q == QuantifierI || q == QuantifierO
}

// IsUniversal indica se a proposição é universal (A ou E).
func (q Quantifier) IsUniversal() bool {
	return q == QuantifierA || q == QuantifierE
}

// IsParticular indica se a proposição é particular (I ou O).
func (q Quantifier) IsParticular() bool {
	return q == QuantifierI || q == QuantifierO
}

// IsAffirmative indica se a proposição é afirmativa (A ou I).
func (q Quantifier) IsAffirmative() bool {
	return q == QuantifierA || q == QuantifierI
}

// IsNegative indica se a proposição é negativa (E ou O).
func (q Quantifier) IsNegative() bool {
	return q == QuantifierE || q == QuantifierO
}

// Description retorna a descrição em português da proposição categórica.
func (q Quantifier) Description() string {
	switch q {
	case QuantifierA:
		return "Universal Afirmativa (Todo S é P)"
	case QuantifierE:
		return "Universal Negativa (Nenhum S é P)"
	case QuantifierI:
		return "Particular Afirmativa (Algum S é P)"
	case QuantifierO:
		return "Particular Negativa (Algum S não é P)"
	default:
		return "Desconhecido"
	}
}

// Proposition representa uma proposição categórica com quantificador, sujeito e predicado.
type Proposition struct {
	Quantifier      Quantifier `json:"quantifier"`
	Subject         string     `json:"subject"`
	Predicate       string     `json:"predicate"`
	Transliteration string     `json:"transliteration,omitempty"`
}

// NormalizeTerms normaliza os termos removendo espaços em branco excessivos e padronizando maiúsculas/minúsculas.
func (p Proposition) NormalizeTerms() Proposition {
	return Proposition{
		Quantifier:      Quantifier(strings.ToUpper(strings.TrimSpace(string(p.Quantifier)))),
		Subject:         strings.TrimSpace(p.Subject),
		Predicate:       strings.TrimSpace(p.Predicate),
		Transliteration: strings.TrimSpace(p.Transliteration),
	}
}

// Syllogism representa um silogismo aristotélico composto por premissa maior, premissa menor e conclusão.
type Syllogism struct {
	Major      Proposition `json:"major"`
	Minor      Proposition `json:"minor"`
	Conclusion Proposition `json:"conclusion"`
}

// NormalizeTermKey retorna a chave normalizada para identificar e comparar termos.
// Se o termo for a notação canônica aristotélica ("T" para maior, "t" para menor, "M"/"m" para médio),
// a distinção entre "T" (Maior) e "t" (Menor) é estritamente preservada ("T" != "t").
// Para palavras e nomes da linguagem natural (ex: "Homens", "homens"), normaliza para minúsculas.
func NormalizeTermKey(term string) string {
	trimmed := strings.TrimSpace(term)
	if trimmed == "T" || trimmed == "t" {
		return trimmed // Preserva "T" (Maior) e "t" (Menor) como termos distintos!
	}
	if strings.EqualFold(trimmed, "m") {
		return "M"
	}
	return strings.ToLower(trimmed)
}

// TermsMatch compara se dois termos são equivalentes, respeitando a distinção canônica T != t.
func TermsMatch(term1, term2 string) bool {
	return NormalizeTermKey(term1) == NormalizeTermKey(term2)
}

// IdentifiedTerms guarda a correlação dos termos identificados no argumento.
type IdentifiedTerms struct {
	MajorTerm  string `json:"major_term"`  // Termo Maior (T) - predicado da conclusão
	MinorTerm  string `json:"minor_term"`  // Termo Menor (t) - sujeito da conclusão
	MiddleTerm string `json:"middle_term"` // Termo Médio (M) - termo comum às premissas
	AllTerms   []string `json:"all_terms"` // Todos os termos distintos encontrados
}

// ValidationRuleResult descreve o resultado de uma regra de validação individual (V1..V12).
type ValidationRuleResult struct {
	Code        string `json:"code"`                  // Ex: V1, V2, etc.
	Name        string `json:"name"`                  // Nome da validação
	Passed      bool   `json:"passed"`                // Status: true = aprovado, false = reprovado
	Fallacy     string `json:"fallacy,omitempty"`     // Falácia cometida em caso de falha
	Details     string `json:"details"`               // Descrição ou diagnóstico explicativo
}

// ValidationOptions define opções de validação.
type ValidationOptions struct {
	// StrictBoolean: quando true, falhas em V12 tornam o silogismo inválido (lógica booleana moderna).
	// Quando false, permite modos com pressuposição existencial (lógica aristotélica clássica).
	StrictBoolean bool `json:"strict_boolean"`
}

// ValidationResult é o resultado consolidado da validação de um silogismo.
type ValidationResult struct {
	Valid             bool                   `json:"valid"`              // Validade final segundo a política escolhida
	ValidAristotelian bool                   `json:"valid_aristotelian"` // Válido na perspectiva aristotélica clássica
	ValidBoolean       bool                   `json:"valid_boolean"`      // Válido na perspectiva booleana/moderna
	Mood              string                 `json:"mood"`               // Ex: "AAA-1", "EAE-2"
	Figure            int                    `json:"figure"`             // 1, 2, 3, 4 (ou 0 se inválido estruturalmente)
	TraditionalName   string                 `json:"traditional_name"`   // Ex: Barbara, Celarent, Cesare, etc.
	Terms             IdentifiedTerms        `json:"terms"`              // Mapeamento dos termos
	Rules             []ValidationRuleResult `json:"rules"`              // Lista de resultados V1..V12
	Fallacies         []string               `json:"fallacies"`          // Lista resumida de falácias detectadas
}
