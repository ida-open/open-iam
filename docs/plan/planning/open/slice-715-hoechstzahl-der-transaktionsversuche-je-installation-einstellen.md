# Slice slice-715: Höchstzahl der Transaktionsversuche je Installation einstellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-445` · `SPEC-441` Nr. 2 e) · `SPEC-401` Nr. 3 c) — gelesen, nicht geändert.

**Verantwortlich:** offen.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Installation setzt `TRANSACTION_MAX_ATTEMPTS` einmal, und jeder Baustein, der eine Transaktion nach einem
Konflikt wiederholt, hält sich daran. Ohne Angabe gilt weiter 5.

**Herkunft:** Schluss-Review zu
[slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md), G-3.

**Ist im Code,** geprüft am 2026-12-23: Die `Basiskomposition` reicht den Wert allein an den Prozesskern
(`processTransactionAttempts`). `ObjectComponent`, `RulePackageCatalog`, `SchemaQuery`, `RecalculationRunner` und
`AdoptOperatorBindings` nehmen ihn an, erhalten ihn dort aber nicht. `TenantAllowlist`, `RecalculationCatchup`,
`RuleActivationWork` und `ReplaySubjectBinding` lesen die Konstante, mit
[slice-835](slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md) auch `ModuleRegistry`. In der
ausgelieferten Einstellung weicht nichts ab, denn überall gilt 5.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an `open-iam-provisioning`:
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) ersetzt dort `OrderProcessor`. Dieser Slice
  folgt ihm und reicht den Wert allein in der Komposition weiter.
- Keine anderen Einstellungen je Installation — jede hat ihren eigenen Vertrag.
- Keine verteilte Komposition — sie entsteht in `wave-007-kompositionen` und übernimmt die Einstellung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Ein Wert für alle:** Die Komposition nimmt den Wert einmal entgegen, und jeder Baustein aus §1 begrenzt seine
      Wiederholungen damit. (T1, T2)
- [ ] **Ungültiger Wert:** Ein Wert unter 1 beendet den Aufbau mit `INSTALLATION_CONFIGURATION_INVALID`, bevor etwas
      geschrieben ist. (T3)

### Abnahme- und Closure-Pflichten

- [ ] §3 nennt vor `next` → `in-progress` die Dateien je Baustein gegen den Stand auf `main` und die Satztabelle samt
      der Fitness Function der zitierten ADR.
- [ ] Jede Zelle hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; neue Fälle tragen `@spec`,
      die [Matrix](../../../developer/spec-abdeckung.md) ist neu erzeugt.
- [ ] Der Diff ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review. An der Closure laufen alle E2E-Targets nach `SPEC-542` Anm. 10 Nr. 7.
- [ ] `make stempel-check` nennt keine Einheit ohne gültigen Stempel.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] `docs/user/` nennt die Einstellung, ihren Standardwert und ihre Untergrenze.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-catalog`: `TenantAllowlist.kt`; `blf-engine`: `RecalculationCatchup.kt`, `RuleActivationWork.kt`, `ModuleRegistry.kt` | update | Wert als Parameter statt Konstante |
| `referenzanwendung`: `Basiskomposition.kt`, `BlfModelComposition.kt`, `ReplaySubjectBinding.kt` | update | ein Parameter für alle Bausteine; `processTransactionAttempts` geht darin auf |
| `ProzessPseudonymFixture.kt` (`referenzanwendung/src/durchstich`) | update | neuer Name des Parameters |
| Unit-Fälle je Baustein, ein Fall über die Komposition | update / neu | T1 bis T3 |
| `docs/user/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Einstellung beschrieben; Matrix und Stempel aus den Läufen |

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| T1 | Wert 1, 2 und ohne Angabe; je Baustein aus §1 dauernder Konflikt | genau 1, 2 und 5 Durchläufe, danach der Ausgang nach `SPEC-441` Nr. 2 e) | Unit | der Baustein liest die Konstante; Grenze um eins verschoben |
| T2 | Komposition mit Wert 1; je Baustein ein Konflikt | kein Baustein wiederholt | Unit oder E2E, vor dem Start festzulegen | ein Baustein erhält den Wert nicht |
| T3 | Wert 0 und negativ an der Komposition | `INSTALLATION_CONFIGURATION_INVALID` mit dem Namen der Einstellung, nichts geschrieben | Unit | Prüfung erst beim ersten Konflikt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-004-kern` und
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) liegen in `done/`, der Operator hat den Bau
freigegeben, und kein Slice in `in-progress/` nennt in §3 `Basiskomposition.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `blf-catalog` und `blf-engine` trennen sich von der Verdrahtung.
- `in-progress` → `open` (blockiert): Die Provisionierung nimmt den Wert nach slice-660 nicht entgegen; dann entscheidet
  der Planner über einen Slice dort.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Ein weiterer Baustein mit eigener Wiederholung kommt bis zum Start hinzu und fehlt in §1. — **Ausgang:** bei der
  Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
