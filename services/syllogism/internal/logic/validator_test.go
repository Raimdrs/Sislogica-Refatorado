package logic

import (
	"testing"
)

// Helper para instanciar proposição
func prop(q Quantifier, subj, pred string) Proposition {
	return Proposition{
		Quantifier: q,
		Subject:    subj,
		Predicate:  pred,
	}
}

// -------------------------------------------------------------------------------------
// Testes dos Modos Válidos Clássicos
// -------------------------------------------------------------------------------------

func TestValidSyllogism_Barbara(t *testing.T) {
	// Barbara (AAA-1):
	// Todo M é T (A)
	// Todo t é M (A)
	// Todo t é T (A)
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierA, "t", "M"),
		Conclusion: prop(QuantifierA, "t", "T"),
	}

	validator := NewValidator(ValidationOptions{StrictBoolean: true})
	res := validator.Validate(s)

	if !res.Valid {
		t.Fatalf("Esperava Barbara válido, mas foi inválido. Falácias: %v", res.Fallacies)
	}
	if res.Mood != "AAA-1" {
		t.Errorf("Esperava modo AAA-1, obteve %s", res.Mood)
	}
	if res.Figure != 1 {
		t.Errorf("Esperava figura 1, obteve %d", res.Figure)
	}
	if res.TraditionalName != "Barbara" {
		t.Errorf("Esperava nome Barbara, obteve %s", res.TraditionalName)
	}
	if len(res.Fallacies) != 0 {
		t.Errorf("Esperava 0 falácias, obteve %v", res.Fallacies)
	}
}

func TestValidSyllogism_Celarent(t *testing.T) {
	// Celarent (EAE-1):
	// Nenhum M é T (E)
	// Todo t é M (A)
	// Nenhum t é T (E)
	s := Syllogism{
		Major:      prop(QuantifierE, "M", "T"),
		Minor:      prop(QuantifierA, "t", "M"),
		Conclusion: prop(QuantifierE, "t", "T"),
	}

	validator := NewValidator(ValidationOptions{StrictBoolean: true})
	res := validator.Validate(s)

	if !res.Valid {
		t.Fatalf("Esperava Celarent válido, falácias: %v", res.Fallacies)
	}
	if res.Mood != "EAE-1" || res.TraditionalName != "Celarent" {
		t.Errorf("Esperava Celarent (EAE-1), obteve %s (%s)", res.TraditionalName, res.Mood)
	}
}

func TestValidSyllogism_Cesare(t *testing.T) {
	// Cesare (EAE-2):
	// Nenhum T é M (E)
	// Todo t é M (A)
	// Nenhum t é T (E)
	s := Syllogism{
		Major:      prop(QuantifierE, "T", "M"),
		Minor:      prop(QuantifierA, "t", "M"),
		Conclusion: prop(QuantifierE, "t", "T"),
	}

	validator := NewValidator(ValidationOptions{StrictBoolean: true})
	res := validator.Validate(s)

	if !res.Valid {
		t.Fatalf("Esperava Cesare válido, falácias: %v", res.Fallacies)
	}
	if res.Figure != 2 || res.TraditionalName != "Cesare" {
		t.Errorf("Esperava Cesare 2ª figura, obteve figura %d nome %s", res.Figure, res.TraditionalName)
	}
}

func TestValidation_Diferenciacao_Canonica_T_e_t(t *testing.T) {
	// Garante que 'T' (Termo Maior) e 't' (Termo Menor) não colapsem por case-insensitive
	s := Syllogism{
		Major:      prop(QuantifierE, "T", "M"),
		Minor:      prop(QuantifierA, "t", "M"),
		Conclusion: prop(QuantifierE, "t", "T"),
	}

	validator := NewValidator(ValidationOptions{StrictBoolean: true})
	res := validator.Validate(s)

	if len(res.Terms.AllTerms) != 3 {
		t.Fatalf("Esperava exatamente 3 termos distintos [T, t, M], mas obteve %d: %v", len(res.Terms.AllTerms), res.Terms.AllTerms)
	}
	r1 := findRule(res.Rules, "V1")
	if r1 == nil || !r1.Passed {
		t.Errorf("Regra V1 falhou: %+v", r1)
	}
	r3 := findRule(res.Rules, "V3")
	if r3 == nil || !r3.Passed {
		t.Errorf("Regra V3 falhou: %+v", r3)
	}
	if !res.Valid {
		t.Fatalf("Cesare deveria ser válido, mas falhou: %v", res.Fallacies)
	}
	if res.Mood != "EAE-2" {
		t.Errorf("Esperava modo EAE-2, obteve %s", res.Mood)
	}
	if res.TraditionalName != "Cesare" {
		t.Errorf("Esperava nome Cesare, obteve %s", res.TraditionalName)
	}
}

