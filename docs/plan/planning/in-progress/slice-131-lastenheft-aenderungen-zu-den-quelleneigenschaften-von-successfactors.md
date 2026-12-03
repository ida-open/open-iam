# Slice slice-131: Lastenheft-Änderungen zu den Quelleneigenschaften von SuccessFactors

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle).

**Berührte Spec-Stellen:** `SPEC-358` (Nr. 1) · `SPEC-507` (Nr. 4) · `SPEC-506` (Nr. 5, Nr. 8, Nr. 9) ·
`SPEC-450` (Nr. 2 i)) · `SPEC-231` · Bedrohungsregister (`THR-061`) · `SPEC-508` (`SF-E2E-018`, `SF-E2E-019`)

**Verantwortlich:** open-iam-w2 (Zweig slice-131)

**Autor:** Claude Code (Architect). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Das Lastenheft trägt die drei Entscheidungen des Menschen zu dem, was der Adapter von SAP SuccessFactors
liest: den Verweis für das Eintrittsdatum, die festen Eigenschaften der Auswahl und die Zone des Tags des Laufs.
Alle drei sind Änderungen des Lastenhefts (Draft, Stand vor der Änderung 0.96.0) und damit eine eigene, reviewte
Änderung mit Version-Bump; die nächste Version trägt der Kopf nach der Freigabe (0.97.0, §4), der Plan legt sie nicht
fest (`harness/README.md` §Safety).
Herkunft: Nachschau `docs/reviews/2026-12-03-slice-103-nachschau.md` (B-5, B-7) und Review
`docs/reviews/2026-12-03-slice-102.md` (F-3, F-4) und Verifikation
`docs/reviews/2026-12-03-slice-102-verifikation.md` (V-3); die Fragen heißen in
[slice-102](../done/slice-102-successfactors-befunde-ohne-traeger.md) §6 O-1 bis O-3.

**Liefer-Punkte (drei):**

1. **O-1, Eintrittsdatum.**
   [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) sagt „Eintritts- und
   Austrittsdatum werden nach c) zusammengefasst“; c) regelt allein das Austrittsdatum. Die Spezifikation führt heute
   die Regel b) (Eintritt vom vorrangigen Verhältnis, sonst `defect`) und kein „früheste der laufenden“. Optionen:
   - 1: den Verweis streichen. Wortlaut-Vorschlag für b): „Das Austrittsdatum wird nach c) zusammengefasst; das
     Eintrittsdatum kommt wie jede andere Angabe vom vorrangigen Beschäftigungsverhältnis.“ Die Spezifikation bleibt.
     Preis: Zwei laufende Verhältnisse ohne vorrangiges mit verschiedenem Beginn weisen den Datensatz ab.
   - 2: „früheste der laufenden“ im Lastenheft zusagen. Wortlaut-Vorschlag für c): „Das Eintrittsdatum ist das
     früheste der laufenden Beschäftigungsverhältnisse, ohne laufendes das des vorrangigen“, dazu ein Boundary-Kriterium
     (zwei laufende ohne vorrangiges mit verschiedenem Beginn). Dann ist `SPEC-506` Nr. 5 zu ändern, ein Fall in
     `SF-E2E-019` zu drehen. Preis: eine Zusage mehr; der Eintritt steuert nach
     [LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) die Aktivierung.
   Empfehlung (Architect, 2026-12-03): Option 1.
2. **O-2, feste Eigenschaften.**
   [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e) nennt als
   Voraussetzung allein „jedes abgebildete Feld“; die Auswahl liest immer auch `isECRecord`, `assignmentClass` und
   `endDate` (und `User.isPrimaryAssignment`). Ein verborgenes `endDate`, das leer erscheint, lässt Austritte
   ausbleiben, und die Schutzschwellen zählen das nicht. Optionen:
   - 1: die Eigenschaften nennen, keine Schutzschwelle. Wortlaut-Vorschlag für e), Voraussetzung: „… jedes abgebildete
     Feld und die Eigenschaften, nach denen der Adapter Personen und Beschäftigungsverhältnisse auswählt (Kennzeichen
     und Klasse des Beschäftigungsverhältnisses, Enddatum, Kennzeichnung als vorrangig), jeder Person lesen darf; fehlt
     eine dieser Eigenschaften, scheitert der Lauf; ein ihr verborgener Wert kann wie ein leerer wirken und einen
     Austritt ausbleiben lassen, das zählen die Schutzschwellen nicht.“ Der Rest bleibt in `THR-061` mit `residualRisk`
     hoch; der Security Owner entscheidet vor dem Release-Gate (Roadmap, `wave-008-release`).
   - 2: dazu eine Schutzschwelle für ausbleibende Austritte (Zähler der Personen ohne Austrittsdatum gegen den Lauf
     davor). Preis: eine Zusage und ein Zähler mehr; ein Mandant, dessen Austritte unregelmäßig fallen, hält Läufe an.
   - 3: nichts ändern. Die festen Eigenschaften stehen allein in der Spezifikation; das Lastenheft sagt weniger, als die
     Anleitung verlangt.
   Empfehlung (Architect, 2026-12-03): Option 1.

