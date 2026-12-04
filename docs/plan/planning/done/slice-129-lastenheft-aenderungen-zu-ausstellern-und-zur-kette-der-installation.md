# Slice slice-129: Lastenheft-Änderungen zu Ausstellern und zur Kette der Installation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance).

**Berührte Spec-Stellen:** `SPEC-300` (Nr. 2 e), Nr. 3 f), Nr. 11) · `SPEC-301` (Nr. 4) · `SPEC-352` (Nr. 6) ·
`SPEC-123` · Bedrohungsregister (`THR-091`, `THR-092`) · `ARC-056` · `ARC-082` · `SPEC-203` (Nr. 1) ·
`PERF-GATE` (nach der Entscheidung zu Punkt 3)

**Verantwortlich:** open-iam-w2 (Zweig slice-129)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Das Lastenheft trägt die zwei Entscheidungen des Architects zu `slice-028`: wie die Erfassung einer
Abweisung am Aussteller zur abschließenden Ausnahmeliste passt (NS2-M-2) und wie die Kette der Installation gegen
unbegrenztes Wachstum durch Abweisungen gebremst wird (NS2-M-1 und seine Klasse); dazu die Entscheidung des Menschen
zur Obergrenze der Fehlerrate der Lastmessung (Träger-Punkt von
[slice-097](../open/slice-097-obergrenze-der-fehlerrate-der-lastmessung.md)). Alles ist eine Änderung des
Lastenhefts (Draft; Stand nach diesem Slice 0.100.0) und damit eine eigene, reviewte Änderung mit Version-Bump; die
Nummer je Änderung steht in der Historie des Lastenhefts (`harness/README.md` §Safety). Die Bedrohungen selbst stehen in
`slice-028` §3 mit dem Ausgang „offen, Träger dieser Slice“; sie sind kein Risiko dieses Slice.

**Liefer-Punkte (drei):**

1. **(a) NS2-M-2, Ausnahmeliste.**
   [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
   a) führt abschließend, welche Aufrufe eines Driving Ports ohne Mandantenkontext sind; `IssuerRejectionPort` steht
   nicht darunter, `SPEC-300` Nr. 3 f) führt ihn. Optionen:
   - 1: eine Klausel in der Ausnahmeliste: „die Erfassung einer Abweisung am Aussteller, die ohne Sicherheitskontext
     den Mandanten, soweit der Aufrufer einen nennt, als Eingabe nimmt“. Eine Zeile; Spezifikation und Sicht bleiben.
   - 2: den Port mit Sicherheitskontext. Der Kontext trüge einen unverifizierten Mandanten, den `SPEC-042`
     ausschließt; widerspricht dem Zweck der Abweisung.
   - 3: die Erfassung aus dem Driving Port nehmen. Der Adapter braucht eine zweite Schnittstelle, `ISO-09` ist nicht
     mehr der Vertragsfall eines Ports.
   Empfehlung (Architect, 2026-12-03): Option 1.