func TestValidSyllogism_Camestres(t *testing.T) {
	// Camestres (AEE-2):
	// Todo T é M (A)
	// Nenhum t é M (E)
	// Nenhum t é T (E)
	s := Syllogism{
		Major:      prop(QuantifierA, "T", "M"),
		Minor:      prop(QuantifierE, "t", "M"),
		Conclusion: prop(QuantifierE, "t", "T"),
	}

	validator := NewValidator(ValidationOptions{StrictBoolean: true})
	res := validator.Validate(s)

	if !res.Valid {
		t.Fatalf("Esperava Camestres válido, falácias: %v", res.Fallacies)
	}
	if res.TraditionalName != "Camestres" {
		t.Errorf("Esperava Camestres, obteve %s", res.TraditionalName)
	}
}

func TestValidSyllogism_NaturalLanguageTerms(t *testing.T) {
	// Todo homem é mortal (A)
	// Todo grego é homem (A)
	// Todo grego é mortal (A)
	s := Syllogism{
		Major:      prop(QuantifierA, "homens", "mortais"),
		Minor:      prop(QuantifierA, "gregos", "homens"),
		Conclusion: prop(QuantifierA, "gregos", "mortais"),
	}

	validator := NewValidator(ValidationOptions{StrictBoolean: true})
	res := validator.Validate(s)

	if !res.Valid {
		t.Fatalf("Esperava silogismo em linguagem natural válido, falácias: %v", res.Fallacies)
	}
	if res.TraditionalName != "Barbara" {
		t.Errorf("Esperava identificar Barbara, obteve %s", res.TraditionalName)
	}
	if res.Terms.MiddleTerm != "homens" {
		t.Errorf("Esperava termo médio 'homens', obteve %q", res.Terms.MiddleTerm)
	}
}

// -------------------------------------------------------------------------------------
// Testes Individuais das Regras V1 a V12
// -------------------------------------------------------------------------------------

func findRule(rules []ValidationRuleResult, code string) *ValidationRuleResult {
	for i := range rules {
		if rules[i].Code == code {
			return &rules[i]
		}
	}
	return nil
}

// V1 — Contagem de Termos (Três Termos Estritos)
func TestValidation_V1_QuatroTermos(t *testing.T) {
	// 4 termos: M, T, t, X
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierA, "t", "X"), // termo 'X' extra
		Conclusion: prop(QuantifierA, "t", "T"),
	}

	validator := NewValidator(ValidationOptions{})
	res := validator.Validate(s)

	rule := findRule(res.Rules, "V1")
	if rule == nil || rule.Passed {
		t.Errorf("Esperava reprovação em V1 por quatro termos, resultado: %+v", rule)
	}
	if rule.Fallacy != "Falácia dos Quatro Termos (Quaternio Terminorum)" {
		t.Errorf("Falácia inesperada: %s", rule.Fallacy)
	}
}

// V2 — Posicionamento do Termo Médio
func TestValidation_V2_MedioNaConclusao(t *testing.T) {
	// M aparece na conclusão
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierA, "t", "M"),
		Conclusion: prop(QuantifierA, "t", "M"), // M na conclusão
	}

	validator := NewValidator(ValidationOptions{})
	res := validator.Validate(s)

	rule := findRule(res.Rules, "V2")
	if rule == nil || rule.Passed {
		t.Errorf("Esperava reprovação em V2 por termo médio na conclusão, resultado: %+v", rule)
	}
	if rule.Fallacy != "Falácia do Médio Intruso na Conclusão" {
		t.Errorf("Falácia inesperada: %s", rule.Fallacy)
	}
}

// V3 — Termos da Conclusão (Inversão)
func TestValidation_V3_InversaoTermosConclusao(t *testing.T) {
	// Sujeito da conclusão é T e predicado é t (T-t em vez de t-T)
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierA, "t", "M"),
		Conclusion: prop(QuantifierA, "T", "t"), // Invertido
	}

	validator := NewValidator(ValidationOptions{})
	res := validator.Validate(s)

	rule := findRule(res.Rules, "V3")
	if rule == nil || rule.Passed {
		t.Errorf("Esperava reprovação em V3 por inversão dos termos, resultado: %+v", rule)
	}
	if rule.Fallacy != "Inversão Extensional do Argumento" {
		t.Errorf("Falácia inesperada: %s", rule.Fallacy)
	}
}

