# Slice slice-128: Lastenheft-Änderungen zu Ereignissen und Zustellung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) (`Proposed`; trägt die
Rückkehr, deren Ereignis Punkt C nennt),
[ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md) (`Proposed`;
trägt den erklärten Verbraucher von Punkt D),
[ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
(`Proposed`; hält den Rest der Form der Korrelationskennung von Punkt E hin).

**Berührte Spec-Stellen:** `SPEC-123` (Ereignis `MESSAGING_DELIVERY_RETURN`) · `SPEC-492` (Nr. 1, Nr. 7 und Nr. 8) ·
`SPEC-042` h) (Form der Korrelationskennung)

**Verantwortlich:** open-iam-w2 (Zweig slice-128)

**Autor:** Claude Code (Architect). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Das Lastenheft trägt die drei Festlegungen der Spezifikation zu Ereignissen und ihrer Zustellung, die es heute
nicht deckt: das Ereignis der Rückkehr zur Zustellung im Prozess in der Liste der Ereignisse der Installation (C), die
Ausnahme für den ausdrücklich erklärten Verbraucher neben einem Messaging-Adapter (D) und die Grenze der
Korrelationskennung festgelegter Form an den Zusagen zu Audit, Ereignissen und Löschen (E). Das ist eine Änderung des
Lastenhefts (Draft 0.93.0) und damit eine eigene, reviewte Änderung mit Version-Bump; die nächste Version trägt der Kopf
nach der Freigabe, hier steht keine Nummer (`harness/README.md` §Safety).

Befunde: `slice-019` §6 (Ereignis der Rückkehr, Review F-1) und `slice-020` §6 (Wortlaut zum angemeldeten Verbraucher,
Review F-2, Vorbehalt von
[ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md)) und
`slice-021` §6 (`T-2` der gezielten Prüfung zu `slice-012`); C und D lagen zuerst in `slice-127`.

**Liefer-Punkte (drei):**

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
   - D-c (zu D1 oder D2, gehört zur Klarstellung von
     [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)
     „eine gescheiterte oder abgebrochene Initialisierung ändert daran nichts“): Ein Absturz des Prozesses ist ein
     Abbruch, den das Framework nicht zurücknehmen kann. Die Spezifikation legt beim Restore das Merkmal des Brokers
     als ersten Schritt an und nimmt es bei Scheitern und Abbruch zurück (`SPEC-428` Nr. 3 d)). Wortlaut-Vorschlag:
     „Ein Absturz des Prozesses vor der Rücknahme lässt das beim Restore angelegte Merkmal bis zur Rückkehr bestehen.“
     Damit hängt die Hinnahme von „Absturz vor der Rücknahme“ am Lastenheft.
   Empfehlung: D1 und D-c; ohne sie ist `SPEC-492` Nr. 8 eine Festlegung über den Wortlaut hinaus, und der Absturz
   vor der Rücknahme steht neben der Zusage des Lastenhefts.