2. **(b) Wachstum der Kette der Installation.** Abweisungen am Aussteller und abgewiesene Aktionen der
   Mandantenverwaltung gegen nicht vorhandene Mandanten erzeugen je ein Ereignis in der einen Kette; sie wächst ohne
   Grenze, und am Kettenkopf stauen sich Initialisierung und Aufbewahrung. Jede Option, die ein Ereignis je Abweisung
   ersetzt, ändert [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
   (Negative, Aussteller eines anderen Mandanten: „Jede Abweisung am Aussteller steht im Audit der Installation“) und
   [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) samt Glossar
   (abgewiesene Aktionen der Mandantenverwaltung ohne vorhandenen Mandanten). Optionen:
   - 0: Hinnahme per ADR (Muster
     [ADR-0077](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md),
     [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
     ). Ändert nichts, begrenzt nichts; der Ausgang trägt nicht.
   - 1: Obergrenze je Aussteller und Zeitfenster: bis N Abweisungen einzeln, darüber ein Sammelereignis mit Anzahl
     und Zeitbereich, dazu ein Zähler als Metrik; dieselbe Regel für die Mandantenverwaltung, Schlüssel ist der
     Aussteller. Das begrenzt die Rate je Fenster, nicht die Summe über die Aufbewahrungsfrist: höchstens N+1 je
     Aussteller und Fenster, unabhängig vom Angreifer, mit N = 100 und einer Stunde rund 885.000 Ereignisse im Jahr je
     Aussteller; die Kette endet allein mit der Aufbewahrung. Verlust: Principal und Mandant oberhalb N, und der
     Nachweis eines echten Angreifers hinter dem Lärm der ersten N. Eine Obergrenze der Summe begrenzt nur die
     Aufbewahrung oder braucht einen Zusatz; welche, entscheidet der Operator. N und Fenster sind Konfigurationswerte
     der Spezifikation (Vorschlag: Fenster 1 Stunde, N = 100; die Werte setzt die Spec-Änderung nach der Freigabe).
   - 2: Zusammenfassung je Aussteller, Principal und Fenster: ein Ereignis mit Anzahl, erstem und letztem Zeitpunkt.
     Behält, wer es war; das Wachstum (Principals mal Fenster) bleibt beim Aussteller, die angefragten Mandanten
     gehen verloren.
   - 3: Zähler statt Ereignis für Abweisungen gegen nicht vorhandene Mandanten; Verlust: Nachweis des Versuchs in
     der Kette, ohne Manipulationserkennung; die Abweisung am Aussteller bliebe je Aufruf nur bis N je Fenster.
   Empfehlung (Architect, 2026-12-03): Option 1.
3. **Obergrenze der Fehlerrate der Lastmessung.**
   [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance)
   nennt weder eine Grenze noch schließt es sie aus: Fehler zählen mit ihrer Dauer in die Perzentile, die Fehlerrate
   steht nur im Ergebnisprotokoll, und das Gate besteht auch einen Lauf, in dem jede Anfrage schnell scheitert. Eine
   Grenze ist eine Zusage mehr; die Entscheidung trifft der Operator, Befund und Herkunft stehen in
   [slice-097](../open/slice-097-obergrenze-der-fehlerrate-der-lastmessung.md) §1 und §6. Optionen:
   - 1: keine Grenze. Keine Lastenheft-Änderung, der Punkt entfällt hier; eine ADR „akzeptiert“ mit
     Re-Evaluierungs-Trigger trägt die Hinnahme, die Spezifikation sagt es in `SPEC-203` Nr. 1, ein Pflichtfall belegt
     es (alles in `slice-097`). Preis: Das Gate besteht den Lauf, in dem jede Anfrage schnell scheitert.
   - 2: Grenze je Operationsart. Wortlaut-Vorschlag für
     [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance),
     Anforderung: „Die Fehlerrate je Operationsart liegt im Lastprofil der Messmethode unter 1 %; ab 1 % blockiert
     die Messung die Veröffentlichung.“ Gegenprobe des Gates: „Ein Lauf, in dem jede Anfrage schnell scheitert, lässt
     das Gate fehlschlagen.“ Preis: eine Zusage mehr; ein Versionskonflikt zählt als Fehler.
   - 3: Fehler aus den Perzentilen nehmen und getrennt bewerten. Widerspricht dem Satz „zählen mit ihrer Dauer in das
     Perzentil“ in
     [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance);
     ändert eine vorhandene Zusage statt eine zu ergänzen. Nicht empfohlen.
   Empfehlung (Architect, 2026-12-03): Option 2. **Die Zahl (Vorschlag 1 %) entscheidet der Operator**; sie steht
   hier als Vorschlag, nicht als Festlegung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Code — der Slice ändert Text des Lastenhefts; Code folgt in einem eigenen Slice, wenn die Entscheidung ihn verlangt.
- Die Spec-Änderung zum Wachstum (Register `THR-091`, `THR-092`, `SEC-112` bis `SEC-114`, `E2E-056`, eine ADR zur
  Obergrenze, Werte von N und Fenster) — die Spezifikation präzisiert das Lastenheft und greift ihm nicht vor; sie
  folgt **nach** der Freigabe in einem eigenen Lauf.
- Die Spec-Folge zur Fehlerrate (`SPEC-203` Nr. 1, Pflichtfall `PERF-GATE` bei Option 2 beziehungsweise der Satz bei
  Option 1) — die Spezifikation präzisiert das Lastenheft und greift ihm nicht vor; sie folgt **nach** dem Lastenheft
  im Lauf von [slice-097](../open/slice-097-obergrenze-der-fehlerrate-der-lastmessung.md).
- Lastenheft-Umfang über die drei Punkte hinaus — jede weitere Zusage braucht ihre eigene Freigabe des Operators.

## 2. Definition of Done

- [x] (a): Das Lastenheft trägt die vom Operator gewählte Option (Option 1 im Wortlaut der Freigabe).
- [x] (b): Das Lastenheft trägt die vom Operator gewählte Option (Option 1 im Wortlaut der Freigabe, mit der Änderung
      von [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
      [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
      f) samt Glossar); bei Option 0 steht keine Lastenheft-Änderung, die Entscheidung
      steht in der Review-Notiz.
- [x] (c): Das Lastenheft trägt die vom Operator gewählte Option (Option 2 im Wortlaut der Freigabe, mit der Zahl des
      Operators in
      [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance)
      Anforderung und Gegenprobe); bei Option 1 steht keine Lastenheft-Änderung, die Entscheidung steht in der
      Review-Notiz und in `slice-097`.
- [x] Der Lastenheft-Kopf trägt nach (c) die Version 0.100.0, die Historie je Änderung eine Zeile mit Datum und
      Änderung ((a) 0.98.0, (b) 0.99.0, (c) 0.100.0; Version-Bump je Änderung als eigene, reviewte Änderung); das
      Lastenheft nennt weder diesen Slice noch eine ADR noch die Spezifikation.
- [x] `make docs-check` und `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; sie nennt die Folge-Spec-Änderung zum Wachstum als Folge-Slice
      oder eigenen Lauf und stellt `slice-097` auf den Stand nach (c).
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` ([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a)) | update | (a): Klausel in der Ausnahmeliste |
| `spec/lastenheft.md` ([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) Negative, Aussteller eines anderen Mandanten) | update | (b), Option 1: „Jede Abweisung am Aussteller steht im Audit“ wird zu: je Aussteller und Zeitfenster bis zur festgelegten Zahl einzeln, darüber als Sammelereignis, Verweis auf [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) |
| `spec/lastenheft.md` ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), Glossar) | update | (b), Option 1: die Regel steht einmal in f) und gilt für Abweisungen am Aussteller und für abgewiesene Aktionen der Mandantenverwaltung ohne vorhandenen Mandanten; das Glossar nennt das Sammelereignis |
| `spec/lastenheft.md` ([LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance)) | update | (c), Option 2: Anforderung und Gegenprobe im Wortlaut der Freigabe |
| `spec/lastenheft.md` (Kopf, Historie) | update | ein Bump je Änderung: (a) 0.98.0, (b) 0.99.0, (c) 0.100.0, je mit Historienzeile |
| `docs/reviews/<datum>-slice-129-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

Die Reihenfolge der Commits: Lastenheft-Änderung als eigener Commit (Kennung
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)), dann Closure-Notiz,
dann der reine `git mv` (`AGENTS.md` §3.3). Die Spec-Änderung zum Wachstum folgt nach der Freigabe in einem eigenen
Lauf, den
[slice-175](../in-progress/slice-175-sammelereignis-und-zaehler-der-abweisungen-in-der-spezifikation.md) trägt.

**Zeichensetzung, kein Inhalt:** Die Änderung zu (a) formt die zwei Glieder der Ausnahmeliste vor der neuen Klausel um
(je ein „und“ weniger, Semikolon-Kette mit „; und“ vor dem letzten Glied), weil die Liste ein Glied mehr trägt. Die
Glieder sagen dasselbe wie vorher. Dieselbe Art trägt die Zeichensetzung im Glossar zu (b) (das zweite „und“ vor dem
letzten Glied entfällt): Sie ändert keinen Wortlaut der Freigabe und bekommt deshalb keine eigene Historienzeile und
keinen eigenen Bump; die Zeile zu 0.99.0 trägt die Änderung.

**Nummern:** Der Block, den `slice-028` für die Spec-Änderung zum Wachstum reserviert hat (`THR-090`, `THR-091`,
`SEC-111` bis `SEC-113`, ADR 0087), ist verschoben: `slice-030` hat `THR-090`, `SEC-111` und
[`ADR-0087`](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) vergeben. Die
Spec-Änderung zum Wachstum nimmt `THR-091` und `THR-092`, `SEC-112` bis `SEC-114`, `E2E-056` und eine
ADR, deren Nummer noch nicht vergeben ist (0088 trägt eine andere Entscheidung; der Lauf nimmt die nächste freie);
`slice-028` liegt in `done/` und bleibt unverändert.

## 4. Trigger

**Start** (`open` → `next`): Der Operator hat (a), (b) und (c) entschieden — beobachtbar als Entscheidung in einer
Review-Notiz oder in diesem §4 nachgetragen, mit der gewählten Option je Punkt (bei (c) mit der Zahl) —
**und** der Version-Bump des Lastenhefts (Stand nach diesem Slice 0.100.0) ist als
eigene, reviewte Änderung freigegeben. Ohne beides bleibt der Slice in `open/`.

**Stand:** Freigabe des Operators vom 2026-12-03 (NATS, „Freigabe von 126-129, 131“). (a) freigegeben
und umgesetzt (Option 1, Lastenheft 0.98.0 nach der Zusammenführung mit `origin/main`, das 0.97.0 trägt).
Entscheidung des Operators vom 2026-12-04 (NATS, „deine Empfehlungen“): (b) Option 1, N = 100 und Fenster 1 Stunde
als Konfigurationswerte der Spezifikation, keine Summen-Obergrenze; (c) Option 2 mit 1 %. Umgesetzt: (b) in
Lastenheft 0.99.0, (c) in 0.100.0, je Änderung ein eigener Commit mit eigenem Bump.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): (b) wählt Option 2 oder 3 und zieht eine Änderung weiterer Zusagen nach sich —
  dann trennt ein eigener Slice diese Folge ab.
- `in-progress` → `open` (blockiert): Der Operator nimmt einen der drei Punkte zurück oder das Lastenheft wird
  abgenommen, bevor der Slice endet — danach gilt allein ein Change Request mit Version-Bump.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make docs-check` und `make gates` sind grün, die Closure-Notiz steht.

