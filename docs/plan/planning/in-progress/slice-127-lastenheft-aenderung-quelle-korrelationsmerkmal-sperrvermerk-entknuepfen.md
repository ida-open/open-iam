# Slice slice-127: Lastenheft-Änderung: Korrelationsmerkmal bei Sperrvermerken, Entknüpfen der eigenen Identität

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[ADR-0078](../../adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) (`Proposed`; hält
die Freigabe der Quellenkonfiguration hin, nicht die zwei Punkte dieses Slice).

**Berührte Spec-Stellen:** `SPEC-356` (Nr. 3 f)) · `SPEC-362` (Nr. 3) · `SPEC-348` (Nr. 8) · `SPEC-361` (Nr. 6) ·
`ARC-093`

**Verantwortlich:** open-iam-w2 (Zweig slice-127)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Das Lastenheft trägt die zwei Entscheidungen des Operators aus `slice-009` zu führenden Quellen: wann ein
Wechsel des Korrelationsmerkmals gelöschte Identitäten wieder anlegt (A, `THR-043`) und ob eine Person die eigene
Identität entknüpfen darf (B, `source.unlink`). Beides ist eine Änderung des Lastenhefts (Draft 0.93.0) und damit
eine eigene, reviewte Änderung mit Version-Bump; die nächste Version trägt der Kopf nach der Freigabe, hier steht
keine Nummer (`harness/README.md` §Safety).

Befunde: H-4 des Reviews zu `slice-014` (Verifikation V-2), N-L-2 der Nachschau zu `slice-031`, Plan `slice-009` §3.

**Liefer-Punkte (zwei):**

1. **A, `THR-043`:**
   [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
   i) sagt „Kein Lauf legt sie neu an“, der Vermerk hält aber nur den Suchwert des alten Korrelationsmerkmals; eine
   Quelle mit anderem Merkmal erkennt die gelöschte Identität nicht und legt sie neu an (`SPEC-362` Nr. 3).
   `SPEC-356` Nr. 3 f) sperrt den Wechsel bei Verknüpfungen oder Sperren, nicht bei Sperrvermerken. Optionen:
   - A1: den Wechsel auch bei Sperrvermerken sperren — nur Spezifikation (`SPEC-356` Nr. 3 f)) und ein Pflichtfall in
     `SEC-43`; schließt den Wechsel derselben Quelle, ändert das Lastenheft nicht.
   - A2: der Vermerk trägt mehrere Suchwerte — Architektur-Wirkung (mehr Suchwerte gelöschter Personen, nie
     vollständig;
     [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), braucht eine ADR.
   - A3: [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) auf
     „deren Korrelationsmerkmal der Vermerk trifft“ begrenzen — Lastenheft-Änderung.
   Empfehlung: A1 und A3. Nur A3 ändert das Lastenheft; A1 folgt in einem Spezifikations-Commit **nach** ihm.
2. **B, `source.unlink`:** Wer die eigene Identität entknüpft, hält Austritt und Austrittsdatum der Quelle von ihr
   fern; das Lastenheft kennt keinen Selbstausschluss. Optionen:
   - B1: ein Negativ-Kriterium bei
     [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) j)
     („Entknüpfen einer Identität der eigenen Person wird abgewiesen“), dazu eine Zeile in `SPEC-348` Nr. 8 und ein
     Pflichtfall in `SEC-43`.
   - B2: hinnehmen, mit ADR und Betreiberpflicht (kein Lastenheft-Eingriff).
   Empfehlung: B1, weil das fällige Austrittsdatum schon gegen die eigene Person geschützt ist (`THR-039`).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Code — der Slice ändert Text des Lastenhefts; Code folgt in einem eigenen Slice, wenn die Entscheidung ihn verlangt.
- [ADR-0078](../../adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) — sie trägt die
  Hinnahme der Freigabe der Quellenkonfiguration (`THR-043`), nicht diese zwei Punkte; sie bleibt unverändert und
  steht auf `Proposed`.
- Eine Änderung des Lastenheft-Umfangs über die zwei Punkte hinaus — jede weitere Zusage braucht ihre eigene
  Freigabe des Operators.
- Die Folgen in Spezifikation, `SEC-43` und Anwenderdokumentation — die Spezifikation präzisiert das Lastenheft und
  greift ihm nicht vor; sie folgen nach der Änderung in eigenen Commits bzw. einem Folge-Slice.

## 2. Definition of Done

