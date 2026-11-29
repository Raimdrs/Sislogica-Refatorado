package logic

import (
	"fmt"
	"strings"
)

// MoodInfo representa os dados de identificação de um modo clássico de silogismo.
type MoodInfo struct {
	Name             string `json:"name"`              // Ex: Barbara, Celarent, Cesare
	Figure           int    `json:"figure"`            // 1, 2, 3, 4
	MoodCode         string `json:"mood_code"`         // Ex: AAA-1, EAE-2
	ExistentialDep   bool   `json:"existential_dep"`   // true se depende de pressuposição existencial (subalterno / modo fraco)
}

// classicalMoods mapeia códigos "MODO-FIGURA" (ex: "AAA-1") para seus nomes latinos clássicos.
var classicalMoods = map[string]MoodInfo{
	// 1ª Figura
	"AAA-1": {Name: "Barbara", Figure: 1, MoodCode: "AAA-1", ExistentialDep: false},
	"EAE-1": {Name: "Celarent", Figure: 1, MoodCode: "EAE-1", ExistentialDep: false},
	"AII-1": {Name: "Darii", Figure: 1, MoodCode: "AII-1", ExistentialDep: false},
	"EIO-1": {Name: "Ferio", Figure: 1, MoodCode: "EIO-1", ExistentialDep: false},
	"AAI-1": {Name: "Barbari", Figure: 1, MoodCode: "AAI-1", ExistentialDep: true},
	"EAO-1": {Name: "Celaront", Figure: 1, MoodCode: "EAO-1", ExistentialDep: true},

	// 2ª Figura
	"EAE-2": {Name: "Cesare", Figure: 2, MoodCode: "EAE-2", ExistentialDep: false},
	"AEE-2": {Name: "Camestres", Figure: 2, MoodCode: "AEE-2", ExistentialDep: false},
	"EIO-2": {Name: "Festino", Figure: 2, MoodCode: "EIO-2", ExistentialDep: false},
	"AOO-2": {Name: "Baroco", Figure: 2, MoodCode: "AOO-2", ExistentialDep: false},
	"EAO-2": {Name: "Cesaro", Figure: 2, MoodCode: "EAO-2", ExistentialDep: true},
	"AEO-2": {Name: "Camestros", Figure: 2, MoodCode: "AEO-2", ExistentialDep: true},

	// 3ª Figura
	"AAI-3": {Name: "Darapti", Figure: 3, MoodCode: "AAI-3", ExistentialDep: true},
	"IAI-3": {Name: "Disamis", Figure: 3, MoodCode: "IAI-3", ExistentialDep: false},
	"AII-3": {Name: "Datisi", Figure: 3, MoodCode: "AII-3", ExistentialDep: false},
	"EAO-3": {Name: "Felapton", Figure: 3, MoodCode: "EAO-3", ExistentialDep: true},
	"OAO-3": {Name: "Bocardo", Figure: 3, MoodCode: "OAO-3", ExistentialDep: false},
	"EIO-3": {Name: "Ferison", Figure: 3, MoodCode: "EIO-3", ExistentialDep: false},

	// 4ª Figura
	"AAI-4": {Name: "Bramantip", Figure: 4, MoodCode: "AAI-4", ExistentialDep: true},
	"AEE-4": {Name: "Camenes", Figure: 4, MoodCode: "AEE-4", ExistentialDep: false},
	"IAI-4": {Name: "Dimaris", Figure: 4, MoodCode: "IAI-4", ExistentialDep: false},
	"EAO-4": {Name: "Fesapo", Figure: 4, MoodCode: "EAO-4", ExistentialDep: true},
	"EIO-4": {Name: "Fresison", Figure: 4, MoodCode: "EIO-4", ExistentialDep: false},
	"AEO-4": {Name: "Calemos", Figure: 4, MoodCode: "AEO-4", ExistentialDep: true},
}

// DetermineFigure identifica a figura do silogismo (1, 2, 3 ou 4) com base na posição do Termo Médio (M).
// Retorna 0 se a posição de M for inconsistente com as quatro figuras clássicas.
func DetermineFigure(middleTerm string, major, minor Proposition) int {
	normM := strings.ToLower(strings.TrimSpace(middleTerm))
	if normM == "" {
		return 0
	}

	majorSubj := strings.ToLower(strings.TrimSpace(major.Subject)) == normM
	majorPred := strings.ToLower(strings.TrimSpace(major.Predicate)) == normM
	minorSubj := strings.ToLower(strings.TrimSpace(minor.Subject)) == normM
	minorPred := strings.ToLower(strings.TrimSpace(minor.Predicate)) == normM

	// 1ª Figura: M-T, t-M (M é sujeito na maior e predicado na menor)
	if majorSubj && minorPred {
		return 1
	}

	// 2ª Figura: T-M, t-M (M é predicado na maior e predicado na menor)
	if majorPred && minorPred {
		return 2
	}

	// 3ª Figura: M-T, M-t (M é sujeito na maior e sujeito na menor)
	if majorSubj && minorSubj {
		return 3
	}

	// 4ª Figura: T-M, M-t (M é predicado na maior e sujeito na menor)
	if majorPred && minorSubj {
		return 4
	}

	return 0
}

// GetMoodCode gera o código de modo no formato "XXX-N" (ex: "AAA-1").
func GetMoodCode(major, minor, conclusion Proposition, figure int) string {
	code := fmt.Sprintf("%s%s%s", major.Quantifier, minor.Quantifier, conclusion.Quantifier)
	if figure > 0 {
		return fmt.Sprintf("%s-%d", code, figure)
	}
	return code
}

// LookupTraditionalName busca o nome latino tradicional correspondente ao modo e figura.
func LookupTraditionalName(moodCode string) (MoodInfo, bool) {
	info, found := classicalMoods[strings.ToUpper(strings.TrimSpace(moodCode))]
	return info, found
}