## 6. Risiken und offene Punkte

- Das Lastenheft wird zwischen Plan und Start abgenommen: Dann ist die Änderung ein Change Request statt einer
  Draft-Änderung — **Ausgang:** entfallen: Das Lastenheft blieb `Draft` bis zur Closure (Kopf 0.100.0, Status Draft).
- Die Obergrenze verliert Principal und Mandant der Abweisungen oberhalb N, die
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) bisher je Aufruf
  zusagt. — **Ausgang:** entfallen: Der Operator nahm den Verlust mit der Entscheidung vom 2026-12-04 hin (Option 1,
  keine Summen-Obergrenze); die Hinnahme steht in der ADR, die `slice-175` schreibt.

- Die Obergrenze der Fehlerrate (c) ist eine Zusage über die Zielwerte von
  [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance)
  hinaus; die Zahl (1 %) hat der Operator am 2026-12-04 festgelegt. — **Ausgang:** entfallen mit Lastenheft 0.100.0;
  die Spec-Folge trägt [slice-097](../open/slice-097-obergrenze-der-fehlerrate-der-lastmessung.md).
- Die Nummern des Wachstums verschieben sich gegenüber `slice-028` (siehe §3, Nummern); der Lauf der Spec-Änderung
  prüft sie vor dem Vergeben gegen den Bestand. — **Ausgang:** weiter offen, Träger
  [slice-175](../in-progress/slice-175-sammelereignis-und-zaehler-der-abweisungen-in-der-spezifikation.md)
  (§6 dort); die
  Nummern vergibt erst dieser Lauf.

