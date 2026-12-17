# Slice slice-484: Carveouts der Welle 011 prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Audit-Kennung:** `slice-CO-AUDIT-wave-011-testabdeckung`.

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md).

**Berührte Spec-Stellen:** SPEC-080, SPEC-081 und SPEC-082 als Bezug zum Ausnahmerahmen.

**Verantwortlich:** Claude (Zweig `main`), übernommen von Codex am 2026-12-17 auf Entscheidung des Operators.

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die aktiven Carveouts der Welle-011-Closure erhalten je einen aktuellen, unabhängig geprüften
Ausgang mit dem verbleibenden Träger. Der Audit betrifft die beiden offenen Akten und den Index.
Die Produktauflösung und der frisch geprüfte Abschlussstand der Welle folgen ihren eigenen Triggern.

## 2. Definition of Done

- [x] Jeder aktive Carveout ist gegen den veröffentlichten Prüfstand, seinen Auflösungs-Trigger und seinen
      verbleibenden Folge-Träger geprüft. Die Akten und ihr Index führen dasselbe Prüfdatum.
- [x] Der Statusausgang ist je Akte ausdrücklich bestätigt. Der Auditblock in §7 trägt den Beleg für die
      Ergebnisnotiz zur Wellen-Closure.
- [x] Die Ergebnisnotiz der Welle enthält den Auditblock vor dem reinen Wellen-Move.
- [x] `make gates` und `make stempel-check` sind auf dem exakten Lieferstand grün. Getrennte Review- und
      Verifier-Berichte liegen in `docs/reviews/`.
- [x] Closure-Notiz mit Risikoausgang, Registersichtung und Steering-Loop-Eintrag.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?
Die Tabelle hält Pfad-Kandidaten für §8 fest.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) | Auditdatum und Beleg | Mandantenbelegung, verbleibende Gegenstellenbindung und Träger Slice 250 abgleichen. |
| [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) | Auditdatum und Beleg | Auflösungen und verbleibende Einzelpunkte lesen. Den eingetretenen Arbeitsbeginn zu R-46 belegen. |
| [Carveout-Index](../../carveouts/README.md) | Auditdaten | Status, Folgeschnitt und Prüftermin gegen die Akten abgleichen. |

