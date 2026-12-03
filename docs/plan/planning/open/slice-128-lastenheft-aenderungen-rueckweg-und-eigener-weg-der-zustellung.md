# Slice slice-128: Lastenheft-Änderungen zum Rückweg und zum eigenen Weg der Zustellung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) (`Proposed`; trägt die
Rückkehr, deren Ereignis Punkt C nennt),
[ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md) (`Proposed`;
trägt den erklärten Verbraucher von Punkt D).

**Berührte Spec-Stellen:** `SPEC-123` (Ereignis `MESSAGING_DELIVERY_RETURN`) · `SPEC-492` (Nr. 1, Nr. 7 und Nr. 8)

**Verantwortlich:** —

**Autor:** Claude Code (Architect). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Das Lastenheft trägt die zwei Festlegungen der Spezifikation zur Zustellung der Ereignisse, die es heute
nicht deckt: das Ereignis der Rückkehr zur Zustellung im Prozess in der Liste der Ereignisse der Installation (C) und
die Ausnahme für den ausdrücklich erklärten Verbraucher neben einem Messaging-Adapter (D). Beides ist eine Änderung des
Lastenhefts (Draft 0.93.0) und damit eine eigene, reviewte Änderung mit Version-Bump; die nächste Version trägt der
Kopf nach der Freigabe, hier steht keine Nummer (`harness/README.md` §Safety).

Befunde: `slice-019` §6 (Ereignis der Rückkehr, Review F-1) und `slice-020` §6 (Wortlaut zum angemeldeten Verbraucher,
Review F-2, Vorbehalt von
[ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md)); beide
Punkte lagen zuerst in `slice-127`.

**Liefer-Punkte (zwei):**

1. **C, `MESSAGING_DELIVERY_RETURN`:**
   [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) führt die Ereignisse der
   Installation abschließend, und das Glossar „Audit der Installation“ nennt dieselbe Liste; die Rückkehr zur
   Zustellung im Prozess (Betreiberhandlung nach der Spezifikation) steht in keiner von beiden. „Jedes Audit-Ereignis
   gehört genau einem Mandanten“ gilt für Installationsereignisse nach demselben Absatz nicht („das keinem Mandanten
   gehört“); der Wortlaut braucht dafür keine Änderung. Vorschlag: f) und das Glossar nennen „zur Rückkehr eines
   Messaging-Brokers zur Zustellung im Prozess“ neben der Abweichung der Dauerhaftigkeit
   ([LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) lässt die
   Rückkehr offen; die Spezifikation füllt sie).
2. **D, Verbraucher neben einem Messaging-Adapter:**
   [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) sagt: „Mit
   Messaging-Adapter gibt es diese Zustellung nicht; ein dennoch angemeldeter Verbraucher lässt die Initialisierung
   scheitern.“ Der Satz nennt keine Ausnahme; die Spezifikation lässt einen Verbraucher zu, den die Komposition bei der
   Initialisierung ausdrücklich erklärt, und stellt ihm über den Broker zu (`SPEC-492` Nr. 8); ohne Erklärung scheitert
   die Initialisierung wie bisher (`SPEC-492` Nr. 1). Nutzt die Installation einen Broker, stellt auch ein Prozess ohne
   Adapter nicht im Prozess zu (`SPEC-492` Nr. 7 b)); das bleibt. Optionen:
   - D1: den Satz um die Ausnahme ergänzen. Wortlaut-Vorschlag: „…; ausgenommen ist ein Verbraucher, den die Komposition
     bei der Initialisierung ausdrücklich erklärt: Er empfängt über den Messaging-Broker, ohne den Versand zu
     beeinflussen.“ Lastenheft-Änderung; die Spezifikation bleibt.
   - D2: die Ausnahme in der Spezifikation zurücknehmen — kein Lastenheft-Eingriff, aber ein Folge-Slice für die
     Spezifikation, und eine Anwendung neben dem Broker behielte keinen Weg.
   Empfehlung: D1; ohne sie ist `SPEC-492` Nr. 8 eine Festlegung über den Wortlaut hinaus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Code — der Slice ändert Text des Lastenhefts; Code folgt in einem eigenen Slice, wenn die Entscheidung ihn verlangt.
- Die Entscheidungen
  [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) und
  [ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md) — beide
  stehen auf `Proposed` und bleiben unverändert; ihre Annahme entscheidet der Operator.
- Die Punkte zu führenden Quellen (Korrelationsmerkmal, Entknüpfen der eigenen Identität) — sie führt `slice-127`.
- Eine Änderung des Lastenheft-Umfangs über die zwei Punkte hinaus — jede weitere Zusage braucht ihre eigene Freigabe
  des Operators.
- Die Folgen in Spezifikation und Anwenderdokumentation — die Spezifikation präzisiert das Lastenheft und greift ihm
  nicht vor; sie folgen nach der Änderung in eigenen Commits bzw. einem Folge-Slice.

## 2. Definition of Done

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
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag; sie nennt die Folge für `SPEC-492` Nr. 8 (unverändert bei D1,
      Spezifikations-Commit bei D2) als Folge-Slice oder „keine“.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), Glossar) | update | C: Ereignis der Rückkehr nennen |
| `spec/lastenheft.md` ([LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)) | update | D: Ausnahme für den ausdrücklich erklärten Verbraucher neben einem Messaging-Adapter |
| `spec/lastenheft.md` (Kopf, Historie) | update | Version-Bump und Historienzeile |
| `docs/reviews/<datum>-slice-128-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

Die Reihenfolge der Commits: Lastenheft-Änderung als eigener Commit (Kennungen
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)), dann Closure-Notiz,
dann der reine `git mv` (`AGENTS.md` §3.3). Die Spezifikations-Folgen (bei D2 `SPEC-492` Nr. 8) liegen in einem
Folge-Slice, den die Closure benennt.

## 4. Trigger

**Start** (`open` → `next`): Der Operator hat C und D entschieden — beobachtbar als Entscheidung in einer
Review-Notiz oder in diesem §4 nachgetragen, mit der gewählten Option zu D — **und** der Version-Bump des Lastenhefts
ist als eigene, reviewte Änderung freigegeben. Ohne beides bleibt der Slice in `open/`.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Entscheidung fällt auf D2 und zieht eine Änderung der Spezifikation nach sich —
  dann trennt ein eigener Slice diese Folge ab; das Lastenheft bleibt hier.
- `in-progress` → `open` (blockiert): Der Operator nimmt einen der beiden Punkte zurück oder das Lastenheft wird
  abgenommen, bevor der Slice endet — danach gilt allein ein Change Request mit Version-Bump.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make docs-check` und `make gates` sind grün, die Closure-Notiz steht.

## 6. Risiken und offene Punkte

- Das Lastenheft wird zwischen Plan und Start abgenommen: Dann ist die Änderung ein Change Request statt einer
  Draft-Änderung — **Ausgang:** bei Closure; die Rückführung nach `open` in §4 ist der Weg.
- Bis zur Freigabe von D1 ist `SPEC-492` Nr. 8 eine Festlegung der Spezifikation über den Wortlaut von
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) hinaus; `slice-020`
  schließt erst mit der Freigabe oder der Rücknahme (D2). — **Ausgang:** bei Closure.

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