- Spec-Folge zu (b), Träger:
  [slice-175](../in-progress/slice-175-sammelereignis-und-zaehler-der-abweisungen-in-der-spezifikation.md) (Review F-1,
  Verifikation V-1). Die Stellen der Spezifikation, die je Abweisung ein Ereignis führen und dem Lastenheft oberhalb
  der festgelegten Zahl widersprechen: `ISO-09` (jede Abweisung am Aussteller ruft `IssuerRejectionPort.record` und
  steht
  im Audit der Installation), `SPEC-300` Nr. 2 e) (fügt `ISSUER_TENANT_REJECTED` an), `SPEC-123` Nr. 6 samt der
  abschließenden Liste der Ereignisarten (das Sammelereignis ist keine der genannten Arten), `SPEC-301` Nr. 4 (je
  abgewiesene Aktion ein Ereignis), `SPEC-222` und `SPEC-352` (`ISSUER_TENANT_REJECTED` als Ereignis der Kette). Dazu
  kommen die Werte N = 100 und Fenster 1 Stunde, das Sammelereignis, der Zähler und das Register (`THR-091`,
  `THR-092`, `SEC-112` bis `SEC-114`, `E2E-056`), eine ADR, und zwei Dokumente, die dasselbe zusagen
  (`docs/user/komposition.md` Zeilen 447 bis 449 und 531, `docs/user/mandanten-verwalten.md` Zeilen 21 und 22); die
  Erfassung des Sammelereignisses ohne Aufrufer gehört in der Spezifikation unter die Hintergrundarbeit des Kerns
  (Review INFO-3), die Gegenprobe der Fehlerrate an der Grenze trägt `slice-097` (INFO-1, INFO-2). — **Ausgang:**
  eingetreten: slice-175 (Träger angelegt, Start mit diesem Slice in `done/`); Lastenheft sticht, bis die Stellen
  nachgezogen sind.
