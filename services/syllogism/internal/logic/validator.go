package logic

import (
	"fmt"
	"strings"
)

// Validator encapsula o motor de validação de silogismos aristotélicos.
type Validator struct {
	options ValidationOptions
}

// NewValidator instancia o validador com as opções configuradas.
func NewValidator(opts ValidationOptions) *Validator {
	return &Validator{options: opts}
}

// Validate executa as validações V1 a V12 sobre o silogismo fornecido.
func (v *Validator) Validate(s Syllogism) ValidationResult {
	major := s.Major.NormalizeTerms()
	minor := s.Minor.NormalizeTerms()
	conclusion := s.Conclusion.NormalizeTerms()

	rules := make([]ValidationRuleResult, 0, 12)
	fallacies := make([]string, 0)

	// Extração e identificação dos termos
	terms := identifyTerms(major, minor, conclusion)

	// 1. Validações Estruturais e de Termos
	r1 := validateV1(terms)
	rules = append(rules, r1)
	if !r1.Passed {
		fallacies = append(fallacies, r1.Fallacy)
	}

	r2 := validateV2(terms, major, minor, conclusion)
	rules = append(rules, r2)
	if !r2.Passed {
		fallacies = append(fallacies, r2.Fallacy)
	}

	r3 := validateV3(terms, major, minor, conclusion)
	rules = append(rules, r3)
	if !r3.Passed {
		fallacies = append(fallacies, r3.Fallacy)
	}

	// 2. Validações de Distribuição
	r4 := validateV4(terms, major, minor)
	rules = append(rules, r4)
	if !r4.Passed {
		fallacies = append(fallacies, r4.Fallacy)
	}

	r5 := validateV5(terms, major, conclusion)
	rules = append(rules, r5)
	if !r5.Passed {
		fallacies = append(fallacies, r5.Fallacy)
	}

	r6 := validateV6(terms, minor, conclusion)
	rules = append(rules, r6)
	if !r6.Passed {
		fallacies = append(fallacies, r6.Fallacy)
	}

	// 3. Validações de Qualidade
	r7 := validateV7(major, minor)
	rules = append(rules, r7)
	if !r7.Passed {
		fallacies = append(fallacies, r7.Fallacy)
	}

	r8 := validateV8(major, minor, conclusion)
	rules = append(rules, r8)
	if !r8.Passed {
		fallacies = append(fallacies, r8.Fallacy)
	}

	r9 := validateV9(major, minor, conclusion)
	rules = append(rules, r9)
	if !r9.Passed {
		fallacies = append(fallacies, r9.Fallacy)
	}

	// 4. Validações de Quantidade
	r10 := validateV10(major, minor)
	rules = append(rules, r10)
	if !r10.Passed {
		fallacies = append(fallacies, r10.Fallacy)
	}

	r11 := validateV11(major, minor, conclusion)
	rules = append(rules, r11)
	if !r11.Passed {
		fallacies = append(fallacies, r11.Fallacy)
	}

	// 5. Validação Existencial (V12)
	r12 := validateV12(major, minor, conclusion)
	rules = append(rules, r12)
	if !r12.Passed && v.options.StrictBoolean {
		fallacies = append(fallacies, r12.Fallacy)
	}

	// Avaliação de validade clássica vs booleana
	// Regras universais V1 a V11 devem todas passar
	allCorePassed := r1.Passed && r2.Passed && r3.Passed && r4.Passed &&
		r5.Passed && r6.Passed && r7.Passed && r8.Passed &&
		r9.Passed && r10.Passed && r11.Passed

	validAristotelian := allCorePassed
	validBoolean := allCorePassed && r12.Passed

	finalValid := validAristotelian
	if v.options.StrictBoolean {
		finalValid = validBoolean
	}

	// Determinação de Figura e Modo
	figure := 0
	moodCode := ""
	tradName := ""

	if r1.Passed && terms.MiddleTerm != "" {
		figure = DetermineFigure(terms.MiddleTerm, major, minor)
	}
	moodCode = GetMoodCode(major, minor, conclusion, figure)
	if info, found := LookupTraditionalName(moodCode); found {
		tradName = info.Name
	}

	return ValidationResult{
		Valid:             finalValid,
		ValidAristotelian: validAristotelian,
		ValidBoolean:       validBoolean,
		Mood:              moodCode,
		Figure:            figure,
		TraditionalName:   tradName,
		Terms:             terms,
		Rules:             rules,
		Fallacies:         fallacies,
	}
}

