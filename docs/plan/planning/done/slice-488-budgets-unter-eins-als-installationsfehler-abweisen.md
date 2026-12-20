# Slice slice-488: Budgets unter eins als Installationsfehler abweisen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** SPEC-445, SPEC-542 Anm. 10 Nr. 7 und der Fehlercode `INSTALLATION_CONFIGURATION_INVALID`.

**Verantwortlich:** Codex (Implementer), Zweig slice-488.

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die fünf Klassen aus `CO-008` R-46 weisen ein Budget unter 1 mit `INSTALLATION_CONFIGURATION_INVALID`
ab statt mit `IllegalArgumentException` aus `require`: `ObjectTransactions` und `RecalculationRunner`
(`transactionAttempts`) in `blf-engine`, `RulePackageCatalog` und `SchemaQuery` in `blf-catalog`, `ProcessKernel` in
`blf-process`. Der Nachweis ist je Klasse ein Unit-Fall mit Budget 0 und −1, Fehlercode und unverändertem Zustand.
R-46 ist danach in [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) aufgelöst.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an Restarbeit und Leerlauf der Neuberechnung — das trägt
  [slice-454](../done/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md) in derselben Datei.
- Keine Änderung des Defaults oder der Grenze in `SPEC-445` — der Slice baut die festgelegte Abweisung.

## 2. Definition of Done

- [x] Je Klasse aus §1 weisen Budget 0 und −1 mit `INSTALLATION_CONFIGURATION_INVALID` ab, ohne Zustand anzulegen;
      je Fall ein Unit-Test mit `@spec`-Tag auf `SPEC-445`.
- [x] R-46 steht in `CO-008` als aufgelöst mit Beleg; ist es der letzte offene Punkt eines Moduls, zieht der Index nach.
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach
      [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md); `make coverage-check` hält
      die Untergrenzen.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`); unabhängige
      Verifikation belegt die DoD.
- [x] `make gates` grün.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

**Startabgleich auf `86fd9aada`.** slice-454 liegt in `done/`. Der Plan von slice-377 ändert die Modellauswertung.
Der Plan von slice-545 führt `ProcessKernel.kt` als gelesen. Seine Schreibstellen in der Engine liegen in
`EngineObjectWriter.kt` und `ObjectProcessObjectCommands.kt`. Beide Pläne lassen die fünf Produktionsdateien
dieses Slice als Schreibstellen frei. Vor dem Anspruch gilt dieser Abgleich auf dem dann aktuellen Hauptstand.

**Satztabelle zu `SPEC-445`.** `TRANSACTION_MAX_ATTEMPTS` zählt ganze Ausführungen und hat den Standard 5.
Die Grenze 1 ist einschließlich. Je Konstruktor weist die Installation 0 und −1 mit
`INSTALLATION_CONFIGURATION_INVALID` vor der ersten Änderung ab. Der Wert 1 bleibt zulässig.

| Klasse | Konfiguration im Konstruktor | Nachweis bei 0 und −1 |
|---|---|---|
| `ObjectTransactions` | `maxAttempts` | Fehlercode bei Konstruktion, kein persistierter Zustand. |
| `RecalculationRunner` | `transactionAttempts` | Fehlercode vor Arbeit am Vorrat. `maxAttempts` für den Auftrag bleibt auf seinem gültigen Wert. |
| `RulePackageCatalog` | `maxAttempts` | Fehlercode vor Änderung von Festlegungen oder Stand. |
| `SchemaQuery` | `maxAttempts` | Fehlercode bei Konstruktion, unveränderter Zustand. Der Ersatzfall für die bisherige Abweisung bei 0 steht in der Umzugsbilanz unten. |
| `ProcessKernel` | `transactionAttempts` | Fehlercode vor jeder Änderung an Prozessdaten. |

Vor der ersten Änderung sind die fünf Aufruferketten bis zur Komposition auf ihre Weitergabe der Ausnahme zu
lesen (§4). `InitializationFailed` ist der vorhandene öffentliche Fehlertyp der Initialisierung. Die Form der
Meldung richtet sich nach dem Fehlervertrag. Bestehende Testaufbauten liegen in `RulePackageCatalogTest`,
`SchemaQueryTest`, `ProcessKernelFixture` und den Engine-Fixtures. Je Modul hält die Dateitabelle die gewählten
Tests und ihre Zustandsbeobachtung fest. Die Abschlussentscheidung über den Index fällt beim Abgleich von R-46
mit den übrigen offenen Zeilen desselben Moduls in `CO-008`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-model` (`TransactionAttempts.kt`) | neu | Gemeinsame Prüfung des Installationsparameters für die Konstruktoren. |
| `blf/core/blf-engine/` (`ObjectTransactions.kt`, `RecalculationRunner.kt`) | update | Abweisung nach `SPEC-445` |
| `blf/core/blf-catalog/` (`RulePackageCatalog.kt`, `SchemaQuery.kt`) | update | Abweisung nach `SPEC-445` |
| `blf/core/blf-process/` (`ProcessKernel.kt`) | update | Abweisung nach `SPEC-445` |
| `TransactionAttemptsTest` | neu | Beide Konstruktionen öffnen keine Transaktion. |
| `RulePackageCatalogTest`, `SchemaQueryTest` | update | Kein Aufruf der Unit of Work. |
| `ProcessKernelTest` | update | Prozessdaten, Befehle und Audit bleiben leer. |
| [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) | update | R-46 aufgelöst |