- `SPEC-203` Nr. 1 führt die Fehlerrate noch ohne Zielwert und ohne Pflichtfall und widerspricht
  [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) 0.100.0 (Verifikation V-5). — **Ausgang:**
  eingetreten: slice-097 (Träger der Spec-Folge; sein Plan führt seit dieser Closure die Entscheidung Option 2 mit 1 %
  und Lastenheft 0.100.0 in §4 und §6).
- Lesart-Frage `LF-129-1` an den Operator: Ob die Zahl der Einzelereignisse für die Abweisungen am Aussteller und die
  abgewiesenen Aktionen der Mandantenverwaltung gemeinsam gilt (N insgesamt je Aussteller und Fenster) oder je Weg (bis
  2N, zwei Zähler); im ersten Fall mischt die Anzahl des Sammelereignisses zwei Arten; ob der Zähler alle Abweisungen
  zählt, und was der Aussteller einer Aktion der Mandantenverwaltung ist, wenn der Aufrufer keinen nennt (Zweitlesen
  F-3, F-5). Der Wortlaut bleibt unverändert. **Ausgang:** weiter offen; Träger: Entscheidung des Operators; Trigger:
  Antwort des Operators.
- Lesart-Frage `LF-129-2` an den Operator: Wann das Sammelereignis entsteht (am Ende des Fensters, bei der nächsten
  Abweisung, beim Schließen), was gilt, wenn es nicht schreibbar ist
  ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n) greift oberhalb der Zahl
  nicht), ob ein Akzeptanzkriterium mit mehr als der festgelegten Zahl und mit dem Zähler zur Zusage gehört, und ob der
  Zähler jede Abweisung zählt oder nur die oberhalb der Zahl. Der Wortlaut bleibt unverändert. **Ausgang:** weiter
  offen; Träger: Entscheidung des Operators; Trigger: Antwort des Operators.
