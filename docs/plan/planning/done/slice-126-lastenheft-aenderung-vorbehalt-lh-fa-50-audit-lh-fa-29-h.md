# Slice slice-126: Lastenheft-Änderung: Vorbehalt in LH-FA-50 und Audit bei mehr als 1000 References in LH-FA-29 h)

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (`Proposed`; trägt den Connector-Vertrag, auf dem
die Verweisfunktionen stehen).

**Berührte Spec-Stellen:**
[SPEC-137](../../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) (Nr. 11 g)) ·
[SPEC-239](../../../../spec/specification.md#spec-239--rückführung) (Nr. 2 b)) ·
[SPEC-501](../../../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen) (Nr. 7
d)) ·
`SPEC-503` (Abschnitt Defaults und Konstanten, `REFERENCE_REMOVAL_MAX_REFERENCES`)

**Verantwortlich:** open-iam-w2 (Zweig slice-126)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Das Lastenheft sagt an zwei Stellen, was die Spezifikation schon trägt oder tragen muss: Die Boundary-Zeile
„Entzug ohne Erlaubnis“ in [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) bekommt den
Vorbehalt für einen Wert, den das Ziel nicht ohne Nachfolger entfernt (N-L-2), und das Audit einer abgewiesenen
Verweisfunktion in [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) bekommt die
Grenze bei mehr References, als ein Audit-Ereignis trägt (N-L-3). Beides ist eine Änderung des Lastenhefts (Draft,
0.94.0 vor der Änderung) und damit eine eigene, reviewte Änderung mit Version-Bump (`harness/README.md` §Safety).

Befunde: N-L-2 und N-L-3 der Nachschau zu `slice-034`, festgehalten in
`docs/reviews/2026-12-02-slice-034-verifikation.md` V-4; übernommen von `slice-100` (DoD-Punkt zum Wortlaut von
`SPEC-501` Nr. 7 d) und der Boundary-Zeile zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)).

**Liefer-Punkte (drei):**

1. **N-L-2, [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell):** Die Boundary-Zeile „Entzug ohne
   Erlaubnis“ sagt „wirkt jeder Entzug im Ziel“ ohne Vorbehalt.
   [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (Entzüge, Ersetzen in einem Schritt, erst wenn
   die übrigen Entzüge ausgeführt sind), `SPEC-137` Nr. 11 g) und `SPEC-239` Nr. 2 b) tragen den Vorbehalt schon.
   Vorschlag (Architect, w1): ein Satz in [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell):
   „einen Wert, den das Ziel nicht ohne Nachfolger entfernt, ersetzt
   das System nach [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) erst, wenn die übrigen Entzüge
   ausgeführt sind“.
2. **N-L-3, [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h):** Das Audit einer
   abgewiesenen Verweisfunktion nennt, auf welche Einträge es sich bezieht.
   `SPEC-503` begrenzt Audit-Ereignisse auf 1000 Einträge, `SPEC-501` Nr. 7 d) weist Aufrufe mit mehr als 1000
   References ab und lässt `references` weg: Das Audit kann sie nicht tragen. Optionen:
   - (a) Vorbehalt im Lastenheft: „nennt ein abgewiesener Aufruf mehr als die festgelegte Zahl, nennt das Audit seine
     Einträge nicht“ — Empfehlung des Architects; deckt den Bestand der Spezifikation, kleinste Änderung des
     Lastenhefts.
   - (b) Das Audit führt die ersten 1000 und eine Zahl — hält die Zusage fast ganz, verlangt eine Änderung von
     `SPEC-501` Nr. 7 d) und ein größeres Ereignis.
   - (c) Ein Aufruf mit mehr References wird in Stapeln verarbeitet — ändert die Zusage „je Aufruf höchstens eine
     festgelegte Zahl“ und die Abweisung selbst; der weiteste Eingriff.

3. **[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g):**
   Der letzte Satz lässt eine Abfrage zu einem nicht lesbaren Objekt wie eine zu einem nicht vorhandenen Ziel
   verhalten, ohne Mandantengrenze;
   [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) verlangt bei einer Grenze oder einer
   nicht auswertbaren Policy eine eigene Fehlerkennung. Vorschlag (Architect, w1):
   Zusatz „ausgenommen die Fehlerkennung nach
   [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)“. Der Operator entscheidet.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung von `SPEC-501` Nr. 7 d) — bleibt bis zur Entscheidung unverändert; die Folge der Entscheidung gehört in
  einen späteren Spezifikations-Commit **nach** dem Lastenheft, weil die Spezifikation das Lastenheft präzisiert und
  nicht ihm vorgreift.
