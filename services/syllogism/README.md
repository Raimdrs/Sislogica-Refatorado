# Microsserviço de Validação de Silogismos Aristotélicos (`services/syllogism`)

Microsserviço em **Go 1.22** responsável pela análise formal, identificação de falácias e validação das **12 regras clássicas e modernas de silogística aristotélica (V1 a V12)**.

---

## 1. Sumário das Validações Implementadas (V1 a V12)

### 1. Validações Estruturais e de Termos
* **V1 — Contagem de Termos (Três Termos Estritos):** O argumento deve conter exatamente 3 termos unívocos: Maior ($T$), Menor ($t$) e Médio ($M$). Falha: *Falácia dos Quatro Termos (Quaternio Terminorum)*.
* **V2 — Posicionamento do Termo Médio:** O termo médio ($M$) deve constar na Premissa Maior e Menor, mas nunca na Conclusão. Falha: *Falácia do Médio Intruso na Conclusão*.
* **V3 — Termos da Conclusão:** O sujeito da conclusão deve ser o Termo Menor ($t$) e o predicado o Termo Maior ($T$). Falha: *Inversão Extensional do Argumento*.

### 2. Validações de Distribuição
* **V4 — Distribuição do Termo Médio:** O termo médio ($M$) deve estar distribuído ($+$) em pelo menos uma das premissas (como sujeito em $A, E$ ou predicado em $E, O$). Falha: *Falácia do Médio Não Distribuído (Non Distributio Medii)*.
* **V5 — Distribuição do Termo Maior (Ilícito Maior):** Se o Termo Maior ($T$) estiver distribuído ($+$) na conclusão, deve estar distribuído na Premissa Maior. Falha: *Falácia do Ilícito Maior (Illicit Process of the Major Term)*.
* **V6 — Distribuição do Termo Menor (Ilícito Menor):** Se o Termo Menor ($t$) estiver distribuído ($+$) na conclusão, deve estar distribuído na Premissa Menor. Falha: *Falácia do Ilícito Menor (Illicit Process of the Minor Term)*.

### 3. Validações de Qualidade
* **V7 — Exclusão de Duas Premissas Negativas:** Ao menos uma premissa deve ser afirmativa ($A$ ou $I$). Falha: *Falácia das Premissas Exclusivas*.
* **V8 — Conclusão de Premissas Afirmativas:** Se ambas as premissas forem afirmativas, a conclusão deve ser afirmativa. Falha: *Falácia da Conclusão Negativa Indevida*.
* **V9 — Premissa Negativa Exige Conclusão Negativa:** Se uma das premissas for negativa ($E$ ou $O$), a conclusão deve ser negativa. Falha: *Falácia da Conclusão Afirmativa com Premissa Negativa*.

### 4. Validações de Quantidade
* **V10 — Exclusão de Duas Premissas Particulares:** Ao menos uma premissa deve ser universal ($A$ ou $E$). Falha: *Falácia das Premissas Particulares*.
* **V11 — Premissa Particular Exige Conclusão Particular:** Se uma das premissas for particular ($I$ ou $O$), a conclusão deve ser particular. Falha: *Falácia da Generalização Indevida na Conclusão*.

### 5. Validação Existencial (Moderna vs. Aristotélica)
* **V12 — Pressuposição Existencial (Perspectiva Booleana):** Duas premissas universais ($AA, AE, EA$) não podem gerar conclusão particular ($I, O$) sem pressuposto de classe não-vazia. Falha: *Falácia Existencial (Existential Fallacy)* — válida sob a visão aristotélica clássica (modos subalternos como Darapti, Felapton, Bramantip), mas inválida na lógica booleana moderna.

---

## 2. Como Executar

### Localmente com Go
```bash
cd services/syllogism
go test -v ./internal/logic/...
go run cmd/validator/main.go
```

Porta padrão: **`50052`** (configurável via variável de ambiente `PORT`).

### Exemplo de Requisição

```bash
curl -X POST http://localhost:50052/validate \
  -H "Content-Type: application/json" \
  -d '{
    "major": { "quantifier": "A", "subject": "homens", "predicate": "mortais" },
    "minor": { "quantifier": "A", "subject": "gregos", "predicate": "homens" },
    "conclusion": { "quantifier": "A", "subject": "gregos", "predicate": "mortais" },
    "strict_boolean": true
  }'
```