Die Kompositionen `Basiskomposition` und `BlfModelComposition` verwenden die Standardbudgets.
`ObjectComponent` reicht den Wert an `ObjectTransactions` weiter. Kein produktiver Aufrufer fängt an diesen
Konstruktoren eine `IllegalArgumentException`. Die Tests prüfen außerdem die gültige Untergrenze 1.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `SchemaQueryTest` „maxAttempts unter 1 ist ein Programmfehler“ | `SchemaQueryTest` „Transaktionsbudget unter eins ist ein Installationsfehler“ | Ziel hält alles |

## 4. Trigger

**Start** (`next` → `in-progress`): slice-454 liegt in `done/`, und kein Slice in `in-progress/` ändert eine der
fünf Dateien aus §3.

- `in-progress` → `next`: Ein Aufrufer verlässt sich auf die `IllegalArgumentException`; dann braucht die Abweisung
  eine Entscheidung zur Weitergabe des Fehlers.
- `in-progress` → `open`: Ein Slice aus `wave-004-kern` beansprucht eine der fünf Dateien.

## 5. Closure-Trigger

Die DoD ist bestätigt, R-46 ist aufgelöst, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein Konstruktor, der in der Komposition vor der Fehlerbehandlung läuft, kann den Code nicht melden. **Ausgang** ·
  siehe §7.

## 7. Closure-Notiz

**Lieferung.** Alle fünf Konstruktoren rufen `checkTransactionAttempts` auf. Die fünf mit `@spec SPEC-445`
gekennzeichneten Unit-Fälle bestätigen für 0 und −1 die Ausnahme `InitializationFailed` mit
`INSTALLATION_CONFIGURATION_INVALID` und dem Parameter `TRANSACTION_MAX_ATTEMPTS`. In Engine und Katalog bleibt
der Transaktionszähler bei null, im Prozesskern bleiben Prozessdaten, Befehle und Audit leer. In jedem Fall
gelingt anschließend die Konstruktion mit 1.

Der [Sammel-Carveout](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) führt R-46 mit den vier
Testklassen als aufgelöst. Die [Welle](../wave-004-kern.md) verweist auf den Beleg. Für die drei Kernmodule sind
R-20, R-23 und R-44 weiter offen. Der [Carveout-Index](../../carveouts/README.md) führt CO-008 weiter als aktiv.

**Review und Verifikation.** Das [Review](../../../reviews/2026-12-20-slice-488-review.md) fand in §3 die
falsche Änderungsart für `TransactionAttemptsTest.kt`. Die
[Nachschau](../../../reviews/2026-12-20-slice-488-nachschau.md)
bestätigt die Korrektur anhand des Dateistatus A.
Die [Verifikation](../../../reviews/2026-12-20-slice-488-verifikation.md)
bestätigt die fünf Konstruktoren, den Rotlauf auf JDK 21 und 25, die endgültigen Fälle auf beiden JDKs und die
Zuordnung zur Spezifikation. Alle Befunde sind geschlossen.

**Validator.** Entfällt. Die Änderung setzt den bestehenden Fehlervertrag an internen Konstruktoren um.
Die Referenzkompositionen verwenden die zulässigen Standardbudgets.

**Risiko aus §6 · entfallen.** Die beiden Kompositionen verwenden die Standardwerte. Beim expliziten Budget
reicht der öffentliche Konstruktor von `ObjectComponent` die Ausnahme weiter. An keinem der fünf Aufrufpfade
fängt ein produktiver Aufrufer die frühere Ausnahme ab.

**Sensoren.** Der Lieferlauf meldete 589 bestandene Vertragsfälle. Alle 22 gemessenen Module halten ihre
geltenden Abdeckungsgrenzen. Der Integrationslauf bestätigte die drei Adaptereinheiten, eine DDL-Stichprobe
und eine übernommene DDL-Einheit. Der Verifier fand beim anschließenden `make stempel-check` keine fehlenden
Integrations- oder Generatorstempel. Der Slice-Diff berührt keinen Pfad nach `SPEC-542` Anm. 10 Nr. 7.
Die Belege für die Referenzanwendung im Diff liegen unter `stempel/`. Ein E2E-Lauf ist hier nicht ausgelöst.

**Merge-Stand.** Auf dem sauberen Lieferstand `df781d0c2` mit Hauptzweig-Vorgänger `f1a1b1018` endete
`make spec-abdeckung gates` mit Exit 0. Die Matrix meldete 2820 Fälle, 592 Positionen ohne Nachweis und
0 Formbefunde. Der Gate-Stempel gehört zu diesem Commit. Alle fünf Integrationsstempel waren gültig,
589 Vertragsausführungen bestanden.

**Lerneintrag · neuer Sensor.** Die fünf Konstruktorfälle koppeln die beiden ungültigen Werte an eine
Zustandsprüfung und an die erfolgreiche Konstruktion mit 1. Dadurch fällt auch eine um eins zu strenge
Untergrenze auf.

**Beobachtungs-Register.** F-1 gehört zur bestehenden Klasse
[BEO-ALL/plan-tabelle-neben-dem-code](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-488.md).
Die Klasse ist seit wave-010-durchstich verkörpert. Der Abgleich von §3 mit
`git diff --name-status` unterscheidet neue Testdateien von Änderungen vorhandener Tests.
Die drei Paarungen prüft die Wellen-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Der Gegenstand liegt im Kern (`blf-engine`, `blf-catalog`, `blf-process`); die
fünf Stellen teilen eine Festlegung und einen Fehlercode.

**Vorgelagert — offene Beobachtungen sichten.** Das [Beobachtungs-Register](../observations/README.md) wird beim
Übergang nach `next/` gesichtet.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