- [x] A: Das Lastenheft trägt die vom Operator gewählte Option (A3 im Wortlaut der Freigabe; bei A1 allein
      steht keine Lastenheft-Änderung, die Entscheidung steht in der Review-Notiz).
- [ ] B: Das Lastenheft trägt die vom Operator gewählte Option (B1 im Wortlaut der Freigabe; bei B2 steht keine
      Lastenheft-Änderung, die Entscheidung steht in der Review-Notiz). **Stand:** B1 umgesetzt; der Wortlaut weicht
      ab (Fließtext-Satz in j) mit Verweis, Kriterium mit Fehlerkennung und Auditierung): `LF-127-2`. Der Haken bleibt
      offen, bis der Operator die Abweichung bestätigt oder zurücknimmt.
- [x] Der Lastenheft-Kopf trägt die nächste Version, die Historie eine Zeile mit Datum und Änderung (Version-Bump als
      eigene, reviewte Änderung); das Lastenheft nennt weder diesen Slice noch eine ADR noch die Spezifikation.
- [x] `make docs-check` und `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review. Reports: Review, Zweitlesen und
      Verifikation unter `docs/reviews/` (`2026-12-03-slice-127{,-lastenheft-zweitlesen,-verifikation}.md`); die
      Zuordnung der Commits steht in §7.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; sie nennt die Folge für `SPEC-356`, `SPEC-348` und `SEC-43` als
      Folge-Slice oder „keine“ — beantwortet: keine Datei; `LF-127-4` (§6, §7).
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` ([LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i)) | update | A3: Begrenzung auf den Datensatz, dessen Korrelationsmerkmal der Vermerk trifft |
| `spec/lastenheft.md` ([LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) j)) | update | B1: Negativ-Kriterium zum Entknüpfen der eigenen Identität |
| `spec/lastenheft.md` (Kopf, Historie) | update | Version-Bump und Historienzeile |
| `docs/reviews/<datum>-slice-127-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

Die Reihenfolge der Commits: Lastenheft-Änderung als eigener Commit (Kennung
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)), dann
Closure-Notiz, dann der reine `git mv` (`AGENTS.md` §3.3). Die Spezifikations-Folgen (`SPEC-356` Nr. 3 f),
`SPEC-348` Nr. 8, `SEC-43`) liegen in einem Folge-Slice, den die Closure benennt.

## 4. Trigger

**Start** (`open` → `next`): Der Operator hat A und B entschieden — beobachtbar als Entscheidung in einer
Review-Notiz oder in diesem §4 nachgetragen, mit der gewählten Option je Punkt — **und** der Version-Bump des
Lastenhefts ist als eigene, reviewte Änderung freigegeben. Ohne beides bleibt der Slice in `open/`.

**Entscheidung** (Quelle: Operator, Freigabe „126–129, 131“ vom 2026-12-03, NATS): A: A1 und A3 — das Lastenheft
ändert allein A3, A1 folgt in der Spezifikation; B: B1. Der Version-Bump 0.95.0 auf 0.96.0 mit Datum 2026-12-03 ist
freigegeben.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Entscheidung fällt auf A2 und zieht eine ADR und Architektur-Wirkung nach
  sich — dann trennt ein eigener Slice diese Folge ab; das Lastenheft bleibt hier.
- `in-progress` → `open` (blockiert): Der Operator nimmt einen der beiden Punkte zurück oder das Lastenheft wird
  abgenommen, bevor der Slice endet — danach gilt allein ein Change Request mit Version-Bump.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make docs-check` und `make gates` sind grün, die Closure-Notiz steht.

## 6. Risiken und offene Punkte

- Das Lastenheft wird zwischen Plan und Start abgenommen: Dann ist die Änderung ein Change Request statt einer
  Draft-Änderung — **Ausgang:** bei Closure; die Rückführung nach `open` in §4 ist der Weg.
- Die Bedrohungen selbst (`THR-043` Neuanlage, Entknüpfen der eigenen Identität) stehen in `slice-009` §3 mit dem
  Ausgang „offen, Träger dieser Slice“ und im Register; sie sind kein Risiko dieses Slice.