// identifyTerms extrai os termos únicos e tenta associá-los a T (Maior), t (Menor) e M (Médio).
func identifyTerms(major, minor, conclusion Proposition) IdentifiedTerms {
	termSet := make(map[string]struct{})
	addTerm := func(term string) {
		trimmed := strings.TrimSpace(term)
		if trimmed != "" {
			termSet[strings.ToLower(trimmed)] = struct{}{}
		}
	}

	addTerm(major.Subject)
	addTerm(major.Predicate)
	addTerm(minor.Subject)
	addTerm(minor.Predicate)
	addTerm(conclusion.Subject)
	addTerm(conclusion.Predicate)

	allTerms := make([]string, 0, len(termSet))
	for t := range termSet {
		allTerms = append(allTerms, t)
	}

	identified := IdentifiedTerms{
		AllTerms: allTerms,
	}

	// Caso com notação simbólica explícita (T, t, M)
	hasExplicitCanonical := false
	for _, t := range allTerms {
		if strings.EqualFold(t, "m") || strings.EqualFold(t, "t") {
			hasExplicitCanonical = true
			break
		}
	}

	if hasExplicitCanonical {
		for _, raw := range []string{major.Subject, major.Predicate, minor.Subject, minor.Predicate, conclusion.Subject, conclusion.Predicate} {
			switch strings.TrimSpace(raw) {
			case "M", "m":
				identified.MiddleTerm = raw
			case "T":
				identified.MajorTerm = raw
			case "t":
				identified.MinorTerm = raw
			}
		}
	}

	// Inferência natural baseada na estrutura aristotélica se não preenchido
	if identified.MinorTerm == "" && conclusion.Subject != "" {
		identified.MinorTerm = conclusion.Subject
	}
	if identified.MajorTerm == "" && conclusion.Predicate != "" {
		identified.MajorTerm = conclusion.Predicate
	}
	if identified.MiddleTerm == "" {
		// O termo médio é aquele que aparece nas premissas mas não na conclusão
		concSubj := strings.ToLower(strings.TrimSpace(conclusion.Subject))
		concPred := strings.ToLower(strings.TrimSpace(conclusion.Predicate))

		for _, cand := range []string{major.Subject, major.Predicate} {
			candNorm := strings.ToLower(strings.TrimSpace(cand))
			if candNorm != "" && candNorm != concSubj && candNorm != concPred {
				// Verifica se aparece também na premissa menor
				if candNorm == strings.ToLower(strings.TrimSpace(minor.Subject)) ||
					candNorm == strings.ToLower(strings.TrimSpace(minor.Predicate)) {
					identified.MiddleTerm = cand
					break
				}
			}
		}
	}

	return identified
}

// -------------------------------------------------------------------------------------
// 1. Validações Estruturais e de Termos (V1, V2, V3)
// -------------------------------------------------------------------------------------

// V1 — Contagem de Termos (Três Termos Estritos)
func validateV1(terms IdentifiedTerms) ValidationRuleResult {
	count := len(terms.AllTerms)
	if count == 3 {
		return ValidationRuleResult{
			Code:    "V1",
			Name:    "Contagem de Termos",
			Passed:  true,
			Details: fmt.Sprintf("O silogismo contém exatamente 3 termos unívocos: %v", terms.AllTerms),
		}
	}

	fallacy := "Falácia dos Quatro Termos (Quaternio Terminorum)"
	if count < 3 {
		fallacy = "Deficiência de Termos (Menos de 3 termos distintos)"
	}

	return ValidationRuleResult{
		Code:    "V1",
		Name:    "Contagem de Termos",
		Passed:  false,
		Fallacy: fallacy,
		Details: fmt.Sprintf("Encontrados %d termos distintos (%v). Um silogismo válido deve conter exatamente 3 termos.", count, terms.AllTerms),
	}
}