- Lesart-Frage `LF-129-3` an den Operator: Der Satz in
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a), die Erfassung einer
  Abweisung am Aussteller „erfasst das Audit der Installation die Abweisung
  ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f))“, steht ohne Obergrenze
  neben der Negative und f) mit Obergrenze; ob er mit der Obergrenze von f) gilt (Verweis auf f)) oder je Abweisung ein
  Ereignis sagt. Ein neuer Satz entsteht nicht. **Ausgang:** weiter offen; Träger: Entscheidung des Operators; Trigger:
  Antwort des Operators (Review Zweitlesen F-1).
- Lesart-Frage `LF-129-4` an den Operator: Ob ein Akzeptanzfall zur Obergrenze (mehr als die festgelegte Zahl: letzte
  einzelne, erste im Sammelereignis, Anzahl und Zeitbereich, Zähler gleich der Zahl aller Abweisungen) und eine
  Messmethode des Zählers zur Zusage im Lastenheft gehören; sonst trägt ein Pflichtfall der Spezifikation. Ein Fall im
  Lastenheft ist eine Zusage mehr. **Ausgang:** weiter offen; Träger: Entscheidung des Operators; Trigger: Antwort des
  Operators (Zweitlesen F-2).
- Lesart-Frage `LF-129-5` an den Operator: Das Sammelereignis steht in der Aufzählung der Ereignisse der Installation in
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) nicht, nur im Glossar; und
  es fasst Abweisungen je Aussteller zusammen, die mehrere Mandanten nennen können, während f) sagt, jedes
  Audit-Ereignis gehöre genau einem Mandanten. Ob das Sammelereignis ein Ereignis der Installation ist. **Ausgang:**
  weiter offen; Träger: Entscheidung des Operators; Trigger: Antwort des Operators (Zweitlesen F-6).

## 7. Closure-Notiz

- **Was hat funktioniert:** Die Freigabe des Operators (Option 1 zu (a) und (b), Option 2 mit 1 % zu (c)) trug den
  Schnitt: Das Lastenheft änderte sich in drei Commits mit je eigenem Bump (0.98.0, 0.99.0, 0.100.0), getrennt von Plan,
  Reports und Closure, und die Decken-Regel hielt (keine ADR-, Slice-, Spezifikations-Kennung im Lastenheft). Review,
  Zweitlesen durch einen zweiten Kontext und Verifikation fanden 0 HIGH; die Verifikation las den Wortlaut zu (a), (b)
  und (c) Zeichen für Zeichen gegen die Freigabe ohne Abweichung und fuhr `make docs-check-host` und `make gates` selbst
  (je Exit 0). Was die Leser an Lesart fanden, ging als Frage an den Operator (`LF-129-1` bis `LF-129-5`); der
  freigegebene Wortlaut blieb unverändert. Der Bericht `2026-12-03-slice-129` ist ein Zeitdokument des Teils (a) und
  bleibt, wie er ist.
