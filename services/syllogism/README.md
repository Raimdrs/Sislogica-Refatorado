# Microsserviços de Silogismos Aristotélicos (`services/syllogism`)

Conjunto de microsserviços em **Go 1.22** responsável pela análise formal, validação das regras aristotélicas (**V1 a V12**) e **redução formal de silogismos das Figuras 2, 3 e 4 para os modos perfeitos da 1ª Figura** (*Barbara, Celarent, Darii, Ferio*).

---

## 1. Módulos e Executáveis

1. **`cmd/validator` (Porta `50052`):** Validador das 12 regras clássicas e modernas de silogística aristotélica, detecção de falácias, modo e figura.
2. **`cmd/reducer` (Porta `50053`):** Redutor algorítmico dos modos válidos das figuras 2, 3 e 4 para a 1ª figura através das transformações codificadas nos nomes latinos medievais (*s, p, m, c*).

---

## 2. Validações Implementadas (V1 a V12)

### Validações Estruturais e de Termos
* **V1 — Contagem de Termos (Três Termos Estritos):** O argumento deve conter exatamente 3 termos unívocos: Maior ($T$), Menor ($t$) e Médio ($M$). Falha: *Falácia dos Quatro Termos (Quaternio Terminorum)*.
* **V2 — Posicionamento do Termo Médio:** O termo médio ($M$) deve constar na Premissa Maior e Menor, mas nunca na Conclusão. Falha: *Falácia do Médio Intruso na Conclusão*.
* **V3 — Termos da Conclusão:** O sujeito da conclusão deve ser o Termo Menor ($t$) e o predicado o Termo Maior ($T$). Falha: *Inversão Extensional do Argumento*.

### Validações de Distribuição
* **V4 — Distribuição do Termo Médio:** O termo médio ($M$) deve estar distribuído ($+$) em pelo menos uma das premissas. Falha: *Falácia do Médio Não Distribuído (Non Distributio Medii)*.
* **V5 — Distribuição do Termo Maior (Ilícito Maior):** Se o Termo Maior ($T$) estiver distribuído na conclusão, deve estar distribuído na Premissa Maior. Falha: *Falácia do Ilícito Maior (Illicit Process of the Major Term)*.
* **V6 — Distribuição do Termo Menor (Ilícito Menor):** Se o Termo Menor ($t$) estiver distribuído na conclusão, deve estar distribuído na Premissa Menor. Falha: *Falácia do Ilícito Menor (Illicit Process of the Minor Term)*.

### Validações de Qualidade
* **V7 — Exclusão de Duas Premissas Negativas:** Ao menos uma premissa deve ser afirmativa ($A$ ou $I$). Falha: *Falácia das Premissas Exclusivas*.
* **V8 — Conclusão de Premissas Afirmativas:** Premissas afirmativas exigem conclusão afirmativa. Falha: *Falácia da Conclusão Negativa Indevida*.
* **V9 — Premissa Negativa Exige Conclusão Negativa:** Premissa negativa exige conclusão negativa. Falha: *Falácia da Conclusão Afirmativa com Premissa Negativa*.

### Validações de Quantidade
* **V10 — Exclusão de Duas Premissas Particulares:** Ao menos uma premissa deve ser universal ($A$ ou $E$). Falha: *Falácia das Premissas Particulares*.
* **V11 — Premissa Particular Exige Conclusão Particular:** Premissa particular exige conclusão particular. Falha: *Falácia da Generalização Indevida na Conclusão*.

### Validação Existencial (Moderna vs. Aristotélica)
* **V12 — Pressuposição Existencial (Perspectiva Booleana):** Duas premissas universais não podem gerar conclusão particular sem pressuposição de classe não-vazia. Falha: *Falácia Existencial (Existential Fallacy)*.

---

## 3. Redutor Aristotélico para a 1ª Figura (`cmd/reducer`)

Implementa as regras escolásticas mnemônicas para redução direta e indireta:
* **Consoante Inicial:** define o modo destino da 1ª figura (`B` $\to$ *Barbara*, `C` $\to$ *Celarent*, `D` $\to$ *Darii*, `F` $\to$ *Ferio*).
* **s (*conversio simplex*):** conversão simples da proposição precedente ($E \leftrightarrow E$, $I \leftrightarrow I$).
* **p (*conversio per accidens*):** conversão por limitação ($A \to I$, $E \to O$).
* **m (*mutatio praemissarum*):** transposição (inversão) da ordem das premissas.
* **c (*per impossibile*):** redução indireta por contradição (para *Baroco* e *Bocardo*).

---

## 4. Como Executar

### Testes Unitários
```bash
cd services/syllogism
go test -v ./internal/logic/...
```

### Iniciar o Validador (Porta 50052)
```bash
go run cmd/validator/main.go
```

### Iniciar o Redutor (Porta 50053)
```bash
go run cmd/reducer/main.go
```

### Exemplo de Redução via HTTP

```bash
# Reduzindo Cesare (EAE-2) para Celarent (EAE-1)
curl -X POST http://localhost:50053/reduce \
  -H "Content-Type: application/json" \
  -d '{
    "major": { "quantifier": "E", "subject": "T", "predicate": "M" },
    "minor": { "quantifier": "A", "subject": "t", "predicate": "M" },
    "conclusion": { "quantifier": "E", "subject": "t", "predicate": "T" }
  }'
```