// V2 — Posicionamento do Termo Médio
func validateV2(terms IdentifiedTerms, major, minor, conclusion Proposition) ValidationRuleResult {
	middle := terms.MiddleTerm
	if middle == "" {
		return ValidationRuleResult{
			Code:    "V2",
			Name:    "Posicionamento do Termo Médio",
			Passed:  false,
			Fallacy: "Falácia da Ausência de Termo Médio",
			Details: "Não foi possível identificar um termo médio comum às premissas.",
		}
	}

	normM := strings.ToLower(strings.TrimSpace(middle))
	inMajor := strings.ToLower(strings.TrimSpace(major.Subject)) == normM || strings.ToLower(strings.TrimSpace(major.Predicate)) == normM
	inMinor := strings.ToLower(strings.TrimSpace(minor.Subject)) == normM || strings.ToLower(strings.TrimSpace(minor.Predicate)) == normM
	inConclusion := strings.ToLower(strings.TrimSpace(conclusion.Subject)) == normM || strings.ToLower(strings.TrimSpace(conclusion.Predicate)) == normM

	if inConclusion {
		return ValidationRuleResult{
			Code:    "V2",
			Name:    "Posicionamento do Termo Médio",
			Passed:  false,
			Fallacy: "Falácia do Médio Intruso na Conclusão",
			Details: fmt.Sprintf("O termo médio %q figura indevidamente na conclusão.", middle),
		}
	}

	if !inMajor || !inMinor {
		return ValidationRuleResult{
			Code:    "V2",
			Name:    "Posicionamento do Termo Médio",
			Passed:  false,
			Fallacy: "Falácia da Ausência de Termo Médio nas Premissas",
			Details: fmt.Sprintf("O termo médio %q deve constar em ambas as premissas (presente na Maior: %t, presente na Menor: %t).", middle, inMajor, inMinor),
		}
	}

	return ValidationRuleResult{
		Code:    "V2",
		Name:    "Posicionamento do Termo Médio",
		Passed:  true,
		Details: fmt.Sprintf("O termo médio %q consta em ambas as premissas e está ausente na conclusão.", middle),
	}
}

// V3 — Termos da Conclusão
func validateV3(terms IdentifiedTerms, major, minor, conclusion Proposition) ValidationRuleResult {
	minorTerm := terms.MinorTerm
	majorTerm := terms.MajorTerm

	normConcSubj := strings.ToLower(strings.TrimSpace(conclusion.Subject))
	normConcPred := strings.ToLower(strings.TrimSpace(conclusion.Predicate))

	// Caso canônico simbólico estrito: sujeito de conclusão deve ser t e predicado T
	if (strings.EqualFold(conclusion.Subject, "t") && strings.EqualFold(conclusion.Predicate, "T")) ||
		(strings.EqualFold(conclusion.Subject, "T") && strings.EqualFold(conclusion.Predicate, "t")) {
		if strings.TrimSpace(conclusion.Subject) == "T" && strings.TrimSpace(conclusion.Predicate) == "t" {
			return ValidationRuleResult{
				Code:    "V3",
				Name:    "Termos da Conclusão",
				Passed:  false,
				Fallacy: "Inversão Extensional do Argumento",
				Details: "O sujeito da conclusão é o Termo Maior (T) e o predicado é o Termo Menor (t); a conclusão deve ser t-T.",
			}
		}
	}

	// Caso com termos nominais
	if minorTerm != "" && majorTerm != "" {
		normMinor := strings.ToLower(strings.TrimSpace(minorTerm))
		normMajor := strings.ToLower(strings.TrimSpace(majorTerm))

		// Inversão: Sujeito da conclusão é o Termo Maior e Predicado é o Termo Menor
		if normConcSubj == normMajor && normConcPred == normMinor {
			return ValidationRuleResult{
				Code:    "V3",
				Name:    "Termos da Conclusão",
				Passed:  false,
				Fallacy: "Inversão Extensional do Argumento",
				Details: fmt.Sprintf("Inversão de termos: o sujeito da conclusão é o termo maior %q e o predicado é o termo menor %q.", majorTerm, minorTerm),
			}
		}

		// Valida se o sujeito da conclusão aparece na premissa menor
		inMinor := strings.ToLower(strings.TrimSpace(minor.Subject)) == normConcSubj || strings.ToLower(strings.TrimSpace(minor.Predicate)) == normConcSubj
		inMajor := strings.ToLower(strings.TrimSpace(major.Subject)) == normConcPred || strings.ToLower(strings.TrimSpace(major.Predicate)) == normConcPred

		if !inMinor || !inMajor {
			return ValidationRuleResult{
				Code:    "V3",
				Name:    "Termos da Conclusão",
				Passed:  false,
				Fallacy: "Inversão Extensional do Argumento",
				Details: fmt.Sprintf("O sujeito da conclusão (%q) deve advir da Premissa Menor e o predicado (%q) da Premissa Maior.", conclusion.Subject, conclusion.Predicate),
			}
		}
	}

	return ValidationRuleResult{
		Code:    "V3",
		Name:    "Termos da Conclusão",
		Passed:  true,
		Details: fmt.Sprintf("A conclusão conecta o Termo Menor %q (sujeito) ao Termo Maior %q (predicado).", conclusion.Subject, conclusion.Predicate),
	}
}

