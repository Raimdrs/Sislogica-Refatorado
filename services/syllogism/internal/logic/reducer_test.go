package logic

import (
	"testing"
)

func TestReducer_Barbara_NotReducible(t *testing.T) {
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierA, "t", "M"),
		Conclusion: prop(QuantifierA, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro inesperado ao reduzir Barbara: %v", err)
	}
	if res.Reducible {
		t.Errorf("Barbara pertence à 1ª figura, não deve ser reduzível")
	}
}

// -----------------------------------------------------------------------------
// Testes - 2ª Figura
// -----------------------------------------------------------------------------

func TestReducer_Cesare(t *testing.T) {
	// Cesare (EAE-2): Nenhum T é M; Todo t é M; Nenhum t é T
	s := Syllogism{
		Major:      prop(QuantifierE, "T", "M"),
		Minor:      prop(QuantifierA, "t", "M"),
		Conclusion: prop(QuantifierE, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Cesare: %v", err)
	}

	if !res.Reducible {
		t.Errorf("Cesare deve ser redutível")
	}
	if res.TargetName != "Celarent" || res.TargetMood != "EAE-1" {
		t.Errorf("Esperava redução para Celarent (EAE-1), obteve %s (%s)", res.TargetName, res.TargetMood)
	}
	if res.ReducedSyllogism.Major.Subject != "M" || res.ReducedSyllogism.Major.Predicate != "T" {
		t.Errorf("Premissa maior reduzida incorreta: %+v", res.ReducedSyllogism.Major)
	}
	if len(res.Steps) == 0 {
		t.Errorf("Esperava passos didáticos de redução")
	}
}

func TestReducer_Camestres(t *testing.T) {
	// Camestres (AEE-2): Todo T é M; Nenhum t é M; Nenhum t é T
	s := Syllogism{
		Major:      prop(QuantifierA, "T", "M"),
		Minor:      prop(QuantifierE, "t", "M"),
		Conclusion: prop(QuantifierE, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Camestres: %v", err)
	}

	if !res.Reducible || res.TargetName != "Celarent" {
		t.Errorf("Esperava redução para Celarent, obteve %s", res.TargetName)
	}
	// A nova maior deve ser Nenhum M é t
	if res.ReducedSyllogism.Major.Subject != "M" || res.ReducedSyllogism.Major.Predicate != "t" {
		t.Errorf("Nova premissa maior deve ser M-t: %+v", res.ReducedSyllogism.Major)
	}
}

func TestReducer_Festino(t *testing.T) {
	// Festino (EIO-2): Nenhum T é M; Algum t é M; Algum t não é T
	s := Syllogism{
		Major:      prop(QuantifierE, "T", "M"),
		Minor:      prop(QuantifierI, "t", "M"),
		Conclusion: prop(QuantifierO, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Festino: %v", err)
	}

	if !res.Reducible || res.TargetName != "Ferio" || res.TargetMood != "EIO-1" {
		t.Errorf("Esperava redução para Ferio (EIO-1), obteve %s (%s)", res.TargetName, res.TargetMood)
	}
}

func TestReducer_Baroco_Indirect(t *testing.T) {
	// Baroco (AOO-2): Todo T é M; Algum t não é M; Algum t não é T
	s := Syllogism{
		Major:      prop(QuantifierA, "T", "M"),
		Minor:      prop(QuantifierO, "t", "M"),
		Conclusion: prop(QuantifierO, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Baroco: %v", err)
	}

	if !res.Reducible || res.TargetName != "Barbara" {
		t.Errorf("Esperava redução para Barbara, obteve %s", res.TargetName)
	}
	if !res.IndirectReduction {
		t.Errorf("Baroco deve ser uma redução indireta (per impossibile)")
	}
}

// -----------------------------------------------------------------------------
// Testes - 3ª Figura
// -----------------------------------------------------------------------------

func TestReducer_Darapti(t *testing.T) {
	// Darapti (AAI-3): Todo M é T; Todo M é t; Algum t é T
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierA, "M", "t"),
		Conclusion: prop(QuantifierI, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Darapti: %v", err)
	}

	if !res.Reducible || res.TargetName != "Darii" || res.TargetMood != "AII-1" {
		t.Errorf("Esperava redução para Darii (AII-1), obteve %s (%s)", res.TargetName, res.TargetMood)
	}
}

func TestReducer_Disamis(t *testing.T) {
	// Disamis (IAI-3): Algum M é T; Todo M é t; Algum t é T
	s := Syllogism{
		Major:      prop(QuantifierI, "M", "T"),
		Minor:      prop(QuantifierA, "M", "t"),
		Conclusion: prop(QuantifierI, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Disamis: %v", err)
	}

	if !res.Reducible || res.TargetName != "Darii" {
		t.Errorf("Esperava Darii, obteve %s", res.TargetName)
	}
}

func TestReducer_Datisi(t *testing.T) {
	// Datisi (AII-3): Todo M é T; Algum M é t; Algum t é T
	s := Syllogism{
		Major:      prop(QuantifierA, "M", "T"),
		Minor:      prop(QuantifierI, "M", "t"),
		Conclusion: prop(QuantifierI, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Datisi: %v", err)
	}

	if !res.Reducible || res.TargetName != "Darii" {
		t.Errorf("Esperava Darii, obteve %s", res.TargetName)
	}
}

func TestReducer_Felapton(t *testing.T) {
	// Felapton (EAO-3): Nenhum M é T; Todo M é t; Algum t não é T
	s := Syllogism{
		Major:      prop(QuantifierE, "M", "T"),
		Minor:      prop(QuantifierA, "M", "t"),
		Conclusion: prop(QuantifierO, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Felapton: %v", err)
	}

	if !res.Reducible || res.TargetName != "Ferio" || res.TargetMood != "EIO-1" {
		t.Errorf("Esperava Ferio, obteve %s", res.TargetName)
	}
}

func TestReducer_Bocardo_Indirect(t *testing.T) {
	// Bocardo (OAO-3): Algum M não é T; Todo M é t; Algum t não é T
	s := Syllogism{
		Major:      prop(QuantifierO, "M", "T"),
		Minor:      prop(QuantifierA, "M", "t"),
		Conclusion: prop(QuantifierO, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Bocardo: %v", err)
	}

	if !res.Reducible || res.TargetName != "Barbara" || !res.IndirectReduction {
		t.Errorf("Esperava redução indireta para Barbara, obteve %s (indireta: %t)", res.TargetName, res.IndirectReduction)
	}
}

func TestReducer_Ferison(t *testing.T) {
	// Ferison (EIO-3): Nenhum M é T; Algum M é t; Algum t não é T
	s := Syllogism{
		Major:      prop(QuantifierE, "M", "T"),
		Minor:      prop(QuantifierI, "M", "t"),
		Conclusion: prop(QuantifierO, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Ferison: %v", err)
	}

	if !res.Reducible || res.TargetName != "Ferio" {
		t.Errorf("Esperava Ferio, obteve %s", res.TargetName)
	}
}

// -----------------------------------------------------------------------------
// Testes - 4ª Figura
// -----------------------------------------------------------------------------

func TestReducer_Bramantip(t *testing.T) {
	// Bramantip (AAI-4): Todo T é M; Todo M é t; Algum t é T
	s := Syllogism{
		Major:      prop(QuantifierA, "T", "M"),
		Minor:      prop(QuantifierA, "M", "t"),
		Conclusion: prop(QuantifierI, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Bramantip: %v", err)
	}

	if !res.Reducible || res.TargetName != "Barbara" || res.TargetMood != "AAA-1" {
		t.Errorf("Esperava Barbara (AAA-1), obteve %s (%s)", res.TargetName, res.TargetMood)
	}
}

func TestReducer_Camenes(t *testing.T) {
	// Camenes (AEE-4): Todo T é M; Nenhum M é t; Nenhum t é T
	s := Syllogism{
		Major:      prop(QuantifierA, "T", "M"),
		Minor:      prop(QuantifierE, "M", "t"),
		Conclusion: prop(QuantifierE, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Camenes: %v", err)
	}

	if !res.Reducible || res.TargetName != "Celarent" || res.TargetMood != "EAE-1" {
		t.Errorf("Esperava Celarent, obteve %s", res.TargetName)
	}
}

func TestReducer_Dimaris(t *testing.T) {
	// Dimaris (IAI-4): Algum T é M; Todo M é t; Algum t é T
	s := Syllogism{
		Major:      prop(QuantifierI, "T", "M"),
		Minor:      prop(QuantifierA, "M", "t"),
		Conclusion: prop(QuantifierI, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Dimaris: %v", err)
	}

	if !res.Reducible || res.TargetName != "Darii" || res.TargetMood != "AII-1" {
		t.Errorf("Esperava Darii, obteve %s", res.TargetName)
	}
}

func TestReducer_Fesapo(t *testing.T) {
	// Fesapo (EAO-4): Nenhum T é M; Todo M é t; Algum t não é T
	s := Syllogism{
		Major:      prop(QuantifierE, "T", "M"),
		Minor:      prop(QuantifierA, "M", "t"),
		Conclusion: prop(QuantifierO, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Fesapo: %v", err)
	}

	if !res.Reducible || res.TargetName != "Ferio" || res.TargetMood != "EIO-1" {
		t.Errorf("Esperava Ferio, obteve %s", res.TargetName)
	}
}

func TestReducer_Fresison(t *testing.T) {
	// Fresison (EIO-4): Nenhum T é M; Algum M é t; Algum t não é T
	s := Syllogism{
		Major:      prop(QuantifierE, "T", "M"),
		Minor:      prop(QuantifierI, "M", "t"),
		Conclusion: prop(QuantifierO, "t", "T"),
	}

	reducer := NewReducer()
	res, err := reducer.Reduce(s)
	if err != nil {
		t.Fatalf("Erro ao reduzir Fresison: %v", err)
	}

	if !res.Reducible || res.TargetName != "Ferio" || res.TargetMood != "EIO-1" {
		t.Errorf("Esperava Ferio, obteve %s", res.TargetName)
	}
}

// -----------------------------------------------------------------------------
// Testes de Silogismo Inválido
// -----------------------------------------------------------------------------

func TestReducer_InvalidSyllogism(t *testing.T) {
	// Duas premissas negativas (EE-1)
	s := Syllogism{
		Major:      prop(QuantifierE, "M", "T"),
		Minor:      prop(QuantifierE, "t", "M"),
		Conclusion: prop(QuantifierE, "t", "T"),
	}

	reducer := NewReducer()
	_, err := reducer.Reduce(s)
	if err == nil {
		t.Fatalf("Esperava erro ao tentar reduzir silogismo inválido")
	}
}
