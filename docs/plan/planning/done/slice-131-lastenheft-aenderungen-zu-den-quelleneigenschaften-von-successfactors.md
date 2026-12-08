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
Änderung mit Version-Bump; die nächste Version trägt der Kopf nach der Freigabe (0.97.0, §4;
`harness/README.md` §Safety).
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
      Hinweis: Die Nummer 0.97.0 gilt, weil dieser Slice zuerst in den Hauptzweig kommt (§4, §6).
- [x] `make docs-check` und `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; sie nennt die Spec-Folge als Folge-Slice oder eigenen Lauf.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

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
Version-Bump des Lastenhefts ist mit dieser Freigabe als eigene Änderung freigegeben; der Kopf trägt 0.97.0.
Die Reihenfolge der Merges ist entschieden (Koordinator, 2026-12-03): Dieser Slice kommt zuerst als 0.97.0 in den
Hauptzweig; `slice-129`, dessen Kopf ebenfalls 0.97.0 trägt, wird danach auf die nächste Version neu gebumpt (§6).

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): O-2 wählt Option 2 und zieht einen Zähler samt Schwellen nach sich — dann trennt
  ein eigener Slice diese Folge ab.
- `in-progress` → `open` (blockiert): Der Operator nimmt einen der drei Punkte zurück oder das Lastenheft wird
  abgenommen, bevor der Slice endet — danach gilt allein ein Change Request mit Version-Bump.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make docs-check` und `make gates` sind grün, die Closure-Notiz steht.

## 6. Risiken und offene Punkte

- Das Lastenheft wird zwischen Plan und Start abgenommen: Dann ist die Änderung ein Change Request statt einer
  Draft-Änderung — **Ausgang:** entfallen: Das Lastenheft blieb bis zur Closure `Draft` (Kopf 0.97.0,
  Status Draft); die Rückführung nach `open` in §4 wurde nicht gebraucht.
- O-2 Option 1 nimmt den Rest „verborgenes `endDate`“ hin: Austritte bleiben aus, ohne Fehler und ohne Bericht. —
  **Ausgang:** weiter offen; Träger `THR-061` im Register mit `residualRisk` hoch, die Entscheidung des Security Owners
  trägt die Roadmap-Zeile `wave-008-release`.
- Der Zweig `slice-129` trägt im Kopf des Lastenhefts ebenfalls 0.97.0; beim Merge kollidieren Kopf und letzte
  Historienzeile. — **Ausgang:** entfallen mit Reihenfolge: Die Merge-Reihenfolge ist entschieden (Koordinator,
  2026-12-03): Dieser Slice kommt zuerst als 0.97.0 in den Hauptzweig, `slice-129` rebased danach auf die nächste
  Version und bumpt neu (Koordinator, w2). Der Konflikt, den `git merge-tree` heute zeigt, ist damit die Handlung von
  `slice-129` nach diesem Merge und kein offenes Risiko dieses Slice.
- Lesart-Fragen an den Operator aus Review und Zweitlesen
  (`docs/reviews/2026-12-03-slice-131-lastenheft-aenderungen-zu-den-quelleneigenschaften-von-successfactors.md`,
  `docs/reviews/2026-12-03-slice-131-lastenheft-zweitlesen.md`, Verifikation
  `docs/reviews/2026-12-03-slice-131-lastenheft-aenderungen-zu-den-quelleneigenschaften-von-successfactors-verifikation.md`);
  der Wortlaut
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
    steht; dazu der Rest aus dem Zweitlesen (L-2): Der Satz zur Zone steht in c) als kurze Zeile vor „Solange die
    Person …“ — beim nächsten Wortlaut von c) umbrechen, ohne den Text zu ändern.
  - `LF-131-4` (Nachzug der Spezifikation nach der Antwort, ohne Slice-Datei): `SPEC-358` Nr. 1 nennt eine Lesart, weil
    das Lastenheft keine Zone nenne, und stimmt nach 0.97.0 nicht mehr — **unabhängig von der Antwort zu `LF-131-1`
    bis `LF-131-3`**; der Nachzug nimmt diese Korrektur als erste mit; `SPEC-450` Nr. 2 i), `SPEC-507` Nr. 4,
    `SPEC-231`, `SF-E2E-018` und die Historie der Spezifikation tragen dieselbe Lesart; `SPEC-506` Nr. 9 und `THR-061`
    sind enger als das Lastenheft (nur `endDate`). Träger: Nachzug der Spezifikation nach der Antwort des Operators.

## 7. Closure-Notiz

- **Was hat funktioniert:** Die Freigabe des Operators (Option 1 je Punkt, im Wortlaut des Vorschlags) trug den
  Schnitt: Das Lastenheft änderte sich in einem eigenen Commit, getrennt von Plan und Closure, und die Decken-Regel
  hielt (keine ADR-, Slice-, `SPEC-`-Kennung im Lastenheft). Review, Zweitlesen durch einen zweiten Kontext und
  Verifikation fanden 0 HIGH und lasen den Wortlaut Zeichen für Zeichen gegen §1 ohne Abweichung. Was sie an Lesart
  fanden (F-1 bis F-4, M-1 bis M-3), ging als Frage an den Operator (`LF-131-1` bis `LF-131-4`); der freigegebene
  Wortlaut blieb unverändert. Das ist die Regel aus `slice-128` angewandt
  (`BEO-ALL/wortlaut-weicht-von-der-freigabe-ab`): Hier liegt keine Abweichung vor, also keine weitere Evidenz zu dieser
  Klasse.