3. **E, Korrelationskennung festgelegter Form (`T-2`):** Die Grenze steht allein bei
   [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung):
   Dass eine Kennung der bei der Initialisierung festgelegten Form keine Personendaten trägt, auch in Ereignissen,
   Audit und Protokoll, ist nicht zugesagt, der Betreiber verantwortet es (`SPEC-042` h)). Unbedingt bleiben
   „Audit-Ereignisse tragen nur Kennungen, keine Klartext-Personendaten“
   ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e),
   [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)),
   „Kein Ereignis … trägt … Namen“
   ([LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), „Inhalt der Ereignisse“)
   und das Löschen nach
   [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
   Eine Kennung wie `max.mustermann:42` steht byte-gleich in Ereignis und Audit und bleibt nach dem Löschen; die
   Abnahme nach
   [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
   verneint, die nach
   [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)
   bejaht. Die Entscheidung, die Form festlegen zu können, ist getroffen; zu klären ist die Grenze an den
   eingeschränkten Zusagen. Optionen:
   - E-a (T-2a, empfohlen): Ausnahme an den drei Stellen. Wortlaut-Vorschlag an
     [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e)
     und der Vorgabe von
     [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten):
     „ausgenommen die Korrelationskennung, die der Aufrufer in einer bei der Initialisierung festgelegten anderen
     Form mitgibt
     ([LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung));
     sie steht in Ereignissen, Audit, Protokoll, Telemetrie (Span-Attribut `correlation_id`) und Fehlermeldungen auch
     nach dem Löschen“; dieselbe Ausnahme am Satz „Inhalt der
     Ereignisse“ von
     [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse);
     im Nachweis von
     [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
     dass der Scanner diese Kennung in Audit, Telemetrie und Fehlermeldungen nicht als Treffer wertet, und die
     schriftliche Bestätigung des Datenschutzbeauftragten des Auftraggebers vor der Abnahme schließt diese Ausnahme
     ein. Die Spezifikation bleibt (`SPEC-042` h), `THR-067` führt
     den Rest als „Nicht verhindert“).
   - E-b (T-2b): die Form auf UUIDs beschränken, sodass keine Grenze nötig ist. Das nimmt die Entscheidung zurück und
     zieht eine Änderung von
     [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)
     und der Spezifikation (`SPEC-042` h), `SPEC-494`, `SEC-90`) nach sich; sie gehört dem Operator. Rückfall: Wählt
     er E-b, folgt die Änderung der Spezifikation als eigener Lauf (Folge-Slice), nicht in diesem Slice.
   Empfehlung: E-a; ohne sie hängt die Abnahme an der Lesart zweier Sätze (die unbedingten Sätze gegen „nicht
   zugesagt, der Festlegende ist verantwortlich“ in
   [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Code — der Slice ändert Text des Lastenhefts; Code folgt in einem eigenen Slice, wenn die Entscheidung ihn verlangt.
- Die Entscheidungen
  [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) und
  [ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md) — beide
  stehen auf `Proposed` und bleiben unverändert; ihre Annahme entscheidet der Operator.
- Die Hinnahme des Rests der Form der Korrelationskennung (Personendaten in einer Kennung der Form) — sie trägt
  [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md);
  sie bleibt unverändert, ihre Annahme entscheidet der Operator.
- Die Punkte zu führenden Quellen (Korrelationsmerkmal, Entknüpfen der eigenen Identität) — sie führt `slice-127`.
- Eine Änderung des Lastenheft-Umfangs über die drei Punkte hinaus — jede weitere Zusage braucht ihre eigene Freigabe
  des Operators.
- Die Folgen in Spezifikation und Anwenderdokumentation — die Spezifikation präzisiert das Lastenheft und greift ihm
  nicht vor; sie folgen nach der Änderung in eigenen Commits bzw. einem Folge-Slice.

## 2. Definition of Done

- [x] C: [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und das Glossar
      „Audit der Installation“ nennen das Ereignis der Rückkehr im Wortlaut der Freigabe.
- [x] D: [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) nennt den
      ausdrücklich erklärten Verbraucher als Ausnahme im Wortlaut der Freigabe (bei D2 steht keine Lastenheft-Änderung,
      die Entscheidung steht in der Review-Notiz).
- [x] E: [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e),
      [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
      (Vorgabe und Nachweis) und
      [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
      („Inhalt der Ereignisse“) nennen die Korrelationskennung festgelegter Form als Ausnahme im Wortlaut der Freigabe
      (bei E-b ändert
      [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)
      die Form, die Entscheidung steht in der Review-Notiz).
- [x] Der Lastenheft-Kopf trägt die nächste Version, die Historie eine Zeile mit Datum und Änderung (Version-Bump als
      eigene, reviewte Änderung); das Lastenheft nennt weder diesen Slice noch eine ADR noch die Spezifikation.
- [x] `make docs-check` und `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; sie nennt die Folge für `SPEC-492` Nr. 8 (unverändert bei D1,
      Spezifikations-Commit bei D2) und für `SPEC-042` h) (unverändert bei E-a, eigener Lauf bei E-b) als
      Folge-Slice oder „keine“.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), Glossar) | update | C: Ereignis der Rückkehr nennen |
| `spec/lastenheft.md` ([LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)) | update | D: Ausnahme für den ausdrücklich erklärten Verbraucher neben einem Messaging-Adapter |
| `spec/lastenheft.md` ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e)) | update | E: Ausnahme für die Korrelationskennung festgelegter Form |
| `spec/lastenheft.md` ([LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Vorgabe und Nachweis) | update | E: dieselbe Ausnahme, Scanner wertet die Kennung nicht als Treffer |
| `spec/lastenheft.md` ([LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), „Inhalt der Ereignisse“) | update | E: dieselbe Ausnahme |
| `spec/lastenheft.md` (Kopf, Historie) | update | Version-Bump und Historienzeile |
| `docs/reviews/<datum>-slice-128-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

Die Reihenfolge der Commits: Lastenheft-Änderung als eigener Commit (Kennungen
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), dann Closure-Notiz, dann der
reine `git mv` (`AGENTS.md` §3.3). Die Spezifikations-Folgen (bei D2 `SPEC-492` Nr. 8) liegen in einem Folge-Slice, den
die Closure benennt.

## 4. Trigger

**Start** (`open` → `next`): Der Operator hat C, D und E entschieden — beobachtbar als Entscheidung in einer
Review-Notiz oder in diesem §4 nachgetragen, mit der gewählten Option zu D und E — **und** der Version-Bump des
Lastenhefts ist als eigene, reviewte Änderung freigegeben. Ohne beides bleibt der Slice in `open/`.

**Entscheidung (Quelle: Operator, 2026-12-03, per NATS):** C: ja, im Wortlaut des Vorschlags. D: D1 und D-c, im
Wortlaut der Vorschläge; die Spezifikation bleibt. E: E-a, im Wortlaut des Vorschlags; die Spezifikation bleibt
(`SPEC-042` h)). Der Version-Bump des Lastenhefts (Draft 0.93.0 auf 0.94.0, Historienzeile mit Datum 2026-12-03) ist
als eigene Änderung freigegeben.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Entscheidung fällt auf D2 und zieht eine Änderung der Spezifikation nach sich —
  dann trennt ein eigener Slice diese Folge ab; das Lastenheft bleibt hier.
- `in-progress` → `open` (blockiert): Der Operator nimmt einen der drei Punkte zurück oder das Lastenheft wird
  abgenommen, bevor der Slice endet — danach gilt allein ein Change Request mit Version-Bump.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make docs-check` und `make gates` sind grün, die Closure-Notiz steht.

## 6. Risiken und offene Punkte

- Das Lastenheft wird zwischen Plan und Start abgenommen: Dann ist die Änderung ein Change Request statt einer
  Draft-Änderung — **Ausgang:** entfallen; das Lastenheft blieb Draft (Kopf 0.94.0), die Rückführung
  nach `open` war nicht nötig.
- Bis zur Freigabe von D1 ist `SPEC-492` Nr. 8 eine Festlegung der Spezifikation über den Wortlaut von
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) hinaus; `slice-020`
  schließt erst mit der Freigabe oder der Rücknahme (D2). — **Ausgang:** entfallen; D1 steht im freigegebenen Wortlaut
  in [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), `SPEC-492`
  Nr. 8 geht nicht mehr über das Lastenheft hinaus.
- Bis zur Freigabe von E-a hängt die Abnahme an der Lesart zweier Sätze des Lastenhefts und kann je nach Anforderung
  verschieden ausfallen; die Umsetzung verhält sich nach `SPEC-042` h) gleich. —
  **Ausgang:** entfallen für die Zusagen: E-a steht im
  freigegebenen Wortlaut in [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e),
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
  [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse); was an der Abnahme hängen
  bleibt (Orte des Nachweises, Kriterien), tragen die beiden folgenden Ausgänge.
- Wortlautfrage zu D-c: Der Satz in
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) steht im
  freigegebenen Wortlaut („Ein Absturz des Prozesses vor der Rücknahme lässt das beim Restore angelegte Merkmal bis zur
  Rückkehr bestehen.“), ohne Abweichung. Er ist ohne die Spezifikation schwer lesbar: „Restore“, „Merkmal“ und
  „Rücknahme“ haben im Lastenheft keine zweite Fundstelle, das Zeitfenster „vor der Rücknahme“ ist nicht bestimmt, und
  der Satz überlappt mit „Endet der Prozess … während dieses Abschlusses“. Der Review empfiehlt, den Wortlaut dem
  Operator als Frage vorzulegen. — **Ausgang:** weiter offen; Träger: Entscheidung des Operators (`LF-128-2`, Zeile im
  Drift-Log der Roadmap); Trigger: die Antwort des Operators; Folge: Slice der Lastenheft-Änderung ab `slice-148`, keine
  neue Slice-Datei.
- Abweichung vom Wortlaut des Vorschlags (E-a): Ein Zwischenstand nannte im Nachweis von
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) zusätzlich Ereignisse und
  Protokoll; der Text steht wieder im freigegebenen Wortlaut („Audit, Telemetrie und Fehlermeldungen“). Die Vorgabe
  nennt Ereignisse, Audit, Protokoll, Telemetrie und Fehlermeldungen, der Nachweis nur drei davon. — **Ausgang:** weiter
  offen; Träger: Entscheidung des Operators (Angleichung des Nachweises, `LF-128-2`, Zeile im Drift-Log der Roadmap);
  Trigger: die Antwort des Operators; Folge: Slice der Lastenheft-Änderung ab `slice-148`, keine neue Slice-Datei.
- Akzeptanzkriterien fehlen zu den neuen Sätzen von
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (erklärter
  Verbraucher: Happy und Negative; Absturz während der Initialisierung: Boundary), zum Ereignis der Rückkehr in
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und zur Ausnahme der
  Korrelationskennung (Negativfall „Inhalt der Ereignisse“ in
  [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und die Scanner-Kriterien
  nach [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)) (Review M-2 und LOW-2,
  Zweitlesen M3, Verifikation LOW-1). Der Slice schließt Kriterien aus (§1). — **Ausgang:** weiter offen; Träger:
  Entscheidung des Operators zu Boundary- und Negative-Kriterien (`LF-128-1`, Zeile im Drift-Log der Roadmap); Trigger:
  die Antwort des Operators; Folge: Slice der Lastenheft-Änderung ab `slice-148`, keine neue Slice-Datei.

## 7. Closure-Notiz

- **Was hat funktioniert:** Die Entscheidung des Operators (C, D1 und D-c, E-a, Bump 0.94.0) trug den Schnitt: Das
  Lastenheft änderte sich in eigenen Commits, getrennt von Plan und Closure, und die Decken-Regel hielt (keine ADR-,
  Slice-, `SPEC-`-Kennung im Lastenheft; Review, Nachtrag und Verifikation fanden 0 HIGH). Review, Zweitlesen durch
  einen zweiten Kontext, Nachtrag und Verifikation fanden zusammen, was ein Leser allein nicht fand: die Lücke der
  Kriterien und die Lesbarkeit des Absturz-Satzes.
- **Was ging anders als geplant:**
  - Der Rebase auf `main` änderte die Hashes; Review und Zweitlesen prüften `7938e07a`, das Nachtrags-Review `1b22fc54`.
    Die Verifikation (MEDIUM-3) stellte fest, dass das Häkchen „Review durchgeführt“ einem Vorstand galt. Der letzte
    Lastenheft-Commit (`fb6e3d51`) liegt nach dem Nachtrags-Review und steht in keinem der vier Reports; er stellt den
    freigegebenen Wortlaut wieder her, ein Review nach der Wortlaut-Änderung fehlt.
  - Die Nacharbeit aus Review und Verifikation führte eigenen Wortlaut ein: D-c wurde „selbsttragend“ umformuliert,
    der Nachweis von [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) nannte
    zusätzlich Ereignisse und Protokoll. Beides weicht von der Freigabe ab und ist zurückgenommen; die Fragen gehen als
    `LF-128-1` und `LF-128-2` an den Operator (§6).
  - Das Zweitlesen und die Verifikation ergaben drei Wortlautfragen (Orte des Nachweises, Lesbarkeit des Absturz-Satzes,
    Kriterien), die ohne den Operator nicht schließen; der Slice endet mit ihnen als „weiter offen“.
- **Steering-Loop-Eintrag (geschärfte Regel):** (1) Nach jeder Änderung des Wortlauts am Lastenheft liest ein Review
  den neuen Stand neu — ein Report gilt für den Stand, den er nennt, nicht für den Zweig danach. (2) Ein Wortlaut,
  den der Operator freigegeben hat, wird nie ohne Freigabe geändert; was der Lauf für lesbarer oder vollständiger hält,
  geht als Lesart-Frage an den Operator, der Text bleibt im freigegebenen Wortlaut. Träger: das Register
  (`BEO-ALL/wortlaut-weicht-von-der-freigabe-ab`, 1×, offen) und `BEO-ALL/review-zitiert-stand-vor-dem-rebase`
  (verkörpert im Reviewer-Skill, 4× mit diesem Slice); eine Hard Rule in `AGENTS.md` entsteht erst mit dem 3× des
  neuen Eintrags.
- **Beobachtungs-Register (`../observations/`):** Neu: `BEO-ALL/wortlaut-weicht-von-der-freigabe-ab` (Beleg
  `evidence/slice-128.md`). Vorhandene Klassen zitiert, je mit weiterer Datei in `evidence/`:
  `BEO-ALL/zusage-ohne-prueffall` (Kriterien zu den neuen Sätzen, `LF-128-1`) und
  `BEO-ALL/review-zitiert-stand-vor-dem-rebase` (Reports zu Ständen vor dem Rebase). Kein Zähler gesetzt.
- **Folge-Slices:** keine Datei. `LF-128-1` und `LF-128-2` tragen den Operator; mit seiner Antwort folgt ein Slice der
  Lastenheft-Änderung ab `slice-148`. Für `SPEC-492` Nr. 8 (D1) und `SPEC-042` h) (E-a) folgt kein
  Spezifikations-Commit: beide bleiben unverändert (Verifikation INFO-3).
- **Paarungen (Anker · Folge-Slice · Register):** Anker sind die Sätze des Lastenhefts 0.94.0
  ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)); der Folge-Slice ist der
  Slice der Lastenheft-Änderung ab `slice-148` zu `LF-128-1` und `LF-128-2`; das Register sind die drei Klassen oben.
  Die Zeile der DoD bleibt offen: Die Paarungen trägt die nächste Welle-Closure.
- **Risiken aus §6:** Die ersten drei sind entfallen (Lastenheft blieb Draft; D1 und E-a im freigegebenen Wortlaut);
  die drei weiteren (Wortlautfrage zu D-c, Abweichung E-a, fehlende Kriterien) sind weiter offen mit Träger Operator
  (`LF-128-1`, `LF-128-2`, Zeilen im Drift-Log der Roadmap, Trigger: die Antwort des Operators).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
