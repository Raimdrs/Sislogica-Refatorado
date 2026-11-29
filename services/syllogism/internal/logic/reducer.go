package logic

import (
	"fmt"
	"strings"
)

// ReductionStep descreve uma etapa formal da redução do silogismo para a 1ª figura.
type ReductionStep struct {
	StepNumber  int    `json:"step_number"`
	Operation   string `json:"operation"`   // Ex: "s (conversio simplex)", "m (mutatio praemissarum)", "p (conversio per accidens)", "c (per impossibile)"
	Description string `json:"description"` // Explicação didática da transformação
}

// ReductionResult representa o resultado completo da redução de um silogismo para a 1ª figura.
type ReductionResult struct {
	Reducible         bool            `json:"reducible"`
	OriginalMood      string          `json:"original_mood"`
	OriginalName      string          `json:"original_name"`
	TargetMood        string          `json:"target_mood"`        // Ex: "AAA-1", "EAE-1", "AII-1", "EIO-1"
	TargetName        string          `json:"target_name"`        // Barbara, Celarent, Darii, Ferio
	IndirectReduction bool            `json:"indirect_reduction"` // true se for redução por absurdo / per impossibile (Baroco, Bocardo)
	ReducedSyllogism  Syllogism       `json:"reduced_syllogism"`  // Silogismo resultante na 1ª figura
	Steps             []ReductionStep `json:"steps"`              // Passos didáticos detalhados
	Explanation       string          `json:"explanation"`        // Síntese explicativa
}

// Reducer encapsula a lógica de redução aristotélica dos modos das figuras 2, 3 e 4 para a 1ª figura.
type Reducer struct {
	validator *Validator
}

// NewReducer cria uma nova instância do Reducer.
func NewReducer() *Reducer {
	return &Reducer{
		validator: NewValidator(ValidationOptions{StrictBoolean: false}),
	}
}

// ConversioSimplex executa a conversão simples (troca sujeito e predicado mantendo quantidade e qualidade).
// Válida formalmente apenas para proposições E (Nenhum S é P <=> Nenhum P é S) e I (Algum S é P <=> Algum P é S).
func ConversioSimplex(p Proposition) (Proposition, error) {
	if p.Quantifier != QuantifierE && p.Quantifier != QuantifierI {
		return p, fmt.Errorf("conversio simplex só é válida para proposições E e I, recebido: %s", p.Quantifier)
	}
	return Proposition{
		Quantifier: p.Quantifier,
		Subject:    p.Predicate,
		Predicate:  p.Subject,
	}, nil
}

// ConversioPerAccidens executa a conversão por limitação/acidente (troca sujeito e predicado reduzindo universal para particular).
// Válida formalmente para proposições A (Todo S é P => Algum P é S) e E (Nenhum S é P => Algum P não é S).
func ConversioPerAccidens(p Proposition) (Proposition, error) {
	switch p.Quantifier {
	case QuantifierA:
		return Proposition{
			Quantifier: QuantifierI,
			Subject:    p.Predicate,
			Predicate:  p.Subject,
		}, nil
	case QuantifierE:
		return Proposition{
			Quantifier: QuantifierO,
			Subject:    p.Predicate,
			Predicate:  p.Subject,
		}, nil
	default:
		return p, fmt.Errorf("conversio per accidens requer proposição universal (A ou E), recebido: %s", p.Quantifier)
	}
}

// Contradictory retorna a contraditória formal de uma proposição categórica (usada na redução indireta 'c').
// A contraditória de A é O; de E é I; de I é E; de O é A.
func Contradictory(p Proposition) Proposition {
	var q Quantifier
	switch p.Quantifier {
	case QuantifierA:
		q = QuantifierO
	case QuantifierE:
		q = QuantifierI
	case QuantifierI:
		q = QuantifierE
	case QuantifierO:
		q = QuantifierA
	}
	return Proposition{
		Quantifier: q,
		Subject:    p.Subject,
		Predicate:  p.Predicate,
	}
}

