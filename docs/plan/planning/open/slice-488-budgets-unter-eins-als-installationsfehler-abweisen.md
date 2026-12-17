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

**Berührte Spec-Stellen:** SPEC-445 und der Fehlercode `INSTALLATION_CONFIGURATION_INVALID`.

**Verantwortlich:** —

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
  [slice-454](../in-progress/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md) in derselben Datei.
- Keine Änderung des Defaults oder der Grenze in `SPEC-445` — der Slice baut die festgelegte Abweisung.

## 2. Definition of Done

- [ ] Je Klasse aus §1 weisen Budget 0 und −1 mit `INSTALLATION_CONFIGURATION_INVALID` ab, ohne Zustand anzulegen;
      je Fall ein Unit-Test mit `@spec`-Tag auf `SPEC-445`.
- [ ] R-46 steht in `CO-008` als aufgelöst mit Beleg; ist es der letzte offene Punkt eines Moduls, zieht der Index nach.
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach
      [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md); `make coverage-check` hält
      die Untergrenzen.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`); unabhängige
      Verifikation belegt die DoD.
- [ ] `make gates` grün.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/` (`ObjectTransactions.kt`, `RecalculationRunner.kt`) | update | Abweisung nach `SPEC-445` |
| `blf/core/blf-catalog/` (`RulePackageCatalog.kt`, `SchemaQuery.kt`) | update | Abweisung nach `SPEC-445` |
| `blf/core/blf-process/` (`ProcessKernel.kt`) | update | Abweisung nach `SPEC-445` |
| Testquellen der drei Module | update | Budget 0 und −1 je Klasse |
| [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) | update | R-46 aufgelöst |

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

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Der Gegenstand liegt im Kern (`blf-engine`, `blf-catalog`, `blf-process`); die
fünf Stellen teilen eine Festlegung und einen Fehlercode.

**Vorgelagert — offene Beobachtungen sichten.** Das [Beobachtungs-Register](../observations/README.md) wird beim
Übergang nach `next/` gesichtet.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