- **Was ging anders als geplant:**
  - Die Spec-Folge zu (b) hatte zuerst keinen Träger als Datei: §6 nannte „ein Slice, den der Planner bei der Closure
    anlegt“ (Verifikation V-1). Der Träger ist jetzt
    [slice-175](../in-progress/slice-175-sammelereignis-und-zaehler-der-abweisungen-in-der-spezifikation.md)
    ; da `slice-174`
    vergeben war, beginnen die Slices der Lastenheft-Änderung zu den Lesart-Fragen ab `slice-176` (Drift-Log der Roadmap
    nachgezogen).
  - Die Liste der Folgestellen war zu kurz (V-2): Es fehlten `SPEC-222`, `SPEC-352`, die abschließende Liste der
    Ereignisarten in `SPEC-123` und zwei Dokumente unter `docs/user/`. Sie stehen in §6 und in `slice-175`.
  - V-3 (§4 mit gemischtem Datum im Stand) und V-4 (Umformung der Glieder in
    [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und Zeichensetzung
    im Glossar ohne eigene Historienzeile) sind in §4 und §3 benannt; das Lastenheft ändert sich dafür nicht.
  - V-5: `SPEC-203` Nr. 1 widerspricht [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) 0.100.0; der
    Plan von [slice-097](../open/slice-097-obergrenze-der-fehlerrate-der-lastmessung.md) führt jetzt die Entscheidung
    (Option 2 mit 1 %) in §4 und §6.
- **Steering-Loop-Eintrag (geschärfte Regel, benannte Spec-Lücke):** (1) Ein Träger „ein Slice, den der Planner anlegt“
  ist kein Träger; die Plan-Änderung, die eine Spec-Folge benennt, legt die Datei im selben Lauf an (Verifikation V-1;
  Klasse `BEO-ALL/uebergebener-befund-ohne-traeger`, schon verkörpert). (2) Die Liste der Folgestellen einer Zusage
  entsteht aus der Suche nach ihren Begriffen und Kennungen über `spec/` und `docs/user/`, nicht aus dem, was der Review
  fand (V-2; neu `BEO-ALL/folgestelle-der-zusage-nicht-benannt`, 1×). (3) Benannte Spec-Lücke: Die Spezifikation
  widerspricht dem Lastenheft 0.99.0 und 0.100.0 an acht Stellen; Träger `slice-175` und `slice-097`. Eine Hard Rule
  entsteht erst mit dem 3×.
- **Beobachtungs-Register (`../observations/`):** Neu, mit `evidence/slice-129.md`:
  `BEO-ALL/folgestelle-der-zusage-nicht-benannt` (V-2). Vorhandene Klassen zitiert, je mit weiterer Datei in
  `evidence/`: `BEO-ALL/abschliessende-liste-unvollstaendig` (`SPEC-123`, `LF-129-5`; damit 4×, offen — die
  Welle-Closure liest sie), `BEO-ALL/spec-aussage-ueberlebt-die-lastenheft-entscheidung` (V-1, V-5; 2×),
  `BEO-ALL/zusage-ohne-prueffall` (`LF-129-4`) und `BEO-ALL/uebergebener-befund-ohne-traeger` (V-1). Keine Klasse für
  V-3 (ein Zustandsfeld mit gemischtem Datum, LOW, einmal). Kein Zähler gesetzt.
- **Folge-Slices:**
[slice-175](../in-progress/slice-175-sammelereignis-und-zaehler-der-abweisungen-in-der-spezifikation.md)
  (Spezifikation zum Sammelereignis, Zähler und zu den Werten, mit allen Stellen aus V-1 und V-2; Start mit diesem Slice
  in `done/`); die Spec-Folge zu (c) (`SPEC-203` Nr. 1 und Pflichtfall) trägt
  [slice-097](../open/slice-097-obergrenze-der-fehlerrate-der-lastmessung.md). `LF-129-1` bis `LF-129-5` tragen den
  Operator (Drift-Log der Roadmap); mit seiner Antwort folgt ein Slice der Lastenheft-Änderung ab `slice-176`.
- **Risiken aus §6:** (1) Abnahme des Lastenhefts zwischen Plan und Start: entfallen (blieb `Draft`). (2) Verlust
  oberhalb der Zahl: entfallen (vom Operator hingenommen). (3) Fehlerrate (c): entfallen mit 0.100.0. (4) Nummern des
  Wachstums: weiter offen, Träger `slice-175`. (5) Spec-Folge zu (b): eingetreten, `slice-175`. (6) `SPEC-203` Nr. 1:
  eingetreten, `slice-097`. (7) `LF-129-1` bis `LF-129-5`: weiter offen, Träger der Operator, Zeilen gleicher Kennung im
  Drift-Log der Roadmap, Trigger: seine Antwort.
- **Drei Paarungen:** Anker sind f) von
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und die Negative von
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) im Lastenheft 0.100.0
  sowie die Anforderung von [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance); die Folge-Slices sind
  `slice-175`, `slice-097` und der Slice ab `slice-176`; das Register sind die fünf Klassen oben. Die Zeile der DoD
  bleibt offen: Die Paarungen trägt die nächste Welle-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zugesagte-handlung-ohne-port` liegt im Umfeld von (a).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