// -------------------------------------------------------------------------------------
// 2. Validações de Distribuição (V4, V5, V6)
// -------------------------------------------------------------------------------------

// V4 — Distribuição do Termo Médio
func validateV4(terms IdentifiedTerms, major, minor Proposition) ValidationRuleResult {
	if terms.MiddleTerm == "" {
		return ValidationRuleResult{
			Code:    "V4",
			Name:    "Distribuição do Termo Médio",
			Passed:  false,
			Fallacy: "Falácia do Médio Não Distribuído (Non Distributio Medii)",
			Details: "Termo médio não identificado.",
		}
	}

	distMajor := CheckTermDistribution(terms.MiddleTerm, major)
	distMinor := CheckTermDistribution(terms.MiddleTerm, minor)

	if distMajor.Distributed || distMinor.Distributed {
		distributedIn := make([]string, 0, 2)
		if distMajor.Distributed {
			distributedIn = append(distributedIn, "Premissa Maior")
		}
		if distMinor.Distributed {
			distributedIn = append(distributedIn, "Premissa Menor")
		}

		return ValidationRuleResult{
			Code:    "V4",
			Name:    "Distribuição do Termo Médio",
			Passed:  true,
			Details: fmt.Sprintf("Termo médio %q distribuído (+) em: %s.", terms.MiddleTerm, strings.Join(distributedIn, " e ")),
		}
	}

	return ValidationRuleResult{
		Code:    "V4",
		Name:    "Distribuição do Termo Médio",
		Passed:  false,
		Fallacy: "Falácia do Médio Não Distribuído (Non Distributio Medii)",
		Details: fmt.Sprintf("O termo médio %q não está distribuído (+) em nenhuma das premissas.", terms.MiddleTerm),
	}
}

// V5 — Distribuição do Termo Maior (Ilícito Maior)
func validateV5(terms IdentifiedTerms, major, conclusion Proposition) ValidationRuleResult {
	majorTerm := terms.MajorTerm
	if majorTerm == "" {
		majorTerm = conclusion.Predicate
	}

	// Na conclusão, o termo maior é o predicado
	concDist := IsPredicateDistributed(conclusion.Quantifier)
	if !concDist {
		return ValidationRuleResult{
			Code:    "V5",
			Name:    "Distribuição do Termo Maior (Ilícito Maior)",
			Passed:  true,
			Details: fmt.Sprintf("O Termo Maior %q não está distribuído (-) na conclusão; não viola a extensão.", majorTerm),
		}
	}

	// Se está distribuído na conclusão, deve estar distribuído na Premissa Maior
	distMajor := CheckTermDistribution(majorTerm, major)
	if distMajor.Distributed {
		return ValidationRuleResult{
			Code:    "V5",
			Name:    "Distribuição do Termo Maior (Ilícito Maior)",
			Passed:  true,
			Details: fmt.Sprintf("O Termo Maior %q está distribuído (+) na conclusão e devidamente distribuído (+) na Premissa Maior.", majorTerm),
		}
	}

	return ValidationRuleResult{
		Code:    "V5",
		Name:    "Distribuição do Termo Maior (Ilícito Maior)",
		Passed:  false,
		Fallacy: "Falácia do Ilícito Maior (Illicit Process of the Major Term)",
		Details: fmt.Sprintf("O Termo Maior %q está distribuído (+) na conclusão, mas não está distribuído (-) na Premissa Maior.", majorTerm),
	}
}

