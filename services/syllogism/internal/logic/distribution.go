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
// A comparação preserva a distinção estrita entre o Termo Maior 'T' e o Termo Menor 't'.
func CheckTermDistribution(term string, p Proposition) TermDistributionInfo {
	info := TermDistributionInfo{
		Term: term,
	}

	if TermsMatch(p.Subject, term) {
		info.InSubject = true
		if IsSubjectDistributed(p.Quantifier) {
			info.Distributed = true
		}
	}

	if TermsMatch(p.Predicate, term) {
		info.InPredicate = true
		if IsPredicateDistributed(p.Quantifier) {
			info.Distributed = true
		}
	}

	return info
}