- **Was ging anders als geplant:**
  - Die Commits des Slice liegen in vier Ständen, weil `main` dreimal weiterging. Gleiche Änderung (`git patch-id`
    je Gruppe identisch): Lastenheft-Commit 717df6e9 (Basis d3ab8afc) = 0261acca (Basis d31055a7) = 4527edb1 (Basis
    2506481a) = 43cdd098 (Basis 9934a9f9); §4-Commit eec028ae = 6364ba71 = 6909a283 = 27b064cb; Stand der Verifikation
    eaf6a233 = cef29bc8 = 114d3819. Der Review-Report nennt 717df6e9 und eec028ae und ordnet sie 0261acca und 6364ba71
    zu, das Zweitlesen nennt sie ohne Zuordnung, die Verifikation den Stand eaf6a233. Keiner der Hashes liegt auf dem
    Hauptzweig; maßgeblich sind der Vorgänger auf dem Hauptzweig, 9934a9f9, und die Dateien: `spec/lastenheft.md`
    (Lastenheft-Commit) und die Slice-Datei (§4-Commit). Der Inhalt der Reports ist davon nicht berührt; ein weiterer
    Rebase ändert die Hashes erneut, den Vorgänger-Anker und die Dateien nicht.
  - Verifikation V-1: §6 setzte die Versionskollision auf „entfallen“, bevor die Reihenfolge entschieden war, und §4
    sagte „der Koordinator legt die Nummer beim Merge fest“. Die Reihenfolge ist entschieden (§4, §6 sagen dasselbe).
  - Verifikation V-3: Die Aussage in `SPEC-358` Nr. 1 („das Lastenheft nennt keine Zone“) ist seit 0.97.0 falsch, von
    jeder Antwort zu `LF-131-1` bis `LF-131-3` unabhängig; `LF-131-4` bleibt ihr Träger, der Nachzug nimmt sie als
    erste Korrektur mit (Roadmap, Zeile `LF-131-4`).
  - Verifikation V-4 (Verdikt des Review-Reports bleibt wie geschrieben; die Bestätigung durch den Reviewer, dass der
    Implementer die Begründung ergänzte, liegt nicht vor; INFO ohne Träger) und V-5 (Zweitlesen L-2 in `LF-131-3`
    aufgenommen; L-3 Rest, die Stand-Angabe und der Satz „der Plan legt sie nicht fest“ in §1, berichtigt).
- **Steering-Loop-Eintrag (geschärfte Regel, benannte Spec-Lücke):** (1) Ein Risiko trägt „entfallen“ erst, wenn die
  Bedingung entschieden ist, von der es abhängt; vorher ist es „weiter offen“ mit dem Träger der Entscheidung
  (Verifikation V-1). (2) Entscheidet das Lastenheft eine Frage, die die Spezifikation als Lesart führt („das
  Lastenheft nennt keine …“), ist die Aussage der Spezifikation vom Tag der Änderung an falsch; sie hängt nicht an den
  offenen Lesart-Fragen und wird beim Nachzug zuerst korrigiert (Spec-Lücke `SPEC-358` Nr. 1, Träger `LF-131-4`).
  Träger im Register: `BEO-ALL/risikoausgang-vor-eintritt-der-bedingung` und
  `BEO-ALL/spec-aussage-ueberlebt-die-lastenheft-entscheidung` (je 1×, offen); eine Hard Rule entsteht erst mit dem 3×.
- **Beobachtungs-Register (`../observations/`):** Neu, je mit `evidence/slice-131.md`:
  `BEO-ALL/ersatzsatz-weiter-als-seine-begruendung` (F-1, M-1),
  `BEO-ALL/spec-aussage-ueberlebt-die-lastenheft-entscheidung` (F-4, V-3),
  `BEO-ALL/risikoausgang-vor-eintritt-der-bedingung` (V-1, M-4). Vorhandene Klassen zitiert, je mit weiterer Datei in
  `evidence/`: `BEO-ALL/zusage-ohne-prueffall` (F-3, M-2, M-3),
  `BEO-ALL/abschliessende-liste-unvollstaendig` (F-2, L-1) und
  `BEO-ALL/review-zitiert-stand-vor-dem-rebase` (V-2). `BEO-ALL/wortlaut-weicht-von-der-freigabe-ab` bekam keine Datei
  (siehe oben). Kein Zähler gesetzt.
- **Folge-Slices:** keine Datei. `LF-131-1` bis `LF-131-4` tragen den Operator (Drift-Log der Roadmap); mit seiner
  Antwort folgt ein Slice der Lastenheft-Änderung ab `slice-148`. Der Spezifikations-Nachzug (`LF-131-4`) hat ebenfalls
  keine Slice-Datei: Träger ist der Nachzug nach der Antwort des Operators.
- **Risiken aus §6:** (1) Abnahme des Lastenhefts zwischen Plan und Start: entfallen (blieb `Draft`). (2) Rest
  „verborgenes `endDate`“: weiter offen, Träger `THR-061` und die Zeile `wave-008-release` der Roadmap (Entscheidung des
  Security Owners vor dem Release-Gate). (3) Versionskollision mit `slice-129`: entfallen mit Reihenfolge (Koordinator
  entschied: `slice-131` zuerst als 0.97.0, `slice-129` bumpt danach neu). (4) Lesart-Fragen `LF-131-1` bis `LF-131-4`:
  weiter offen, Träger der Operator, Zeilen gleicher Kennung im Drift-Log der Roadmap, Trigger: seine Antwort.
- **Drei Paarungen:** Anker sind die Sätze von b), c) und e) in
  [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) des Lastenhefts 0.97.0;
  der Folge-Slice ist der Slice der Lastenheft-Änderung ab `slice-148` zu `LF-131-1` bis `LF-131-3`, der
  Spezifikations-Nachzug zu `LF-131-4` ohne Datei; das Register sind die sechs Klassen oben. Die Zeile der DoD bleibt
  offen: Die Paarungen trägt die nächste Welle-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke` liegt im Umfeld von O-1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