// V6 — Distribuição do Termo Menor (Ilícito Menor)
func validateV6(terms IdentifiedTerms, minor, conclusion Proposition) ValidationRuleResult {
	minorTerm := terms.MinorTerm
	if minorTerm == "" {
		minorTerm = conclusion.Subject
	}

	// Na conclusão, o termo menor é o sujeito
	concDist := IsSubjectDistributed(conclusion.Quantifier)
	if !concDist {
		return ValidationRuleResult{
			Code:    "V6",
			Name:    "Distribuição do Termo Menor (Ilícito Menor)",
			Passed:  true,
			Details: fmt.Sprintf("O Termo Menor %q não está distribuído (-) na conclusão; não viola a extensão.", minorTerm),
		}
	}

	// Se está distribuído na conclusão, deve estar distribuído na Premissa Menor
	distMinor := CheckTermDistribution(minorTerm, minor)
	if distMinor.Distributed {
		return ValidationRuleResult{
			Code:    "V6",
			Name:    "Distribuição do Termo Menor (Ilícito Menor)",
			Passed:  true,
			Details: fmt.Sprintf("O Termo Menor %q está distribuído (+) na conclusão e devidamente distribuído (+) na Premissa Menor.", minorTerm),
		}
	}

	return ValidationRuleResult{
		Code:    "V6",
		Name:    "Distribuição do Termo Menor (Ilícito Menor)",
		Passed:  false,
		Fallacy: "Falácia do Ilícito Menor (Illicit Process of the Minor Term)",
		Details: fmt.Sprintf("O Termo Menor %q está distribuído (+) na conclusão, mas não está distribuído (-) na Premissa Menor.", minorTerm),
	}
}

// -------------------------------------------------------------------------------------
// 3. Validações de Qualidade (V7, V8, V9)
// -------------------------------------------------------------------------------------

// V7 — Exclusão de Duas Premissas Negativas
func validateV7(major, minor Proposition) ValidationRuleResult {
	if major.Quantifier.IsNegative() && minor.Quantifier.IsNegative() {
		return ValidationRuleResult{
			Code:    "V7",
			Name:    "Exclusão de Duas Premissas Negativas",
			Passed:  false,
			Fallacy: "Falácia das Premissas Exclusivas",
			Details: fmt.Sprintf("Ambas as premissas são negativas (%s e %s). De duas premissas negativas nada se conclui.", major.Quantifier, minor.Quantifier),
		}
	}

	return ValidationRuleResult{
		Code:    "V7",
		Name:    "Exclusão de Duas Premissas Negativas",
		Passed:  true,
		Details: fmt.Sprintf("Pelo menos uma premissa é afirmativa (Maior: %s, Menor: %s).", major.Quantifier, minor.Quantifier),
	}
}

// V8 — Conclusão de Premissas Afirmativas
func validateV8(major, minor, conclusion Proposition) ValidationRuleResult {
	bothAffirmative := major.Quantifier.IsAffirmative() && minor.Quantifier.IsAffirmative()
	conclusionNegative := conclusion.Quantifier.IsNegative()

	if bothAffirmative && conclusionNegative {
		return ValidationRuleResult{
			Code:    "V8",
			Name:    "Conclusão de Premissas Afirmativas",
			Passed:  false,
			Fallacy: "Falácia da Conclusão Negativa Indevida",
			Details: fmt.Sprintf("Ambas as premissas são afirmativas (%s e %s), mas a conclusão é negativa (%s).", major.Quantifier, minor.Quantifier, conclusion.Quantifier),
		}
	}

	return ValidationRuleResult{
		Code:    "V8",
		Name:    "Conclusão de Premissas Afirmativas",
		Passed:  true,
		Details: "A qualidade da conclusão é condizente com as premissas afirmativas.",
	}
}