- **Lesart-Frage `LF-127-1` an den Operator:** Das Glossar „Sperrvermerk“ sagt unbedingt, der Vermerk verhindere
  Neuanlage und Verknüpfung durch einen Lauf;
  [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
  i) sagt seit 0.96.0, er sperre allein Datensätze, deren Korrelationsmerkmal er trifft. Dazu fehlt ein Kriterium zur
  Begrenzung (ein Datensatz ohne Treffer wird nicht als gesperrt abgewiesen); der Vorschlag nennt keins. „Trifft“
  nennt dazu weder den Wert allein noch Merkmal und Wert (Zweitlesen L-1: zwei Quellen mit verschiedenem Merkmal und
  gleichem Wert).
  **Ausgang:** weiter offen; Träger: Entscheidung des Operators; Trigger: die Antwort des Operators, dann folgt ein
  Slice der Lastenheft-Änderung ab `slice-148`.
- **Lesart-Frage `LF-127-2` an den Operator:** Das Negativ-Kriterium zu
  [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) j) deckt nur den
  unmittelbaren Principal; [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)
  vergleicht über die Person, ein zweiter Principal derselben Person oder eine andere Person, die dieselbe Identität
  entknüpft, ist nicht benannt. Das Kriterium „Entknüpfen und Entfernen“ (Boundary) nennt den Handelnden nicht und
  verträgt sich mit j) nur durch Annahme (Zweitlesen L-2). Zwei Stellen weichen vom Vorschlag („Entknüpfen einer
  Identität der eigenen Person wird abgewiesen“) ab: der Satz im Fließtext von j) mit dem Verweis auf k) und im
  Kriterium die Zutaten „eindeutige Fehlerkennung“ und „auditiert“. **Ausgang:** weiter offen; Träger: Entscheidung des
  Operators; Trigger: die Antwort des Operators, dann folgt ein Slice der Lastenheft-Änderung ab `slice-148`.
- **Lesart-Frage `LF-127-3` an den Operator:** Das Entfernen einer Quelle beendet die eigene Verknüpfung ohne
  Selbstausschluss, und das Anlegen einer Quelle mit anderem Korrelationsmerkmal legt eine gelöschte Identität neu an;
  `THR-043` bleibt dazu „offen, Entscheidung des Operators“, ohne ADR und ohne Slice. **Ausgang:** weiter offen;
  Träger: Entscheidung des Operators; Trigger: die Antwort des Operators, dann folgt ein Slice der
  Lastenheft-Änderung ab `slice-148`.
- **Folge `LF-127-4`, Spezifikations-Nachzug (Ausgang der Spezifikations-Folge dieses Slice, keine Datei):** `SPEC-361`
  Nr. 6 (die Grenze zu `source.unlink` widerspricht B1), `SPEC-362` Nr. 4 a), `SPEC-348` Nr. 8 (Vergleichsstelle zum
  Entknüpfen), `SPEC-356` Nr. 3 f) (Sperrvermerke, A1), `SEC-43` (Pflichtfälle) und `THR-043` (Ausgang). **Ausgang:**
  weiter offen; Träger: Spezifikations-Nachzug nach der Antwort des Operators, keine Slice-Datei; Trigger: Entscheidung
  des Operators zu `LF-127-1` bis `LF-127-3`. Die Spezifikation widerspricht dem Lastenheft 0.96.0 bis dahin (`SPEC-361`
  Nr. 6 gegen j)); Vorrang hat das Lastenheft.

## 7. Closure-Notiz

- **Was hat funktioniert:** Die Entscheidung des Operators (A1 und A3, B1, Bump 0.96.0) trug den Schnitt: Das
  Lastenheft änderte sich in einem eigenen Commit, getrennt von Plan, Reviews und Closure, und die Decken-Regel hielt
  (keine ADR-, Slice-, Spezifikations-Kennung im Lastenheft). Review, Zweitlesen durch einen zweiten Kontext und
  Verifikation fanden 0 HIGH und zusammen, was ein Leser allein nicht fand: Glossar und Kriterium zur Begrenzung,
  den Personenvergleich beim Selbstausschluss, den Nebenweg über das Entfernen der Quelle. Die Verifikation fuhr
  `make gates` selbst (Exit 0) und prüfte die Rebase-Treue gegen den Inhalt.
