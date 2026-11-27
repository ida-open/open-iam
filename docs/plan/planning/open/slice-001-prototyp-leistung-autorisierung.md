# Slice slice-001: Prototyp zur Leistung der Autorisierung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung).

**Berührte Spec-Stellen:** `SPEC-189`, `SPEC-386`, `SPEC-399`, `SPEC-400`, `SPEC-404`.

**Verantwortlich:** —

**Autor:** Claude Code. **Datum:** 2026-11-27.

---

## 1. Ziel und Abgrenzung

**Ziel:** Vor der Umsetzung ist gemessen, ob Entscheidungen, Listen und die Prüfungen auf eigene Vorteile im Lastprofil
tragen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Produktiver Code von Kern oder Modulen — der Prototyp wird verworfen.
- Änderungen an Lastenheft oder Spezifikation — sie sind eigene, reviewte Änderungen.
- Optimierung über das hinaus, was die Antwort „trägt oder trägt nicht“ braucht — gehört zur Umsetzung.

## 2. Definition of Done

- [ ] Mutationen mit Vorteilsprüfung, Zielvergleich, Vorabberechnung und Serialisierung über den Rechtezähler sind in
      `PERF_LOAD_PROFILE` mit `PERF_POLICY_PROFILE` gemessen und gegen `API_MUTATION_P95_MS` gestellt
      ([LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance)).
- [ ] Einzelentscheidung, Stapel und beide Listenabfragen sind ebenso gemessen
      ([LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
      [LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung)).
- [ ] Ein Bericht nennt je Zusage, ob sie hält; für jede, die nicht hält, Alternative und Preis.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Prototyp in einem eigenen, verworfenen Verzeichnis | neu | Messgegenstand; läuft über `make` im Container |
| `repo.mk` und `harness/README.md` §Sensors | update | Target für den Messlauf |
| Messbericht unter `docs/plan/planning/` | neu | Beleg zu [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) und [LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) |

Ansatz: zuerst der Bestand nach `PERF_LOAD_PROFILE`, dann je Operationsart ein Messlauf; große Änderungen (viele
abhängige Objekte) und gleichzeitige Mutationen eines Mandanten sind eigene Fälle.

## 4. Trigger

**Start** (`next` → `in-progress`): Spezifikation, Sicht und ADRs zur Autorisierung stehen.

**Rückführungen:**

- `in-progress` → `next`: Entscheidungen und Mutationen lassen sich nicht in einem Slice messen.
- `in-progress` → `open`: Die Messumgebung steht nicht zur Verfügung.

## 5. Closure-Trigger

Beide Messungen liegen mit Protokoll vor, der Bericht ist reviewt, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Die Serialisierung je Mandant begrenzt den Durchsatz der Mutationen unter den Zielwert.
- Große Änderungen werden häufig an der Aufwandsgrenze abgewiesen.
- Der Prototyp misst etwas anderes als die spätere Umsetzung.

## 7. Closure-Notiz

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`.

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

Alle berührten Sub-Areas GF.
