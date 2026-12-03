# Slice slice-127: Lastenheft-Änderungen aus den Bedrohungs- und Rückweg-Slices

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[ADR-0078](../../adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) (`Proposed`; hält
die Freigabe der Quellenkonfiguration hin, nicht die Punkte dieses Slice).

**Berührte Spec-Stellen:** `SPEC-356` (Nr. 3 f)) · `SPEC-362` (Nr. 3) · `SPEC-348` (Nr. 8) · `SPEC-361` (Nr. 6) ·
`SPEC-123` (Ereignis `MESSAGING_DELIVERY_RETURN`) · `SPEC-492` (Nr. 1, Nr. 7 und Nr. 8) · `ARC-093`

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Das Lastenheft trägt die zwei Entscheidungen des Operators aus `slice-009` zu führenden Quellen: wann ein
Wechsel des Korrelationsmerkmals gelöschte Identitäten wieder anlegt (A, `THR-043`) und ob eine Person die eigene
Identität entknüpfen darf (B, `source.unlink`). Dazu kommen C (Ereignis der Rückkehr) und D (ausdrücklich erklärter
Verbraucher neben einem Messaging-Adapter). Alles ist eine Änderung des Lastenhefts (Draft 0.93.0) und damit eine
eigene, reviewte Änderung mit Version-Bump; die nächste Version trägt der Kopf nach der Freigabe, hier steht keine
Nummer (`harness/README.md` §Safety).

Befunde: H-4 des Reviews zu `slice-014` (Verifikation V-2), N-L-2 der Nachschau zu `slice-031`, Plan `slice-009` §3;
zu D der Plan `slice-020` §6 und der Vorbehalt von
[ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md).

**Liefer-Punkte (vier):**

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
3. **C, `MESSAGING_DELIVERY_RETURN`:**
   [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) führt die Ereignisse der
   Installation abschließend, und das Glossar „Audit der Installation“ nennt dieselbe Liste; die Rückkehr zur
   Zustellung im Prozess (Betreiberhandlung nach der Spezifikation) steht in keiner von beiden. „Jedes Audit-Ereignis
   gehört genau einem Mandanten“ gilt für Installationsereignisse nach demselben Absatz nicht („das keinem Mandanten
   gehört“); der Wortlaut braucht dafür keine Änderung. Vorschlag: f) und das Glossar nennen „zur Rückkehr eines
   Messaging-Brokers zur Zustellung im Prozess“ neben der Abweichung der Dauerhaftigkeit
   ([LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) lässt die
   Rückkehr offen; die Spezifikation füllt sie).
4. **D, Verbraucher neben einem Messaging-Adapter:**
   [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) sagt: „Mit
   Messaging-Adapter gibt es diese Zustellung nicht; ein dennoch angemeldeter Verbraucher lässt die Initialisierung
   scheitern.“ Der Satz nennt keine Ausnahme; die Spezifikation lässt einen Verbraucher zu, den die Komposition bei der
   Initialisierung ausdrücklich erklärt, und stellt ihm über den Broker zu (`SPEC-492` Nr. 8); ohne Erklärung scheitert
   die Initialisierung wie bisher (`SPEC-492` Nr. 1). Optionen:
   - D1: den Satz um die Ausnahme ergänzen. Wortlaut-Vorschlag: „…; ausgenommen ist ein Verbraucher, den die Komposition
     bei der Initialisierung ausdrücklich erklärt: Er empfängt über den Messaging-Broker, ohne den Versand zu
     beeinflussen.“ Lastenheft-Änderung; die Spezifikation bleibt.
   - D2: die Ausnahme in der Spezifikation zurücknehmen — kein Lastenheft-Eingriff, aber ein Folge-Slice für die
     Spezifikation, und eine Anwendung neben dem Broker behielte keinen Weg.
   Empfehlung: D1; ohne sie ist `SPEC-492` Nr. 8 eine Festlegung über den Wortlaut hinaus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Code — der Slice ändert Text des Lastenhefts; Code folgt in einem eigenen Slice, wenn die Entscheidung ihn verlangt.