// V4 — Distribuição do Termo Médio
func TestValidation_V4_MedioNaoDistribuido(t *testing.T) {
	// AAA-2:
	// Todo T é M (A: T+, M-)
	// Todo t é M (A: t+, M-)
	// Todo t é T (A)
	// M nunca é distribuído!
	s := Syllogism{
		Major:      prop(QuantifierA, "T", "M"),
		Minor:      prop(QuantifierA, "t", "M"),
		Conclusion: prop(QuantifierA, "t", "T"),
	}

	validator := NewValidator(ValidationOptions{})
	res := validator.Validate(s)

	rule := findRule(res.Rules, "V4")
	if rule == nil || rule.Passed {
		t.Errorf("Esperava reprovação em V4 por médio não distribuído, resultado: %+v", rule)
	}
	if rule.Fallacy != "Falácia do Médio Não Distribuído (Non Distributio Medii)" {
		t.Errorf("Falácia inesperada: %s", rule.Fallacy)
	}
}

// V5 — Distribuição do Termo Maior (Ilícito Maior)
func TestValidation_V5_IlicitoMaior(t *testing.T) {
	// Todo M é T (A: M+, T-)
	// Nenhum t é M (E: t+, M+)
	// Nenhum t é T (E: t+, T+) -> T está distribuído na conclusão, mas não na premissa maior!
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierE, "t", "M"),
		Conclusion: prop(QuantifierE, "t", "T"),
	}

	validator := NewValidator(ValidationOptions{})
	res := validator.Validate(s)

	rule := findRule(res.Rules, "V5")
	if rule == nil || rule.Passed {
		t.Errorf("Esperava reprovação em V5 por ilícito maior, resultado: %+v", rule)
	}
	if rule.Fallacy != "Falácia do Ilícito Maior (Illicit Process of the Major Term)" {
		t.Errorf("Falácia inesperada: %s", rule.Fallacy)
	}
}

// V6 — Distribuição do Termo Menor (Ilícito Menor)
func TestValidation_V6_IlicitoMenor(t *testing.T) {
	// Todo M é T (A: M+, T-)
	// Algum M é t (I: M-, t-)
	// Todo t é T (A: t+, T-) -> t está distribuído na conclusão, mas não na premissa menor!
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierI, "M", "t"),
		Conclusion: prop(QuantifierA, "t", "T"),
	}

	validator := NewValidator(ValidationOptions{})
	res := validator.Validate(s)

	rule := findRule(res.Rules, "V6")
	if rule == nil || rule.Passed {
		t.Errorf("Esperava reprovação em V6 por ilícito menor, resultado: %+v", rule)
	}
	if rule.Fallacy != "Falácia do Ilícito Menor (Illicit Process of the Minor Term)" {
		t.Errorf("Falácia inesperada: %s", rule.Fallacy)
	}
}

// V7 — Exclusão de Duas Premissas Negativas
func TestValidation_V7_DuasPremissasNegativas(t *testing.T) {
	// EE-1: Nenhum M é T (E), Nenhum t é M (E), Nenhum t é T (E)
	s := Syllogism{
		Major:      prop(QuantifierE, "M", "T"),
		Minor:      prop(QuantifierE, "t", "M"),
		Conclusion: prop(QuantifierE, "t", "T"),
	}

	validator := NewValidator(ValidationOptions{})
	res := validator.Validate(s)

	rule := findRule(res.Rules, "V7")
	if rule == nil || rule.Passed {
		t.Errorf("Esperava reprovação em V7 por premissas exclusivas, resultado: %+v", rule)
	}
	if rule.Fallacy != "Falácia das Premissas Exclusivas" {
		t.Errorf("Falácia inesperada: %s", rule.Fallacy)
	}
}

// V8 — Conclusão de Premissas Afirmativas
func TestValidation_V8_ConclusaoNegativaComAfirmativas(t *testing.T) {
	// Premissas AA com conclusão E
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierA, "t", "M"),
		Conclusion: prop(QuantifierE, "t", "T"), // Negativa indevida
	}

	validator := NewValidator(ValidationOptions{})
	res := validator.Validate(s)

	rule := findRule(res.Rules, "V8")
	if rule == nil || rule.Passed {
		t.Errorf("Esperava reprovação em V8 por conclusão negativa com premissas afirmativas, resultado: %+v", rule)
	}
	if rule.Fallacy != "Falácia da Conclusão Negativa Indevida" {
		t.Errorf("Falácia inesperada: %s", rule.Fallacy)
	}
}