- Eine Änderung des Lastenheft-Umfangs über die drei Sätze hinaus — jede weitere Zusage braucht ihre eigene Freigabe
  des Operators.
- Eine Änderung einer `Accepted`-ADR — [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) steht auf
  `Proposed` und wird hier nicht berührt (`AGENTS.md` §3.5).
- Code — der Slice ändert Text des Lastenhefts; Code folgt allein, wenn die Entscheidung (b) oder (c) fällt, in einem
  eigenen Slice.

## 2. Definition of Done

- [x] N-L-2: Die Boundary-Zeile „Entzug ohne Erlaubnis“ in
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) trägt den Vorbehalt für einen Wert, den
      das Ziel nicht ohne Nachfolger entfernt, im Wortlaut der Freigabe; der neue Satz ist wörtlich
      [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) und widerspricht ihm nicht. Der Absatz, in
      dem er steht („kein neuer Wert wird geschrieben“, „wirkt jeder Entzug“), bleibt bis zur Antwort des Operators auf
      `LF-126-1` offen (§6).
- [x] N-L-3: [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) trägt die vom
      Operator gewählte Option (a), (b) oder (c) im Wortlaut der Freigabe.
- [x] [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g) trägt den Zusatz im Wortlaut der
      Freigabe, oder der Operator
      lehnt ihn ab und die Ablehnung steht in der Review-Notiz.
- [x] Der Lastenheft-Kopf trägt die nächste Version, die Historie eine Zeile mit Datum und Änderung (Version-Bump als
      eigene, reviewte Änderung); das Lastenheft nennt weder diesen Slice noch eine ADR noch die Spezifikation.
- [x] `make docs-check` und `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; sie nennt die Folge für `SPEC-501` Nr. 7 d) (unverändert bei (a),
      Spezifikations-Commit bei (b) oder (c)) als Folge-Slice oder „keine“.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), Boundary „Entzug ohne Erlaubnis“) | update | N-L-2: ein Satz mit dem Vorbehalt |
| `spec/lastenheft.md` ([LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h), Audit-Absatz) | update | N-L-3: Vorbehalt oder Zusage nach der Entscheidung |
| `spec/lastenheft.md` ([LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g)) | update | Zusatz zur Fehlerkennung der Policy |
| `spec/lastenheft.md` (Kopf, Historie) | update | Version-Bump und Historienzeile |
| `docs/reviews/<datum>-slice-126-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

Die Reihenfolge der Commits: Lastenheft-Änderung als eigener Commit (Kennungen
`[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)`,
`[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel)`), dann
Closure-Notiz, dann der reine `git mv` (`AGENTS.md` §3.3).

## 4. Trigger

**Start** (`open` → `next`): Der Operator gibt die Punkte frei — beobachtbar als Entscheidung in einer Review-Notiz
oder in diesem §4 nachgetragen, mit der gewählten Option zu N-L-3 — **und** der Version-Bump des Lastenhefts ist als
eigene, reviewte Änderung zugesagt. Ohne die Freigabe bleibt der Slice in `open/`.

**Entscheidung (Operator, 2026-12-03, per NATS, „Freigabe von 126-129, 131“):** N-L-2: ein Satz in
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) wie im Vorschlag. N-L-3: Option (a), der
Vorbehalt in [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) wie im Vorschlag,
nach Empfehlung des Architects. Der Version-Bump des Lastenhefts von 0.94.0 auf 0.95.0 ist als eigene Änderung
freigegeben. Liefer-Punkt 3,
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g): Zusatz wie im Vorschlag, durch die
Freigabe des Operators „126–129, 131“ vom 2026-12-03 (NATS) abgedeckt.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Entscheidung zu N-L-3 fällt auf (b) oder (c) und zieht eine Änderung von
  Spezifikation und Code nach sich — dann trennt ein eigener Slice diese Folge ab; das Lastenheft bleibt hier.