// Reduce reduz um silogismo válido das figuras 2, 3 ou 4 para o modo perfeito correspondente da 1ª figura.
func (r *Reducer) Reduce(s Syllogism) (*ReductionResult, error) {
	valRes := r.validator.Validate(s)
	if !valRes.ValidAristotelian {
		return nil, fmt.Errorf("o silogismo informado é inválido formalmente: %s", strings.Join(valRes.Fallacies, "; "))
	}

	if valRes.Figure == 1 {
		return &ReductionResult{
			Reducible:    false,
			OriginalMood: valRes.Mood,
			OriginalName: valRes.TraditionalName,
			Explanation:  fmt.Sprintf("O silogismo já pertence à 1ª Figura (%s - %s) e, portanto, é um modo perfeito que não necessita de redução.", valRes.Mood, valRes.TraditionalName),
		}, nil
	}

	name := strings.ToUpper(valRes.TraditionalName)
	switch name {

	// =========================================================================
	// 2ª FIGURA (Cesare, Camestres, Festino, Baroco)
	// =========================================================================

	case "CESARE":
		// Cesare (EAE-2):
		// Maior: Nenhum T é M (E)
		// Menor: Todo t é M (A)
		// Conclusão: Nenhum t é T (E)
		// Redução direta para Celarent (EAE-1): 's' após a primeira vogal E (conversio simplex da maior)
		convMajor, err := ConversioSimplex(s.Major)
		if err != nil {
			return nil, err
		}
		reduced := Syllogism{
			Major:      convMajor,
			Minor:      s.Minor,
			Conclusion: s.Conclusion,
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "s (conversio simplex na Premissa Maior)",
				Description: fmt.Sprintf("Converte a Premissa Maior %s(%s, %s) em %s(%s, %s) por conversão simples.", s.Major.Quantifier, s.Major.Subject, s.Major.Predicate, convMajor.Quantifier, convMajor.Subject, convMajor.Predicate),
			},
			{
				StepNumber:  2,
				Operation:   "Alinhamento para Celarent (EAE-1)",
				Description: "Com a maior convertida, o termo médio passa a ser sujeito da maior e predicado da menor, configurando a 1ª Figura (Celarent).",
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "EAE-1",
			TargetName:       "Celarent",
			ReducedSyllogism: reduced,
			Steps:            steps,
			Explanation:      "Redução direta de Cesare para Celarent por conversão simples da premissa maior.",
		}, nil

	case "CAMESTRES":
		// Camestres (AEE-2):
		// Maior: Todo T é M (A)
		// Menor: Nenhum t é M (E)
		// Conclusão: Nenhum t é T (E)
		// 'm': transposição de premissas (menor vira maior, maior vira menor)
		// 's' na menor original (nova maior): conversio simplex de Nenhum t é M => Nenhum M é t
		// 's' final: conversio simplex da conclusão: Nenhum T é t => Nenhum t é T
		convOrigMinor, err := ConversioSimplex(s.Minor)
		if err != nil {
			return nil, err
		}
		newMajor := convOrigMinor // Nenhum M é t
		newMinor := s.Major       // Todo T é M
		reducedConclusion := Proposition{
			Quantifier: QuantifierE,
			Subject:    s.Conclusion.Predicate,
			Predicate:  s.Conclusion.Subject,
		} // Nenhum T é t
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "m (mutatio praemissarum)",
				Description: "Transposição das premissas: a Premissa Menor passa a ser a Maior e a Maior passa a ser Menor.",
			},
			{
				StepNumber:  2,
				Operation:   "s (conversio simplex na nova Maior)",
				Description: fmt.Sprintf("Converte a premissa %s(%s, %s) para %s(%s, %s).", s.Minor.Quantifier, s.Minor.Subject, s.Minor.Predicate, newMajor.Quantifier, newMajor.Subject, newMajor.Predicate),
			},
			{
				StepNumber:  3,
				Operation:   "Dedução em Celarent e s (conversão da conclusão)",
				Description: fmt.Sprintf("A 1ª Figura (Celarent) conclui %s(%s, %s), que por conversão simples ('s' final) produz a conclusão original %s(%s, %s).", reducedConclusion.Quantifier, reducedConclusion.Subject, reducedConclusion.Predicate, s.Conclusion.Quantifier, s.Conclusion.Subject, s.Conclusion.Predicate),
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "EAE-1",
			TargetName:       "Celarent",
			ReducedSyllogism: Syllogism{Major: newMajor, Minor: newMinor, Conclusion: reducedConclusion},
			Steps:            steps,
			Explanation:      "Redução de Camestres para Celarent mediante troca de premissas e conversão simples da nova premissa maior e da conclusão.",
		}, nil

	case "FESTINO":
		// Festino (EIO-2):
		// Maior: Nenhum T é M (E)
		// Menor: Algum t é M (I)
		// Conclusão: Algum t não é T (O)
		// 's' após a 1ª vogal: conversio simplex da maior E(T, M) => E(M, T)
		convMajor, err := ConversioSimplex(s.Major)
		if err != nil {
			return nil, err
		}
		reduced := Syllogism{
			Major:      convMajor,
			Minor:      s.Minor,
			Conclusion: s.Conclusion,
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "s (conversio simplex na Premissa Maior)",
				Description: fmt.Sprintf("Converte a Premissa Maior %s(%s, %s) para %s(%s, %s).", s.Major.Quantifier, s.Major.Subject, s.Major.Predicate, convMajor.Quantifier, convMajor.Subject, convMajor.Predicate),
			},
			{
				StepNumber:  2,
				Operation:   "Alinhamento para Ferio (EIO-1)",
				Description: "Com a maior convertida, o silogismo assume a forma perfeita Ferio na 1ª Figura.",
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "EIO-1",
			TargetName:       "Ferio",
			ReducedSyllogism: reduced,
			Steps:            steps,
			Explanation:      "Redução direta de Festino para Ferio por conversão simples da premissa maior.",
		}, nil

	case "BAROCO":
		// Baroco (AOO-2):
		// Maior: Todo T é M (A)
		// Menor: Algum t não é M (O)
		// Conclusão: Algum t não é T (O)
		// 'c': redução indireta (per impossibile / por absurdo) para Barbara (AAA-1)
		contradictoryConclusion := Contradictory(s.Conclusion) // Todo t é T (A)
		reduced := Syllogism{
			Major:      s.Major,                 // Todo T é M (A)
			Minor:      contradictoryConclusion, // Todo t é T (A)
			Conclusion: Proposition{Quantifier: QuantifierA, Subject: s.Conclusion.Subject, Predicate: s.Major.Predicate}, // Todo t é M (A)
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "c (hipótese da contraditória da conclusão)",
				Description: fmt.Sprintf("Assume por hipótese a contraditória da conclusão %s(%s, %s), que é %s(%s, %s).", s.Conclusion.Quantifier, s.Conclusion.Subject, s.Conclusion.Predicate, contradictoryConclusion.Quantifier, contradictoryConclusion.Subject, contradictoryConclusion.Predicate),
			},
			{
				StepNumber:  2,
				Operation:   "Dedução em Barbara (AAA-1)",
				Description: fmt.Sprintf("Combinando a Premissa Maior original %s(%s, %s) com a hipótese %s(%s, %s), deduz-se em Barbara: %s(%s, %s).", s.Major.Quantifier, s.Major.Subject, s.Major.Predicate, contradictoryConclusion.Quantifier, contradictoryConclusion.Subject, contradictoryConclusion.Predicate, reduced.Conclusion.Quantifier, reduced.Conclusion.Subject, reduced.Conclusion.Predicate),
			},
			{
				StepNumber:  3,
				Operation:   "Contradição / Reductio ad Absurdum",
				Description: fmt.Sprintf("A conclusão deduzida %s(%s, %s) contradiz frontalmente a Premissa Menor original verdadeira %s(%s, %s). Portanto, a hipótese é falsa e a conclusão original de Baroco é necessariamente verdadeira.", reduced.Conclusion.Quantifier, reduced.Conclusion.Subject, reduced.Conclusion.Predicate, s.Minor.Quantifier, s.Minor.Subject, s.Minor.Predicate),
			},
		}
		return &ReductionResult{
			Reducible:         true,
			OriginalMood:      valRes.Mood,
			OriginalName:      valRes.TraditionalName,
			TargetMood:        "AAA-1",
			TargetName:        "Barbara",
			IndirectReduction: true,
			ReducedSyllogism:  reduced,
			Steps:             steps,
			Explanation:       "Redução indireta (per impossibile) de Baroco para Barbara demonstrando que a negação da conclusão contradiz a premissa menor.",
		}, nil

	// =========================================================================
	// 3ª FIGURA (Darapti, Disamis, Datisi, Felapton, Bocardo, Ferison)
	// =========================================================================

	case "DARAPTI":
		// Darapti (AAI-3):
		// Maior: Todo M é T (A)
		// Menor: Todo M é t (A)
		// Conclusão: Algum t é T (I)
		// 'p' na menor: conversio per accidens de Todo M é t => Algum t é M (I)
		convMinor, err := ConversioPerAccidens(s.Minor)
		if err != nil {
			return nil, err
		}
		reduced := Syllogism{
			Major:      s.Major,
			Minor:      convMinor,
			Conclusion: s.Conclusion,
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "p (conversio per accidens na Premissa Menor)",
				Description: fmt.Sprintf("Converte a Premissa Menor %s(%s, %s) em %s(%s, %s) por conversão por acidente.", s.Minor.Quantifier, s.Minor.Subject, s.Minor.Predicate, convMinor.Quantifier, convMinor.Subject, convMinor.Predicate),
			},
			{
				StepNumber:  2,
				Operation:   "Alinhamento para Darii (AII-1)",
				Description: "Com a premissa menor convertida em particular afirmativa, obtém-se o modo perfeito Darii na 1ª Figura.",
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "AII-1",
			TargetName:       "Darii",
			ReducedSyllogism: reduced,
			Steps:            steps,
			Explanation:      "Redução direta de Darapti para Darii por conversão por acidente da premissa menor.",
		}, nil

	case "DISAMIS":
		// Disamis (IAI-3):
		// Maior: Algum M é T (I)
		// Menor: Todo M é t (A)
		// Conclusão: Algum t é T (I)
		// 'm': transposição de premissas (menor vira maior: Todo M é t)
		// 's' na maior original (nova menor): Algum M é T => Algum T é M
		// 's' final: conversão simples da conclusão reduzida Algum T é t => Algum t é T
		convOrigMajor, err := ConversioSimplex(s.Major)
		if err != nil {
			return nil, err
		}
		newMajor := s.Minor       // Todo M é t (A)
		newMinor := convOrigMajor // Algum T é M (I)
		reducedConclusion := Proposition{
			Quantifier: QuantifierI,
			Subject:    s.Conclusion.Predicate,
			Predicate:  s.Conclusion.Subject,
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "m (mutatio praemissarum)",
				Description: "Transposição das premissas: a Premissa Menor torna-se a Maior e a Maior torna-se a Menor.",
			},
			{
				StepNumber:  2,
				Operation:   "s (conversio simplex na nova Menor)",
				Description: fmt.Sprintf("Converte a premissa %s(%s, %s) para %s(%s, %s).", s.Major.Quantifier, s.Major.Subject, s.Major.Predicate, newMinor.Quantifier, newMinor.Subject, newMinor.Predicate),
			},
			{
				StepNumber:  3,
				Operation:   "Dedução em Darii e s (conversão da conclusão)",
				Description: fmt.Sprintf("Deduz em Darii %s(%s, %s), que por conversão simples ('s' final) produz a conclusão original %s(%s, %s).", reducedConclusion.Quantifier, reducedConclusion.Subject, reducedConclusion.Predicate, s.Conclusion.Quantifier, s.Conclusion.Subject, s.Conclusion.Predicate),
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "AII-1",
			TargetName:       "Darii",
			ReducedSyllogism: Syllogism{Major: newMajor, Minor: newMinor, Conclusion: reducedConclusion},
			Steps:            steps,
			Explanation:      "Redução de Disamis para Darii por transposição de premissas e conversão simples da premissa menor e da conclusão.",
		}, nil

	case "DATISI":
		// Datisi (AII-3):
		// Maior: Todo M é T (A)
		// Menor: Algum M é t (I)
		// Conclusão: Algum t é T (I)
		// 's' na menor: Algum M é t => Algum t é M
		convMinor, err := ConversioSimplex(s.Minor)
		if err != nil {
			return nil, err
		}
		reduced := Syllogism{
			Major:      s.Major,
			Minor:      convMinor,
			Conclusion: s.Conclusion,
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "s (conversio simplex na Premissa Menor)",
				Description: fmt.Sprintf("Converte a Premissa Menor %s(%s, %s) para %s(%s, %s).", s.Minor.Quantifier, s.Minor.Subject, s.Minor.Predicate, convMinor.Quantifier, convMinor.Subject, convMinor.Predicate),
			},
			{
				StepNumber:  2,
				Operation:   "Alinhamento para Darii (AII-1)",
				Description: "Configura o modo Darii na 1ª Figura.",
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "AII-1",
			TargetName:       "Darii",
			ReducedSyllogism: reduced,
			Steps:            steps,
			Explanation:      "Redução direta de Datisi para Darii por conversão simples da premissa menor.",
		}, nil

	case "FELAPTON":
		// Felapton (EAO-3):
		// Maior: Nenhum M é T (E)
		// Menor: Todo M é t (A)
		// Conclusão: Algum t não é T (O)
		// 'p' na menor: conversio per accidens de Todo M é t => Algum t é M (I)
		convMinor, err := ConversioPerAccidens(s.Minor)
		if err != nil {
			return nil, err
		}
		reduced := Syllogism{
			Major:      s.Major,
			Minor:      convMinor,
			Conclusion: s.Conclusion,
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "p (conversio per accidens na Premissa Menor)",
				Description: fmt.Sprintf("Converte a Premissa Menor %s(%s, %s) em %s(%s, %s) por limitação.", s.Minor.Quantifier, s.Minor.Subject, s.Minor.Predicate, convMinor.Quantifier, convMinor.Subject, convMinor.Predicate),
			},
			{
				StepNumber:  2,
				Operation:   "Alinhamento para Ferio (EIO-1)",
				Description: "Configura a 1ª Figura perfeita sob o modo Ferio.",
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "EIO-1",
			TargetName:       "Ferio",
			ReducedSyllogism: reduced,
			Steps:            steps,
			Explanation:      "Redução direta de Felapton para Ferio por conversão por acidente da premissa menor.",
		}, nil

	case "BOCARDO":
		// Bocardo (OAO-3):
		// Maior: Algum M não é T (O)
		// Menor: Todo M é t (A)
		// Conclusão: Algum t não é T (O)
		// 'c': redução indireta (per impossibile) para Barbara (AAA-1)
		contradictoryConclusion := Contradictory(s.Conclusion) // Todo t é T (A)
		reduced := Syllogism{
			Major:      contradictoryConclusion, // Todo t é T (A)
			Minor:      s.Minor,                 // Todo M é t (A)
			Conclusion: Proposition{Quantifier: QuantifierA, Subject: s.Minor.Subject, Predicate: contradictoryConclusion.Predicate}, // Todo M é T (A)
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "c (hipótese da contraditória da conclusão)",
				Description: fmt.Sprintf("Assume por hipótese a contraditória da conclusão %s(%s, %s), que é %s(%s, %s).", s.Conclusion.Quantifier, s.Conclusion.Subject, s.Conclusion.Predicate, contradictoryConclusion.Quantifier, contradictoryConclusion.Subject, contradictoryConclusion.Predicate),
			},
			{
				StepNumber:  2,
				Operation:   "Dedução em Barbara (AAA-1)",
				Description: fmt.Sprintf("Combinando a hipótese %s(%s, %s) como maior e a premissa menor original %s(%s, %s), deduz-se em Barbara: %s(%s, %s).", contradictoryConclusion.Quantifier, contradictoryConclusion.Subject, contradictoryConclusion.Predicate, s.Minor.Quantifier, s.Minor.Subject, s.Minor.Predicate, reduced.Conclusion.Quantifier, reduced.Conclusion.Subject, reduced.Conclusion.Predicate),
			},
			{
				StepNumber:  3,
				Operation:   "Contradição / Reductio ad Absurdum",
				Description: fmt.Sprintf("A conclusão deduzida %s(%s, %s) contradiz frontalmente a Premissa Maior original verdadeira %s(%s, %s). Logo, a hipótese é refutada e a conclusão de Bocardo é comprovadamente válida.", reduced.Conclusion.Quantifier, reduced.Conclusion.Subject, reduced.Conclusion.Predicate, s.Major.Quantifier, s.Major.Subject, s.Major.Predicate),
			},
		}
		return &ReductionResult{
			Reducible:         true,
			OriginalMood:      valRes.Mood,
			OriginalName:      valRes.TraditionalName,
			TargetMood:        "AAA-1",
			TargetName:        "Barbara",
			IndirectReduction: true,
			ReducedSyllogism:  reduced,
			Steps:             steps,
			Explanation:       "Redução indireta (per impossibile) de Bocardo para Barbara demonstrando que a negação da conclusão contradiz a premissa maior.",
		}, nil

	case "FERISON":
		// Ferison (EIO-3):
		// Maior: Nenhum M é T (E)
		// Menor: Algum M é t (I)
		// Conclusão: Algum t não é T (O)
		// 's' na menor: Algum M é t => Algum t é M (I)
		convMinor, err := ConversioSimplex(s.Minor)
		if err != nil {
			return nil, err
		}
		reduced := Syllogism{
			Major:      s.Major,
			Minor:      convMinor,
			Conclusion: s.Conclusion,
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "s (conversio simplex na Premissa Menor)",
				Description: fmt.Sprintf("Converte a Premissa Menor %s(%s, %s) para %s(%s, %s).", s.Minor.Quantifier, s.Minor.Subject, s.Minor.Predicate, convMinor.Quantifier, convMinor.Subject, convMinor.Predicate),
			},
			{
				StepNumber:  2,
				Operation:   "Alinhamento para Ferio (EIO-1)",
				Description: "Configura a 1ª Figura perfeita sob o modo Ferio.",
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "EIO-1",
			TargetName:       "Ferio",
			ReducedSyllogism: reduced,
			Steps:            steps,
			Explanation:      "Redução direta de Ferison para Ferio por conversão simples da premissa menor.",
		}, nil

	// =========================================================================
	// 4ª FIGURA (Bramantip, Camenes, Dimaris, Fesapo, Fresison)
	// =========================================================================

	case "BRAMANTIP":
		// Bramantip (AAI-4):
		// Maior: Todo T é M (A)
		// Menor: Todo M é t (A)
		// Conclusão: Algum t é T (I)
		// 'm': transposição das premissas (Todo M é t passa a ser a Maior; Todo T é M passa a ser a Menor)
		// Em Barbara conclui Todo T é t (A).
		// 'p' final: por conversio per accidens da conclusão, Todo T é t => Algum t é T (I).
		newMajor := s.Minor
		newMinor := s.Major
		reducedConclusion := Proposition{
			Quantifier: QuantifierA,
			Subject:    s.Major.Subject, // T
			Predicate:  s.Minor.Predicate, // t
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "m (mutatio praemissarum)",
				Description: "Transposição das premissas: a Menor passa a ser Maior e a Maior passa a ser Menor.",
			},
			{
				StepNumber:  2,
				Operation:   "Dedução em Barbara (AAA-1)",
				Description: fmt.Sprintf("A 1ª Figura deduz a conclusão universal %s(%s, %s).", reducedConclusion.Quantifier, reducedConclusion.Subject, reducedConclusion.Predicate),
			},
			{
				StepNumber:  3,
				Operation:   "p (conversio per accidens da conclusão)",
				Description: fmt.Sprintf("Por conversão por acidente ('p' final), %s(%s, %s) é convertida na conclusão original %s(%s, %s).", reducedConclusion.Quantifier, reducedConclusion.Subject, reducedConclusion.Predicate, s.Conclusion.Quantifier, s.Conclusion.Subject, s.Conclusion.Predicate),
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "AAA-1",
			TargetName:       "Barbara",
			ReducedSyllogism: Syllogism{Major: newMajor, Minor: newMinor, Conclusion: reducedConclusion},
			Steps:            steps,
			Explanation:      "Redução de Bramantip para Barbara mediante troca de premissas e conversão por acidente da conclusão.",
		}, nil

	case "CAMENES":
		// Camenes (AEE-4):
		// Maior: Todo T é M (A)
		// Menor: Nenhum M é t (E)
		// Conclusão: Nenhum t é T (E)
		// 'm': transposição de premissas
		// Em Celarent conclui Nenhum T é t (E).
		// 's' final: conversio simplex da conclusão Nenhum T é t => Nenhum t é T (E).
		newMajor := s.Minor
		newMinor := s.Major
		reducedConclusion := Proposition{
			Quantifier: QuantifierE,
			Subject:    s.Major.Subject,
			Predicate:  s.Minor.Predicate,
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "m (mutatio praemissarum)",
				Description: "Transposição das premissas: a Menor passa a ser Maior e a Maior passa a ser Menor.",
			},
			{
				StepNumber:  2,
				Operation:   "Dedução em Celarent (EAE-1)",
				Description: fmt.Sprintf("A 1ª Figura deduz a conclusão %s(%s, %s).", reducedConclusion.Quantifier, reducedConclusion.Subject, reducedConclusion.Predicate),
			},
			{
				StepNumber:  3,
				Operation:   "s (conversio simplex da conclusão)",
				Description: fmt.Sprintf("Por conversão simples ('s' final), %s(%s, %s) produz a conclusão original %s(%s, %s).", reducedConclusion.Quantifier, reducedConclusion.Subject, reducedConclusion.Predicate, s.Conclusion.Quantifier, s.Conclusion.Subject, s.Conclusion.Predicate),
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "EAE-1",
			TargetName:       "Celarent",
			ReducedSyllogism: Syllogism{Major: newMajor, Minor: newMinor, Conclusion: reducedConclusion},
			Steps:            steps,
			Explanation:      "Redução de Camenes para Celarent por troca de premissas e conversão simples da conclusão.",
		}, nil

	case "DIMARIS":
		// Dimaris (IAI-4):
		// Maior: Algum T é M (I)
		// Menor: Todo M é t (A)
		// Conclusão: Algum t é T (I)
		// 'm': transposição de premissas
		// Em Darii conclui Algum T é t (I).
		// 's' final: conversio simplex da conclusão Algum T é t => Algum t é T (I).
		newMajor := s.Minor
		newMinor := s.Major
		reducedConclusion := Proposition{
			Quantifier: QuantifierI,
			Subject:    s.Major.Subject,
			Predicate:  s.Minor.Predicate,
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "m (mutatio praemissarum)",
				Description: "Transposição das premissas: a Menor passa a ser Maior e a Maior passa a ser Menor.",
			},
			{
				StepNumber:  2,
				Operation:   "Dedução em Darii (AII-1)",
				Description: fmt.Sprintf("A 1ª Figura deduz %s(%s, %s).", reducedConclusion.Quantifier, reducedConclusion.Subject, reducedConclusion.Predicate),
			},
			{
				StepNumber:  3,
				Operation:   "s (conversio simplex da conclusão)",
				Description: fmt.Sprintf("Por conversão simples ('s' final), %s(%s, %s) gera a conclusão original %s(%s, %s).", reducedConclusion.Quantifier, reducedConclusion.Subject, reducedConclusion.Predicate, s.Conclusion.Quantifier, s.Conclusion.Subject, s.Conclusion.Predicate),
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "AII-1",
			TargetName:       "Darii",
			ReducedSyllogism: Syllogism{Major: newMajor, Minor: newMinor, Conclusion: reducedConclusion},
			Steps:            steps,
			Explanation:      "Redução de Dimaris para Darii por transposição de premissas e conversão simples da conclusão.",
		}, nil

	case "FESAPO":
		// Fesapo (EAO-4):
		// Maior: Nenhum T é M (E)
		// Menor: Todo M é t (A)
		// Conclusão: Algum t não é T (O)
		// 's' na maior: Nenhum T é M => Nenhum M é T (E)
		// 'p' na menor: Todo M é t => Algum t é M (I)
		convMajor, err := ConversioSimplex(s.Major)
		if err != nil {
			return nil, err
		}
		convMinor, err := ConversioPerAccidens(s.Minor)
		if err != nil {
			return nil, err
		}
		reduced := Syllogism{
			Major:      convMajor,
			Minor:      convMinor,
			Conclusion: s.Conclusion,
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "s (conversio simplex na Maior)",
				Description: fmt.Sprintf("Converte a Premissa Maior %s(%s, %s) para %s(%s, %s).", s.Major.Quantifier, s.Major.Subject, s.Major.Predicate, convMajor.Quantifier, convMajor.Subject, convMajor.Predicate),
			},
			{
				StepNumber:  2,
				Operation:   "p (conversio per accidens na Menor)",
				Description: fmt.Sprintf("Converte a Premissa Menor %s(%s, %s) para %s(%s, %s).", s.Minor.Quantifier, s.Minor.Subject, s.Minor.Predicate, convMinor.Quantifier, convMinor.Subject, convMinor.Predicate),
			},
			{
				StepNumber:  3,
				Operation:   "Alinhamento para Ferio (EIO-1)",
				Description: "Configura a 1ª Figura perfeita sob o modo Ferio.",
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "EIO-1",
			TargetName:       "Ferio",
			ReducedSyllogism: reduced,
			Steps:            steps,
			Explanation:      "Redução de Fesapo para Ferio mediante conversão simples da maior e conversão por acidente da menor.",
		}, nil

	case "FRESISON":
		// Fresison (EIO-4):
		// Maior: Nenhum T é M (E)
		// Menor: Algum M é t (I)
		// Conclusão: Algum t não é T (O)
		// 's' na maior: Nenhum T é M => Nenhum M é T (E)
		// 's' na menor: Algum M é t => Algum t é M (I)
		convMajor, err := ConversioSimplex(s.Major)
		if err != nil {
			return nil, err
		}
		convMinor, err := ConversioSimplex(s.Minor)
		if err != nil {
			return nil, err
		}
		reduced := Syllogism{
			Major:      convMajor,
			Minor:      convMinor,
			Conclusion: s.Conclusion,
		}
		steps := []ReductionStep{
			{
				StepNumber:  1,
				Operation:   "s (conversio simplex na Maior)",
				Description: fmt.Sprintf("Converte a Premissa Maior %s(%s, %s) para %s(%s, %s).", s.Major.Quantifier, s.Major.Subject, s.Major.Predicate, convMajor.Quantifier, convMajor.Subject, convMajor.Predicate),
			},
			{
				StepNumber:  2,
				Operation:   "s (conversio simplex na Menor)",
				Description: fmt.Sprintf("Converte a Premissa Menor %s(%s, %s) para %s(%s, %s).", s.Minor.Quantifier, s.Minor.Subject, s.Minor.Predicate, convMinor.Quantifier, convMinor.Subject, convMinor.Predicate),
			},
			{
				StepNumber:  3,
				Operation:   "Alinhamento para Ferio (EIO-1)",
				Description: "Configura a 1ª Figura perfeita sob o modo Ferio.",
			},
		}
		return &ReductionResult{
			Reducible:        true,
			OriginalMood:     valRes.Mood,
			OriginalName:     valRes.TraditionalName,
			TargetMood:       "EIO-1",
			TargetName:       "Ferio",
			ReducedSyllogism: reduced,
			Steps:            steps,
			Explanation:      "Redução de Fresison para Ferio mediante conversão simples de ambas as premissas.",
		}, nil

	default:
		return nil, fmt.Errorf("modo %s (%s) não possui regra canônica de redução cadastrada", valRes.Mood, valRes.TraditionalName)
	}
}