3. **O-3, Zone des Tags des Laufs.**
   [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) sagt „einer Zeitzone der
   Installation“ und lässt eine Änderung „für noch nicht wirksame Daten“ gelten; für den Tag, nach dem
   [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) „beendet“ entscheidet
   (`runDate` bei der Quelle, `TargetRef.runDate` beim Connector), sagt das Lastenheft nichts. Die Zone der Installation
   ([LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)) ist die einzige Zone des
   Lastenhefts; die Spezifikation wählt sie für den Tag des Laufs, und
   [ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) hat die Zone je
   Mandant verworfen. Beide Lesarten liefern denselben Tag, sobald die Instanz `READY` ist (`SPEC-450` Nr. 2 i)); sie
   unterscheiden sich im Weg, nicht in einem Fall. Optionen:
   - 1: Zone der Installation lassen; Wortlaut-Vorschlag für c): „Der Tag des Laufs ist der Kalendertag in der
     Zeitzone der Installation.“ Der Tag des Laufs folgt damit auch nach einer Änderung der Zone sofort der neuen, die
     Daten des Mandanten erst nach ihrer Anpassung.
   - 2: Zone des Mandanten; dann sind `SPEC-358` Nr. 1, `SPEC-450` Nr. 2 i), `SPEC-507` Nr. 4, `SPEC-231` und der Aufbau
     von `SF-E2E-018` zu ändern, und die Provisionierung braucht einen Port zur erfassten Zone, die allein in
     `open-iam-identity` liegt.
   - 3: nichts sagen; die Spezifikation gilt als Lesart.
   Empfehlung (Architect, 2026-12-03): Option 1, Zone der Installation lassen. Die Empfehlung kehrt sich damit um: Die
   erste Fassung nannte unter Option 1 „Zone des Mandanten lassen“; die Optionen sind getauscht, weil die Zone je
   Mandant keinen Rückhalt im Lastenheft hat und von
   [ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) verworfen ist;
   die Nummer blieb stehen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Code — der Slice ändert Text des Lastenhefts.
- Die Spec-Folge (`SPEC-506` Nr. 5 bei Option 2 zu O-1, Nr. 9, `THR-061`, Zähler bei Option 2 zu O-2) — die
  Spezifikation präzisiert das Lastenheft und greift ihm nicht vor; sie folgt **nach** der Freigabe in einem eigenen
  Lauf.
- Lastenheft-Umfang über die drei Punkte hinaus — jede weitere Zusage braucht ihre eigene Freigabe des Operators.

## 2. Definition of Done

- [x] O-1: Das Lastenheft trägt die vom Operator gewählte Option (Option 1 im Wortlaut der Freigabe).
- [x] O-2: Das Lastenheft trägt die vom Operator gewählte Option (Option 1 im Wortlaut der Freigabe); bei Option 3 steht
      keine Änderung, die Entscheidung steht in der Review-Notiz.
- [x] O-3: Das Lastenheft trägt die vom Operator gewählte Option (Option 1 im Wortlaut der Freigabe); bei Option 3 steht
      keine Änderung.
- [x] Der Lastenheft-Kopf trägt die nächste Version, die Historie eine Zeile mit Datum und Änderung (Version-Bump als
      eigene, reviewte Änderung); das Lastenheft nennt weder diesen Slice noch eine ADR noch die Spezifikation.
      Hinweis: Die Nummer 0.97.0 gilt, wenn dieser Slice zuerst in den Hauptzweig kommt (§6).
- [ ] `make docs-check` und `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag; sie nennt die Spec-Folge als Folge-Slice oder eigenen Lauf.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` ([LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b), c)) | update | O-1: Verweis streichen bzw. Regel zusagen |
| `spec/lastenheft.md` ([LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e)) | update | O-2: feste Eigenschaften nennen |
| `spec/lastenheft.md` ([LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c)) | update | O-3: Zone des Tags des Laufs |
| `spec/lastenheft.md` (Kopf, Historie) | update | Version-Bump und Historienzeile |
| `docs/reviews/<datum>-slice-131-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

Die Reihenfolge der Commits: Lastenheft-Änderung als eigener Commit (Kennung
[LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle)), dann Closure-Notiz, dann
der reine `git mv` (`AGENTS.md` §3.3).

## 4. Trigger

**Start** (`open` → `next`): Der Operator hat O-1, O-2 und O-3 entschieden, je Punkt mit der gewählten Option —
beobachtbar als Entscheidung in einer Review-Notiz oder in diesem §4 nachgetragen — **und** der Version-Bump des
Lastenhefts (Stand vor der Änderung 0.96.0) ist als eigene, reviewte Änderung freigegeben. Ohne beides bleibt der
Slice in `open/`; bis dahin gilt `SPEC-506` Nr. 5 wie geschrieben.

**Entscheidung (Start erfüllt):** Quelle: Operator, Freigabe „126–129, 131“ vom 2026-12-03 über NATS; gewählt gilt je
Punkt die Empfehlung des Architects im Wortlaut des Vorschlags: O-1 Option 1, O-2 Option 1, O-3 Option 1. Der
Version-Bump des Lastenhefts ist mit dieser Freigabe als eigene Änderung freigegeben; der Kopf trägt 0.97.0, die
endgültige Nummer legt der Koordinator beim Merge fest (ein Parallelzweig bumpt ebenfalls).

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): O-2 wählt Option 2 und zieht einen Zähler samt Schwellen nach sich — dann trennt
  ein eigener Slice diese Folge ab.
- `in-progress` → `open` (blockiert): Der Operator nimmt einen der drei Punkte zurück oder das Lastenheft wird
  abgenommen, bevor der Slice endet — danach gilt allein ein Change Request mit Version-Bump.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make docs-check` und `make gates` sind grün, die Closure-Notiz steht.