- `in-progress` → `open` (blockiert): Der Operator nimmt einen der beiden Punkte zurück oder das Lastenheft wird
  abgenommen, bevor der Slice endet — danach gilt allein ein Change Request mit Version-Bump.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make docs-check` und `make gates` sind grün, die Closure-Notiz steht.

## 6. Risiken und offene Punkte

- Das Lastenheft wird zwischen Plan und Start abgenommen: Dann ist die Änderung ein Change Request statt einer
  Draft-Änderung — **Ausgang:** bei Closure; die Rückführung nach `open` in §4 ist der Weg.
- Die Option (a) streicht eine Zusage von
  [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) für Aufrufe über der Grenze —
  **Ausgang:** bei Closure; der
  Operator entscheidet mit der Freigabe, die Entscheidung steht in der Review-Notiz.

- Lesart-Frage `LF-126-1` an den Operator: Die Boundary-Zeile „Entzug ohne Erlaubnis“ in
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) sagt „kein neuer Wert wird geschrieben“ und
  „wirkt jeder Entzug im Ziel“; der neue Satz lässt das System einen Wert ersetzen, also einen Nachfolger schreiben, und
  nach [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) bleibt der Wert bestehen, wenn ein anderer
  Entzug scheitert. Gemeint ist vermutlich „kein neues Recht“ wie in
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung); offen ist auch der Fall eines
  pseudonymisierten Attributs ohne Erlaubnis zur Rückführung, in dem es keinen Nachfolger gibt und
  `SPEC-137` Nr. 11 h) (3) den Entzug nach der Antwort des Ziels abweist. Der Wortlaut bleibt unverändert.
  **Ausgang:** weiter offen; Träger: Entscheidung des Operators; Trigger: Antwort des Operators; Folge:
  Lastenheft-Slice ab `slice-148`.
- Lesart-Frage `LF-126-2` an den Operator: Die Ausnahme „die Fehlerkennung nach
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)“ in
  [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g) steht gegen die Kriterien „Negative
  (Offenlegung)“ und „Negative (Mandant)“ (ohne Ausnahme), macht ein vorhandenes von einem nicht vorhandenen Objekt
  unterscheidbar (`THR-048`) und hat kein Kriterium; offen ist, ob sie auf Grenzen beschränkt ist, die unabhängig vom
  Ziel greifen. **Ausgang:** weiter offen; Träger: Entscheidung des Operators; Trigger: Antwort des Operators; Folge:
  Lastenheft-Slice ab `slice-148`.
- Lesart-Frage `LF-126-3` an den Operator: Zu
  [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) fehlt ein Kriterium für einen
  Aufruf über der festgelegten Zahl (Abweisung statt Abschneiden, Audit ohne die Einträge, Vorrang gegenüber „auch bei
  einem Aufruf ohne Berechtigung“); „die festgelegte Zahl“ nennt ihren Gegenstand nicht (Verweise), und „Einträge“ ist
  gegen „Verweise“ abzugrenzen. Ebenso fehlt ein Kriterium zum neuen Satz in
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Reihenfolge der Entzüge, Fall eines
  gescheiterten anderen Entzugs). **Ausgang:** weiter offen; Träger: Entscheidung des Operators; Trigger: Antwort des
  Operators; Folge: Lastenheft-Slice ab `slice-148`.

## 7. Closure-Notiz

- **Was hat funktioniert:** Die Freigabe des Operators (N-L-2 und N-L-3 wie im Vorschlag, Bump 0.94.0 auf 0.95.0)
  trug den Schnitt: Das Lastenheft änderte sich in eigenen Commits, getrennt von Plan und Closure, die drei Sätze
  stehen im Wortlaut der Vorschläge, und die Decken-Regel hielt (keine ADR-, Slice-, `SPEC-`-Kennung im Lastenheft;
  Review, Zweitlesen und Verifikation fanden 0 HIGH, `make gates` Exit 0). Review und Zweitlesen durch einen zweiten
  Kontext fanden, was der Implementer nicht sah: den Widerspruch des neuen Satzes zu „kein neuer Wert wird geschrieben“
  im selben Absatz und die fehlenden Kriterien.
- **Was ging anders als geplant:**
  - Der Rebase auf `main` änderte die Hashes: Review und Zweitlesen nennen `f5a4db32`, `3a913760`, `d486baca` und
    `fbc0068b`, auf dem Zweig liegen sie als `887976a4`, `49caca19`, `50d6dc28` und `e1418f02` (Verifikation LOW-1).
    Die Reports sind Protokolle und bleiben stehen; diese Zuordnung ersetzt die Anpassung.
  - Nacharbeit: Die Fehlerkennung der Policy in
    [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen)
    g) kam in einem eigenen Lastenheft-Commit (`49caca19`) hinzu, die Historie-Zeile nannte zunächst den Grundsatz
    statt der Ausnahme und wurde nachgezogen (`804c5901`); `LF-126-1` wurde erweitert, `LF-126-2` und `LF-126-3`
    kamen neu.
  - Die Entscheidung zu Liefer-Punkt 3 ([LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g))
    ruht auf der Sammelfreigabe „126–129, 131“ des Operators (NATS, 2026-12-03), nicht auf einer Entscheidung zum
    Zusatz selbst; §4 nennt Datum und Wortlaut, die Nachricht trägt keine Kennung im Repo (Verifikation LOW-2).
  - Die DoD-Zeile zu [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) war abgehakt, ohne dass der
    Absatz geklärt war (Verifikation MEDIUM-1); sie gilt jetzt für den Satz, der Absatz bleibt bei `LF-126-1` offen.
  - Die Ausgänge der Review-Findings F-1 bis F-3 sind Lesart-Fragen an den Operator, kein Slice in `open/`
    (Verifikation MEDIUM-2): Nach der Regel des Architects (w1) sind Lesart-Fragen zu bestehendem Lastenheft-Wortlaut
    keine Lieferslices; der Text bleibt im freigegebenen Wortlaut, bis der Operator antwortet.
- **Steering-Loop-Eintrag (geschärfte Regel):** (1) Eine Lesart-Frage zu bestehendem Lastenheft-Wortlaut, die der
  neue Satz aufwirft (Widerspruch im Absatz, fehlendes Kriterium), geht gleich beim Anlegen des Slice mit dem
  Vorschlag an den Operator, nicht erst nach Review und Zweitlesen; dann deckt die Freigabe den Satz **und** seine
  Lesart. (2) Die Freigabe des Operators steht mit Zeitpunkt und Wortlaut im Repo (§4 oder Review-Notiz), bei einer
  Sammelfreigabe nennt sie jeden Punkt einzeln; „der Operator entscheidet“ in §1 ohne eigene Antwort ist keine
  Entscheidung. Träger: `BEO-ALL/zusage-ohne-prueffall` (Kriterien zu den neuen Sätzen) und
  `BEO-ALL/review-zitiert-stand-vor-dem-rebase` (Stand vor dem Rebase, verkörpert im Reviewer-Skill); eine Hard Rule
  in `AGENTS.md` entsteht erst mit dem 3× eines Eintrags ohne Träger.
- **Beobachtungs-Register (`../observations/`):** Vorhandene Klassen zitiert, je mit weiterer Datei in `evidence/`:
  `BEO-ALL/zusage-ohne-prueffall` (Kriterien zu den neuen Sätzen, `LF-126-2`, `LF-126-3`) und
  `BEO-ALL/review-zitiert-stand-vor-dem-rebase` (Reports zu Ständen vor dem Rebase). Kein Zähler gesetzt.
- **Folge-Slices:** keine Datei; `LF-126-1`, `LF-126-2` und `LF-126-3` tragen den Operator. Mit seiner Antwort folgt
  ein Slice der Lastenheft-Änderung ab `slice-148`. `SPEC-501` Nr. 7 d) bleibt unverändert (Option (a)).
- **Paarungen (Anker · Folge-Slice · Register):** Anker sind die drei Sätze des Lastenhefts 0.95.0
  ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h),
  [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g)); der Folge-Slice ist der Slice der
  Lastenheft-Änderung ab `slice-148` zu den Lesart-Fragen; das Register sind die zwei Klassen oben. Die Zeile der DoD
  bleibt offen: Die Paarungen trägt die nächste Welle-Closure.
- **Risiken aus §6:** (1) Lastenheft zwischen Plan und Start abgenommen: entfallen, es blieb Draft. (2) Option (a)
  streicht eine Zusage: entfallen, der Operator hat sie freigegeben und die Spezifikation trägt sie (Verifikation
  INFO-3); die fehlenden Kriterien führt `LF-126-3`. (3) bis (5) `LF-126-1`, `LF-126-2`, `LF-126-3`: weiter offen,
  Träger der Operator, Trigger seine Antwort, je eine Zeile im Drift-Log der Roadmap.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.