// V9 — Premissa Negativa Exige Conclusão Negativa
func TestValidation_V9_ConclusaoAfirmativaComNegativa(t *testing.T) {
	// Premissa maior E, premissa menor A, mas conclusão afirmativa A
	s := Syllogism{
		Major:      prop(QuantifierE, "M", "T"),
		Minor:      prop(QuantifierA, "t", "M"),
		Conclusion: prop(QuantifierA, "t", "T"), // Afirmativa indevida
	}

	validator := NewValidator(ValidationOptions{})
	res := validator.Validate(s)

	rule := findRule(res.Rules, "V9")
	if rule == nil || rule.Passed {
		t.Errorf("Esperava reprovação em V9 por conclusão afirmativa com premissa negativa, resultado: %+v", rule)
	}
	if rule.Fallacy != "Falácia da Conclusão Afirmativa com Premissa Negativa" {
		t.Errorf("Falácia inesperada: %s", rule.Fallacy)
	}
}

// V10 — Exclusão de Duas Premissas Particulares
func TestValidation_V10_DuasPremissasParticulares(t *testing.T) {
	// Premissa maior I, premissa menor I, conclusão I
	s := Syllogism{
		Major:      prop(QuantifierI, "M", "T"),
		Minor:      prop(QuantifierI, "t", "M"),
		Conclusion: prop(QuantifierI, "t", "T"),
	}

	validator := NewValidator(ValidationOptions{})
	res := validator.Validate(s)

	rule := findRule(res.Rules, "V10")
	if rule == nil || rule.Passed {
		t.Errorf("Esperava reprovação em V10 por duas premissas particulares, resultado: %+v", rule)
	}
	if rule.Fallacy != "Falácia das Premissas Particulares" {
		t.Errorf("Falácia inesperada: %s", rule.Fallacy)
	}
}

// V11 — Premissa Particular Exige Conclusão Particular
func TestValidation_V11_GeneralizacaoIndevida(t *testing.T) {
	// Premissa maior A, premissa menor I, conclusão universal A
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierI, "t", "M"),
		Conclusion: prop(QuantifierA, "t", "T"), // Universal indevida
	}

	validator := NewValidator(ValidationOptions{})
	res := validator.Validate(s)

	rule := findRule(res.Rules, "V11")
	if rule == nil || rule.Passed {
		t.Errorf("Esperava reprovação em V11 por generalização indevida, resultado: %+v", rule)
	}
	if rule.Fallacy != "Falácia da Generalização Indevida na Conclusão" {
		t.Errorf("Falácia inesperada: %s", rule.Fallacy)
	}
}

// V12 — Pressuposição Existencial (Perspectiva Booleana vs. Aristotélica)
func TestValidation_V12_Darapti_Existential(t *testing.T) {
	// Darapti (AAI-3):
	// Todo M é T (A)
	// Todo M é t (A)
	// Algum t é T (I)
	// Sob a perspectiva clássica aristotélica: VÁLIDO (pressupõe M não vazio).
	// Sob a perspectiva booleana moderna: FALÁCIA EXISTENCIAL (V12 falha).
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierA, "M", "t"),
		Conclusion: prop(QuantifierI, "t", "T"),
	}

	// 1. Modo clássico (Aristotélico)
	valAristotelian := NewValidator(ValidationOptions{StrictBoolean: false})
	resClassic := valAristotelian.Validate(s)

	if !resClassic.Valid {
		t.Errorf("Darapti deveria ser válido sob a visão aristotélica clássica")
	}
	if !resClassic.ValidAristotelian {
		t.Errorf("Darapti deveria ter ValidAristotelian = true")
	}
	if resClassic.TraditionalName != "Darapti" {
		t.Errorf("Esperava nome Darapti, obteve %s", resClassic.TraditionalName)
	}

	// 2. Modo estrito booleano (Moderno)
	valBoolean := NewValidator(ValidationOptions{StrictBoolean: true})
	resModern := valBoolean.Validate(s)

	if resModern.Valid {
		t.Errorf("Darapti deveria ser inválido sob a visão booleana estrita")
	}
	if resModern.ValidBoolean {
		t.Errorf("Darapti deveria ter ValidBoolean = false")
	}
	rule12 := findRule(resModern.Rules, "V12")
	if rule12 == nil || rule12.Passed {
		t.Errorf("Esperava V12 reprovado em Darapti sob ótica booleana")
	}
	if rule12.Fallacy != "Falácia Existencial (Existential Fallacy)" {
		t.Errorf("Falácia inesperada em V12: %s", rule12.Fallacy)
	}
}
