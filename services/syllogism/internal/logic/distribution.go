package logic

import (
	"strings"
)

// IsSubjectDistributed indica se o sujeito de uma proposição categórica é distribuído (+).
// Regra: Distribuído nas proposições Universais (A e E).
func IsSubjectDistributed(q Quantifier) bool {
	return q == QuantifierA || q == QuantifierE
}

// IsPredicateDistributed indica se o predicado de uma proposição categórica é distribuído (+).
// Regra: Distribuído nas proposições Negativas (E e O).
func IsPredicateDistributed(q Quantifier) bool {
	return q == QuantifierE || q == QuantifierO
}

// TermDistributionInfo registra em que posições um termo aparece em uma proposição e se está distribuído.
type TermDistributionInfo struct {
	Term         string `json:"term"`
	InSubject    bool   `json:"in_subject"`
	InPredicate  bool   `json:"in_predicate"`
	Distributed  bool   `json:"distributed"`
}

// CheckTermDistribution verifica se um termo específico está distribuído em uma dada proposição.
// A comparação de termos ignora maiúsculas/minúsculas e espaços em excesso.
func CheckTermDistribution(term string, p Proposition) TermDistributionInfo {
	normalizedTarget := strings.ToLower(strings.TrimSpace(term))
	normSubject := strings.ToLower(strings.TrimSpace(p.Subject))
	normPredicate := strings.ToLower(strings.TrimSpace(p.Predicate))

	info := TermDistributionInfo{
		Term: term,
	}

	if normSubject != "" && normSubject == normalizedTarget {
		info.InSubject = true
		if IsSubjectDistributed(p.Quantifier) {
			info.Distributed = true
		}
	}

	if normPredicate != "" && normPredicate == normalizedTarget {
		info.InPredicate = true
		if IsPredicateDistributed(p.Quantifier) {
			info.Distributed = true
		}
	}

	return info
}