- **Was ging anders als geplant:**
  - B1 ist mehr als das freigegebene Negativ-Kriterium: Der Fließtext-Satz in j) mit Verweis und im Kriterium die
    Zutaten „eindeutige Fehlerkennung“ und „auditiert“ stehen im Lastenheft, bevor der Operator sie kennt (Verifikation
    MEDIUM-1). Die Abweichung ist offen gelegt (`LF-127-2`); die DoD-Zeile B bleibt offen, bis er antwortet.
  - Der Rebase auf `origin/main` änderte die Hashes: Review und Zweitlesen nennen `a8d0bbcf` und `54ef0022`; der
    Zweig trägt heute `715def2b` (Lastenheft) und `dab2b682` (Entscheidung in §4, DoD). Zuordnung:
    `a8d0bbcf` → `715def2b`, `54ef0022` → `dab2b682`; die Differenz für `spec/lastenheft.md` und die Slice-Datei ist
    leer (Verifikation MEDIUM-3). Das Zweitlesen liegt schon auf `origin/main` und bleibt unverändert; für es gilt
    diese Zuordnung.
  - Der Plan lässt die Spezifikations-Folgen aus (Lastenheft sticht Spezifikation); A1 und B1 sind aber entschieden, und
    die Spezifikation widerspricht dem Lastenheft 0.96.0 (`SPEC-361` Nr. 6 gegen j)) (Verifikation MEDIUM-2; Zweitlesen
    L-3). Der Nachzug hängt als `LF-127-4` an den Antworten zu `LF-127-1` bis `LF-127-3`, ohne Slice-Datei:
    Lesart-Fragen sind keine Lieferslices.
  - Die zwei LOW-Befunde des Zweitlesens ohne Ausgang (L-1 „trifft“, L-2 Handelnder der Boundary) stehen jetzt in
    `LF-127-1` bzw. `LF-127-2`; Plan §3 sagt „Korrelationsmerkmal“ wie das Lastenheft.
- **Steering-Loop-Eintrag (geschärfte Regel):** (1) Weicht der Text einer Lastenheft-Änderung vom freigegebenen
  Wortlaut ab, bündelt der Implementer-Bericht die Abweichung schon als Lesart-Frage an den Operator, statt dass Review
  und Verifikation sie nacheinander finden; die DoD-Zeile „im Wortlaut der Freigabe“ trägt den Haken erst, wenn keine
  Abweichung offen ist. (2) Review und Zweitlesen starten auf dem gepushten Zweig-Stand **nach** dem Rebase und nennen
  den Vorgänger-Stand, wenn sie vorher laufen. Träger: `BEO-ALL/wortlaut-weicht-von-der-freigabe-ab` (2×, offen) und
  `BEO-ALL/review-zitiert-stand-vor-dem-rebase` (verkörpert im Reviewer-Skill); eine Hard Rule in `AGENTS.md`
  entsteht erst mit dem 3× des ersten Eintrags.
- **Beobachtungs-Register (`../observations/`):** Vorhandene Klassen zitiert, je mit einer weiteren Datei in
  `evidence/slice-127.md`: `BEO-ALL/wortlaut-weicht-von-der-freigabe-ab` (B1 über den Wortlaut hinaus),
  `BEO-ALL/zusage-ohne-prueffall` (Begrenzung ohne Gegenprobe, Selbstausschluss ohne Personenvergleich) und
  `BEO-ALL/review-zitiert-stand-vor-dem-rebase` (Reports zu Ständen vor dem Rebase). Kein Zähler gesetzt.
- **Folge-Slices:** keine Datei; `LF-127-4`. Für `SPEC-356` Nr. 3 f) (A1), `SPEC-361` Nr. 6, `SPEC-362` Nr. 4 a),
  `SPEC-348` Nr. 8, `SEC-43` und `THR-043` folgt der Spezifikations-Nachzug nach der Antwort des Operators zu
  `LF-127-1` bis `LF-127-3` (Träger: seine Antwort; Zeile im Drift-Log der Roadmap). Mit ihr folgt ein Slice der
  Lastenheft-Änderung ab `slice-148`.
- **Paarungen (Anker · Folge-Slice · Register):** Anker sind i) und j) von
  [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) im Lastenheft
  0.96.0; der Folge-Slice ist der Slice ab `slice-148` zu `LF-127-1` bis `LF-127-3` samt Spezifikations-Nachzug
  `LF-127-4`; das Register sind die drei Klassen oben. Die Zeile der DoD bleibt offen: Die Paarungen trägt die nächste
  Welle-Closure.
- **Risiken aus §6:** Das Lastenheft blieb Draft bis zur Closure: entfallen. `LF-127-1` bis `LF-127-3`: weiter offen,
  Träger der Operator, Zeilen im Drift-Log der Roadmap, Trigger: seine Antwort. `LF-127-4`: weiter offen, Träger der
  Spezifikations-Nachzug nach seiner Antwort (Roadmap-Zeile), keine Slice-Datei.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
