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

**Verantwortlich:** Codex (Zweig `slice-484`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die aktiven Carveouts der Welle-011-Closure erhalten je einen aktuellen, unabhängig geprüften
Ausgang mit dem verbleibenden Träger. Der Audit betrifft die beiden offenen Akten und den Index.
Die Produktauflösung und der frisch geprüfte Abschlussstand der Welle folgen ihren eigenen Triggern.

## 2. Definition of Done

- [ ] Jeder aktive Carveout ist gegen den veröffentlichten Prüfstand, seinen Auflösungs-Trigger und seinen
      verbleibenden Folge-Träger geprüft. Die Akten und ihr Index führen dasselbe Prüfdatum.
- [ ] Der Statusausgang ist je Akte ausdrücklich bestätigt. Der Auditblock in §7 trägt den Beleg für die
      Ergebnisnotiz zur Wellen-Closure.
- [ ] Die Ergebnisnotiz der Welle enthält den Auditblock vor dem reinen Wellen-Move.
- [ ] `make gates` und `make stempel-check` sind auf dem exakten Lieferstand grün. Getrennte Review- und
      Verifier-Berichte liegen in `docs/reviews/`.
- [ ] Closure-Notiz mit Risikoausgang, Registersichtung und Steering-Loop-Eintrag.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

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
| [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) | Weiter aktiv. Das Register führt 49 Kennungen. Für 20 Kennungen ist ein verbleibender Pfad oder Teilpfad ausgewiesen. | Die Akte nennt die Träger in den Wellen 004, 005 und 006. Der geprüfte Eintritt für R-46 betrifft den begonnenen Slice 454. |

Der Anspruch von [Slice 454](../in-progress/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md) nennt
`RecalculationRunner.kt`. Der produktive Stand führt für `transactionAttempts` weiter `require`.
Der Auflösungsbeleg zu SPEC-445 bleibt in der Kernwelle fällig. Für R-16 belegt Slice 482 die geteilte
Rechtesperre in der PostgreSQL-Sitzung. [Slice 057](../open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md)
trägt weiterhin die übergreifende Sperrfolge und die Akten nennen die übrigen Restpfade.

Der [Index](../../carveouts/README.md) weist zwei aktive und sechs aufgelöste Akten aus. Der technische
Ausnahmevertrag der Gates liegt in SPEC-080 bis SPEC-082. Die beiden aktiven Akten tragen fachliche
Abweichungen mit Review und Verifikation. Ihr Prüfdatum ist im Index und in beiden Akten gebunden.

**Risikoausgang.** Der Beginn von Slice 454 ist im Audit ausdrücklich als Trigger für die Arbeit erfasst.
Den Ausgang der Auflösung trägt erst der Produktnachweis der Kernwelle.

**Steering-Loop.** Die Sichtung des [Beobachtungs-Registers](../observations/README.md) bindet das Prüfdatum
an den konkret gelesenen Stand und den veröffentlichten Folge-Träger. Keine neue Beobachtung.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Die bestehende Aktenablage hat einen eigenen Prüfprozess nach Modul 7
und ist an die Wellen-Closure gebunden.

**Vorgelagert — offene Beobachtungen sichten.** Das
[Beobachtungs-Register](../observations/README.md) wird auf wiederkehrende Auditabweichungen gesichtet.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