- [ADR-0078](../../adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) — sie trägt die
  Hinnahme der Freigabe der Quellenkonfiguration (`THR-043`), nicht diese Punkte; sie bleibt unverändert und
  steht auf `Proposed`.
- Eine Änderung des Lastenheft-Umfangs über die vier Punkte hinaus — jede weitere Zusage braucht ihre eigene
  Freigabe des Operators.
- Die Folgen in Spezifikation, `SEC-43` und Anwenderdokumentation — die Spezifikation präzisiert das Lastenheft und
  greift ihm nicht vor; sie folgen nach der Änderung in eigenen Commits bzw. einem Folge-Slice.

## 2. Definition of Done

- [ ] A: Das Lastenheft trägt die vom Operator gewählte Option (A3 im Wortlaut der Freigabe; bei A1 allein
      steht keine Lastenheft-Änderung, die Entscheidung steht in der Review-Notiz).
- [ ] B: Das Lastenheft trägt die vom Operator gewählte Option (B1 im Wortlaut der Freigabe; bei B2 steht keine
      Lastenheft-Änderung, die Entscheidung steht in der Review-Notiz).
- [ ] C: [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und das Glossar
      „Audit der Installation“ nennen das Ereignis der Rückkehr im Wortlaut der Freigabe.
- [ ] D: [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) nennt den
      ausdrücklich erklärten Verbraucher als Ausnahme im Wortlaut der Freigabe (bei D2 steht keine Lastenheft-Änderung,
      die Entscheidung steht in der Review-Notiz).
- [ ] Der Lastenheft-Kopf trägt die nächste Version, die Historie eine Zeile mit Datum und Änderung (Version-Bump als
      eigene, reviewte Änderung); das Lastenheft nennt weder diesen Slice noch eine ADR noch die Spezifikation.
- [ ] `make docs-check` und `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag; sie nennt die Folge für `SPEC-356`, `SPEC-348` und `SEC-43` als
      Folge-Slice oder „keine“.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` ([LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i)) | update | A3: Begrenzung auf den Korrelationswert, den der Vermerk trifft |
| `spec/lastenheft.md` ([LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) j)) | update | B1: Negativ-Kriterium zum Entknüpfen der eigenen Identität |
| `spec/lastenheft.md` ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), Glossar) | update | C: Ereignis der Rückkehr nennen |
| `spec/lastenheft.md` ([LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)) | update | D: Ausnahme für den ausdrücklich erklärten Verbraucher neben einem Messaging-Adapter |
| `spec/lastenheft.md` (Kopf, Historie) | update | Version-Bump und Historienzeile |
| `docs/reviews/<datum>-slice-127-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

Die Reihenfolge der Commits: Lastenheft-Änderung als eigener Commit (Kennung
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)), dann
Closure-Notiz, dann der reine `git mv` (`AGENTS.md` §3.3). Die Spezifikations-Folgen (`SPEC-356` Nr. 3 f),
`SPEC-348` Nr. 8, `SEC-43`) liegen in einem Folge-Slice, den die Closure benennt.

## 4. Trigger

**Start** (`open` → `next`): Der Operator hat A, B, C und D entschieden — beobachtbar als Entscheidung in einer
Review-Notiz oder in diesem §4 nachgetragen, mit der gewählten Option je Punkt — **und** der Version-Bump des
Lastenhefts ist als eigene, reviewte Änderung freigegeben. Ohne beides bleibt der Slice in `open/`.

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
- Mit D trägt der Slice vier Liefer-Punkte; die Baseline nennt höchstens drei (`modul-05-planning-harness.md` §Ziel-
  Form: Slice). — **Ausgang:** weiter offen; Träger: w1 entscheidet über die Zerlegung; bis dahin bleibt D ein Punkt
  dieses Slice, und die Grenze ist überschritten.
- Die Bedrohungen selbst (`THR-043` Neuanlage, Entknüpfen der eigenen Identität) stehen in `slice-009` §3 mit dem
  Ausgang „offen, Träger dieser Slice“ und im Register; sie sind kein Risiko dieses Slice.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