Maßgeblich sind der veröffentlichte Hauptzweig sowie die versionierten Slices, die die Akten für die
jeweiligen Restpfade führen. Das Audit liest alle aktiven Akten. Für eine ausgelöste Variante unterscheidet
es den Beginn eines Folge-Slice vom bestandenen Auflösungsbeleg. Der Auditblock trägt je Fall den Status
und den nächsten beobachtbaren Abschlussbeleg.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md` §Carveout-Audit-Slice.

**Start** (`next` → `in-progress`): Beide aktiven Carveouts und ihre Träger sind auf dem veröffentlichten
Hauptzweig verifizierbar. Der Auditblock ist eine eigene Voraussetzung vor dem Abschluss der Welle.

**Wiederaufnahme nach Veröffentlichung des Vorabbelegs:** Die Wellen-Results sind zur Übernahme des Auditblocks bereit.

- `in-progress` → `next`: Eine Akte benötigt wegen eines entfallenen Triggers eine Folgeentscheidung.
- `in-progress` → `open`: Ein anderer Lauf ändert eine der aktiven Akten gleichzeitig, oder nach veröffentlichtem
  Prüfbeleg steht die Übernahme in die Wellen-Results noch aus.

## 5. Closure-Trigger

Die geprüften Ausgänge stehen in beiden Akten, im Index und in §7 dieses Slice. Getrennte Rollenberichte,
Vollgate und Stempelprüfung bestätigen den Lieferstand.
Der Abschluss des Audit-Slice setzt die verankerte Übernahme in die Ergebnisnotiz der Welle voraus.

## 6. Risiken und offene Punkte

- Ein begonnener Träger kann den Eindruck einer Auflösung erzeugen. Das Audit bindet den Ausgang an den
  veröffentlichten Auflösungsbeleg der Akte. **Ausgang** · siehe §7.

## 7. Closure-Notiz

### Carveout-Audit

Die aktiven Akten wurden am 16. Dezember 2026 auf dem veröffentlichten Stand `a1a86851b` geprüft.
Seit der Anlage am 2. Dezember sind unter anderem die Wellen 002, 003 und 012 abgeschlossen.
Die folgenden Ausgänge bestätigen den weiteren Status beider Akten ausdrücklich.

| Carveout | Ausgang | Verbleibender Nachweis |
|---|---|---|
| [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) | Weiter aktiv. Slice 249 belegt Orte und Zugangsdaten je Mandant. Die Bedingungen 1 und 2 tragen Slices 048 und 058. | [Slice 250](../open/slice-250-zugangsdaten-des-ziels-an-die-gegenstelle-binden.md) trägt Gegenstellenbindung und Tokenabruf aus Trigger 3. |
| [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) | Weiter aktiv. Das Register führt 49 Kennungen. | Die Akte nennt die Träger in den Wellen 004, 005 und 006. Der geprüfte Eintritt für R-46 betrifft den begonnenen Slice 454. |

Der Anspruch von [Slice 454](../in-progress/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md) nennt
`RecalculationRunner.kt`. Der produktive Stand führt für `transactionAttempts` weiter `require`.
Der Starttrigger gilt für alle fünf Klassen der Zeile R-46. Den Auflösungsbeleg zu SPEC-445 trägt
[slice-488](../open/slice-488-budgets-unter-eins-als-installationsfehler-abweisen.md) in der Kernwelle
(Review F-1, F-2). Für R-16 belegt die
[Verifikation von Slice 300](../../../reviews/2026-12-10-slice-300-verifikation.md) die Serialisierung des
Rollenentzugs über `assignmentRevision` in `AssignmentGate.end`.
[Slice 057](../open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) trägt die übergreifende Sperrfolge.

Der [Index](../../carveouts/README.md) weist zwei aktive und sechs aufgelöste Akten aus. Der technische
Ausnahmevertrag der Gates liegt in SPEC-080 bis SPEC-082. Die beiden aktiven Akten tragen fachliche
Abweichungen mit Review und Verifikation. Ihr Prüfdatum ist im Index und in beiden Akten gebunden.

**Risikoausgang.** Entfallen: Der Beginn von Slice 454 ist im Audit ausdrücklich als Trigger für die Arbeit
erfasst, nicht als Auflösung; den Ausgang der Auflösung trägt erst der Produktnachweis von slice-488.

**Steering-Loop.** Die Sichtung des [Beobachtungs-Registers](../observations/README.md) bindet das Prüfdatum
an den konkret gelesenen Stand und den veröffentlichten Folge-Träger. Das Review fand einen eingetretenen Trigger ohne
ausführenden Slice: Beleg `evidence/slice-484.md` in `BEO-ALL/uebergebener-befund-ohne-traeger`.

**Lerneintrag.** Ein Audit, das einen eingetretenen Trigger feststellt, nennt im selben Zug den ausführenden Slice;
„fällig in der Welle“ ist kein Träger. Geschärft ist keine Regel: Der Eintrag zählt im Register.

**Belege.** [Review](../../../reviews/2026-12-17-slice-484-review.md) mit Nachschau (F-1 und F-2 behoben),
[Verifikation](../../../reviews/2026-12-17-slice-484-verifikation.md) (V-1 und V-4 behoben). Den Auditblock trägt
die Ergebnisnotiz `wave-011-testabdeckung-results.md` §Trigger-Audit. `make gates` mit `make stempel-check` läuft auf
dem Stand dieses Commits; der Nachweis steht im Gate-Nachweis des Repos.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Die bestehende Aktenablage hat einen eigenen Prüfprozess nach Modul 7
und ist an die Wellen-Closure gebunden.

**Vorgelagert — offene Beobachtungen sichten.** Das
[Beobachtungs-Register](../observations/README.md) wird auf wiederkehrende Auditabweichungen gesichtet.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