## 6. Risiken und offene Punkte

- Das Lastenheft wird zwischen Plan und Start abgenommen: Dann ist die Änderung ein Change Request statt einer
  Draft-Änderung — **Ausgang:** bei Closure; die Rückführung nach `open` in §4 ist der Weg.
- O-2 Option 1 nimmt den Rest „verborgenes `endDate`“ hin: Austritte bleiben aus, ohne Fehler und ohne Bericht. —
  **Ausgang:** weiter offen; Träger `THR-061` im Register mit `residualRisk` hoch, die Entscheidung des Security Owners
  trägt die Roadmap-Zeile `wave-008-release`.
- Der Zweig `slice-129` trägt im Kopf des Lastenhefts ebenfalls 0.97.0; beim Merge kollidieren Kopf und letzte
  Historienzeile. — **Ausgang:** entfallen mit Reihenfolge: Dieser Slice kommt zuerst als 0.97.0 in den Hauptzweig,
  `slice-129` bumpt danach neu; Träger ist der Koordinator beim Merge.
- Lesart-Fragen an den Operator aus Review und Zweitlesen
  (`docs/reviews/2026-12-03-slice-131-lastenheft-aenderungen-zu-den-quelleneigenschaften-von-successfactors.md`,
  `docs/reviews/2026-12-03-slice-131-lastenheft-zweitlesen.md`); der Wortlaut
  des Lastenhefts bleibt bis zur Antwort unverändert. Jede ist **weiter offen**; Träger: Entscheidung des Operators und
  die Zeile gleicher Kennung im Drift-Log der Roadmap; Trigger: die Antwort des Operators, dann folgt ein Slice der
  Lastenheft-Änderung ab `slice-148`. Keine neue Slice-Datei.
  - `LF-131-1` (O-2, Schutzschwellen): ob „das zählen die Schutzschwellen nicht“ allein den ausbleibenden Austritt bei
    verborgenem Enddatum meint („ihr“ ist doppeldeutig) oder auch verborgene abgebildete Felder, für die bisher
    „begrenzt durch die Schutzschwellen“ stand, und ob das eine Abschwächung der Zusage aus
    [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e) ist,
    die über
    [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) a) und d) erreichbar
    bleibt.
  - `LF-131-2` (O-2, Aufzählung): ob „Kennzeichen“ in der Aufzählung `isECRecord` oder das Kennzeichen des Bewerbers
    meint, und ob bei einem nicht lesbaren Enddatum der Lauf scheitert („fehlt eine dieser Eigenschaften“) oder kein
    Austritt entsteht („ein verborgener Wert kann wie ein leerer wirken“).
  - `LF-131-3` (Akzeptanzkriterien): Kriterien zur Zone des Tags des Laufs (Boundary kurz nach lokaler Mitternacht, Tag
    bei Beginn oder beim Lesen des Laufs), zum Scheitern bei fehlender fester Eigenschaft und zum Eintritt vom
    vorrangigen Verhältnis; ob „sofort der neuen Zone“ nach einer Änderung der Zone (nur in §1 dieses Plans, nicht im
    Lastenheft) zugesagt wird; ob der Tag der Übernahme beim Connector
    ([LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel)) im Lastenheft
    steht.
  - `LF-131-4` (Nachzug der Spezifikation nach der Antwort, ohne Slice-Datei): `SPEC-358` Nr. 1 nennt eine Lesart, weil
    das Lastenheft keine Zone nenne, und stimmt nach 0.97.0 nicht mehr; `SPEC-450` Nr. 2 i), `SPEC-507` Nr. 4,
    `SPEC-231`, `SF-E2E-018` und die Historie der Spezifikation tragen dieselbe Lesart; `SPEC-506` Nr. 9 und `THR-061`
    sind enger als das Lastenheft (nur `endDate`). Träger: Nachzug der Spezifikation nach der Antwort des Operators.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke` liegt im Umfeld von O-1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