// V9 — Premissa Negativa Exige Conclusão Negativa
func validateV9(major, minor, conclusion Proposition) ValidationRuleResult {
	hasNegativePremise := major.Quantifier.IsNegative() || minor.Quantifier.IsNegative()
	conclusionAffirmative := conclusion.Quantifier.IsAffirmative()

	if hasNegativePremise && conclusionAffirmative {
		neg := major.Quantifier
		if minor.Quantifier.IsNegative() {
			neg = minor.Quantifier
		}

		return ValidationRuleResult{
			Code:    "V9",
			Name:    "Premissa Negativa Exige Conclusão Negativa",
			Passed:  false,
			Fallacy: "Falácia da Conclusão Afirmativa com Premissa Negativa",
			Details: fmt.Sprintf("Existe premissa negativa (%s), mas a conclusão é afirmativa (%s). Conclusão deve seguir a pior parte.", neg, conclusion.Quantifier),
		}
	}

	return ValidationRuleResult{
		Code:    "V9",
		Name:    "Premissa Negativa Exige Conclusão Negativa",
		Passed:  true,
		Details: "Qualidade da conclusão respeita a presença de premissas negativas.",
	}
}

// -------------------------------------------------------------------------------------
// 4. Validações de Quantidade (V10, V11)
// -------------------------------------------------------------------------------------

// V10 — Exclusão de Duas Premissas Particulares
func validateV10(major, minor Proposition) ValidationRuleResult {
	if major.Quantifier.IsParticular() && minor.Quantifier.IsParticular() {
		return ValidationRuleResult{
			Code:    "V10",
			Name:    "Exclusão de Duas Premissas Particulares",
			Passed:  false,
			Fallacy: "Falácia das Premissas Particulares",
			Details: fmt.Sprintf("Ambas as premissas são particulares (%s e %s). De duas premissas particulares nada se conclui.", major.Quantifier, minor.Quantifier),
		}
	}

	return ValidationRuleResult{
		Code:    "V10",
		Name:    "Exclusão de Duas Premissas Particulares",
		Passed:  true,
		Details: fmt.Sprintf("Pelo menos uma premissa é universal (Maior: %s, Menor: %s).", major.Quantifier, minor.Quantifier),
	}
}

// V11 — Premissa Particular Exige Conclusão Particular
func validateV11(major, minor, conclusion Proposition) ValidationRuleResult {
	hasParticularPremise := major.Quantifier.IsParticular() || minor.Quantifier.IsParticular()
	conclusionUniversal := conclusion.Quantifier.IsUniversal()

	if hasParticularPremise && conclusionUniversal {
		part := major.Quantifier
		if minor.Quantifier.IsParticular() {
			part = minor.Quantifier
		}

		return ValidationRuleResult{
			Code:    "V11",
			Name:    "Premissa Particular Exige Conclusão Particular",
			Passed:  false,
			Fallacy: "Falácia da Generalização Indevida na Conclusão",
			Details: fmt.Sprintf("Existe premissa particular (%s), mas a conclusão é universal (%s). A conclusão não pode ser mais geral que as premissas.", part, conclusion.Quantifier),
		}
	}

	return ValidationRuleResult{
		Code:    "V11",
		Name:    "Premissa Particular Exige Conclusão Particular",
		Passed:  true,
		Details: "Quantidade da conclusão é compatível com as premissas particulares.",
	}
}

// -------------------------------------------------------------------------------------
// 5. Validação Existencial (V12)
// -------------------------------------------------------------------------------------

// V12 — Pressuposição Existencial (Perspectiva Booleana vs. Aristotélica)
func validateV12(major, minor, conclusion Proposition) ValidationRuleResult {
	bothUniversal := major.Quantifier.IsUniversal() && minor.Quantifier.IsUniversal()
	conclusionParticular := conclusion.Quantifier.IsParticular()

	if bothUniversal && conclusionParticular {
		return ValidationRuleResult{
			Code:    "V12",
			Name:    "Pressuposição Existencial (Perspectiva Booleana)",
			Passed:  false,
			Fallacy: "Falácia Existencial (Existential Fallacy)",
			Details: fmt.Sprintf("Duas premissas universais (%s e %s) gerando conclusão particular (%s). Válido sob compromisso existencial aristotélico clássico (modos subalternos como Darapti, Felapton, Bramantip), porém inválido na lógica booleana moderna sem garantia de que os conjuntos não são vazios.", major.Quantifier, minor.Quantifier, conclusion.Quantifier),
		}
	}

	return ValidationRuleResult{
		Code:    "V12",
		Name:    "Pressuposição Existencial (Perspectiva Booleana)",
		Passed:  true,
		Details: "Sem discrepância existencial entre universal e particular sob a lógica booleana moderna.",
	}
}
