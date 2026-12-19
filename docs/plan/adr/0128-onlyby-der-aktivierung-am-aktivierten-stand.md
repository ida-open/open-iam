# ADR-0128: `onlyBy` der Aktivierung am aktivierten Stand, Pflicht der Bedingung und vollständige Aufrufer

**Status:** Proposed

**Datum:** 2026-12-19

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0124](0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) ganz. Ihre Entscheidung gilt hier
fort: Bedingung am Bezug zur Prüfzeit, ein Vertrag je Art in den Modulen des Bezugs, eine Auswahl in `blf-api`.
Geändert sind die Verweisform von `ACTIVATION`, die nun den aktivierten Stand nennt (ADR-0124 Nr. 4 hielt die Kodierung
fest), und damit der Bezug der Bedingung bei einem Paket; dazu die Pflicht der Bedingung beim Start und die
vollständige Liste der Aufrufer der Auswahl.

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und „Boundary (Aktivierung eines
Regelpakets)“, „Boundary (eigene genehmigte Anfrage)“, „Boundary (Abbildung für alle)“,
[ADR-0046](0046-urheber-und-prozessbefehle.md), ADR-0124.

**Schärft:**
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 9 (Verweisform, b), e),
k) und l)),
[`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 4 und Nr. 11,
[`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 3 h) und j),
[`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 2,
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
Nr. 1 b),
[`SPEC-404`](../../../spec/specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen) Nr. 3,
[`ARC-086`](../../../spec/architecture.md#arc-086) und die Tabelle
[Verträge zwischen den Modulen](../../../spec/architecture.md#verträge-zwischen-den-modulen) der Sicht samt der
Aufzählung der Pflichtverträge darüber.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

ADR-0124 liest die Geltung eines `onlyBy` beim Bezug zur Prüfzeit, bei einem Paket an „Ersteller und Freigebender des
festgehaltenen Stands“ (Nr. 1), und hält die Kodierung gespeicherter `causes` (Nr. 4). Die Verweisform
`{ kind: ACTIVATION, packageId }` nennt aber keinen Stand. Die Spezifikation kann die Bedingung deshalb nur über jeden
Stand prüfen, dessen Aktivierung den Bezug gesetzt hat. Das wirkt in beide Richtungen: Werden Ersteller und Freigebender
eines Stands später als dieselbe Person zusammengeführt, verliert jeder Eintrag aus der Aktivierung eines anderen Stands
desselben Pakets seine Ausnahme, auch wenn dessen Unterzeichnende verschieden sind. Das verengt
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) „Boundary (Aktivierung eines Regelpakets)“,
die die Ausnahme an das Paket knüpft, dessen Aktivierung wirkt, und weicht von ADR-0124 Nr. 1 ab.

Bestand (gelesen am 2026-12-19): Kein Hauptquelltext setzt ein `onlyBy`; `OnlyBy.Activation` lesen allein
`ObjectProcessRelationCommands` und `AssignmentGate`, `CauseSetCodec` kodiert es. Es gibt also keinen gespeicherten
Eintrag mit der alten Verweisform.

Zwei weitere Punkte stehen über ADR-0124 hinaus offen. Erstens nennt ADR-0124 Nr. 3 als Aufrufer der Auswahl allein die
Prozessbefehle und die Zuweisungsschranke. Auslösende Urheber bestimmen aber auch die Prüfung der Rechteänderung
(`RightsChangeGuard`, SPEC-388 Nr. 1 b)), samt dem Zurückschreiben berechneter Werte, und die Prüfung der Konten und
Zuordnungen (`DerivedEffectGuard`, SPEC-404 Nr. 3); wählt einer davon selbst, entsteht derselbe Unterschied zwischen
den Pfaden, den ADR-0124 beheben sollte. Zweitens lässt ADR-0124 Nr. 2 eine fehlende Umsetzung `false` ergeben. Eine
Komposition, die das Modul eines Bezugs enthält, aber dessen Umsetzung nicht bindet, startet dann und nimmt jede
Ausnahme dieser Art, ohne dass jemand es bemerkt; die Boundaries zu Anfrage, Abbildung und Aktivierung fielen still aus.

## Entscheidung

Wir wählen **B — Stand in der Verweisform, Pflicht der Bedingung, alle Aufrufer über die Auswahl**:

1. Ob ein `onlyBy` gilt, liest die Prüfung beim Bezug, nicht am Eintrag, wie in ADR-0124 Nr. 1. Die Verweisform von
   `ACTIVATION` ist `{ kind: ACTIVATION, packageId, version }` mit der Version des aktivierten Stands. Die Bedingung
   gilt allein an diesem Stand: Ersteller und Freigebender seiner festgehaltenen Unterschriften und der Aktivierung
   (SPEC-041 c) und g) (2)) haben je eine Identität und sind nach dem Stand der Prüfung (SPEC-348 Nr. 5) nicht dieselbe
   Person. Eine Version identifiziert den Stand, weil zu einer je aktivierten Version kein anderer `digest` angenommen
   wird (SPEC-041 g) (3)), und nur ein aktivierter Stand setzt `ACTIVATION`. Ein Eintrag mit `ACTIVATION` ohne
   `version` gilt nicht (fail-closed); einen solchen Bestand gibt es nicht.
2. Ein Vertrag `OnlyByCondition` in `blf-api` beantwortet je Bezug, ob die Personen verschieden sind; ihn setzen
   `blf-catalog` (`ACTIVATION`), `open-iam-provisioning` (`TARGET_CHANGE`) und `open-iam-governance`
   (`OWN_ASSIGNMENT`) um. Ist eines dieser Module komponiert, ist seine Umsetzung Pflicht: Fehlt sie, scheitert die
   Initialisierung mit `PORT_NOT_CONFIGURED`. Ein Bezug, der im Mandanten nicht besteht oder dem eine Angabe der
   Bedingung fehlt, und eine Art, deren Modul nicht komponiert ist, ergeben `false`: Der Eintrag zählt. Ein Ausfall
   eines Speichers ist ein Ausfall der Transaktion.
3. Die Auswahl der auslösenden Urheber ist eine Funktion in `blf-api` über die Einträge, die Identität, den Weg der
   Prüfung und die Antworten des Vertrags. Sie wendet SPEC-402 Nr. 9 e) und g) an und je Weg die Ausnahmen f)
   (Zurückschreiben), h) (Entscheiden und Bestätigen: jeder Eintrag zählt) und j) (für eine Erlaubnis, die der Aufrufer
   mit Identität und Beziehung nennt). Sie rufen alle Stellen, die auslösende Urheber bestimmen, und keine wählt selbst
   oder wendet f), h) oder j) selbst an: der Anwendungsfall, der sie nach SPEC-348 Nr. 11
   für jede Regel bestimmt, die einen Handelnden ausschließt (darunter Prozessbefehle, Zuweisungsschranke, Anfrage der
   Verarbeitung, Zugriffsschranke, Abgleichsmerkmal, `MutationGuard`), `RightsChangeGuard` in jedem Weg nach
   SPEC-388 Nr. 1 b) und `DerivedEffectGuard` nach SPEC-404 Nr. 3.
4. Gespeicherte `causes` mit `OWN_ASSIGNMENT` und `TARGET_CHANGE` behalten ihre Kodierung; allein `ACTIVATION` erhält
   `version`.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — ADR-0124 behalten, Bedingung über jeden Stand, die Verengung per Change Request ins Lastenheft | kein Bau an der Kodierung | ändert eine Zusage des Lastenhefts zu Lasten der Unterzeichnenden eines Stands, dessen Personen verschieden sind; der Fall ist selten, aber nicht ausgeschlossen |
| **B — Stand in der Verweisform, Pflicht der Bedingung, alle Aufrufer über die Auswahl** | hält [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) wörtlich; ohne Bestand kostet die Kodierung ein Feld; eine fehlende Umsetzung zeigt sich beim Start statt im Betrieb; ein Ort für alle Pfade | ein Feld mehr im Codec und an der Aktivierung; eine Komposition mit dem Modul muss die Bedingung binden |
| C — `digest` statt `version` in der Verweisform | nennt den Inhalt selbst | länger, und die Version reicht nach SPEC-041 g) (3); ein Wechsel des Digest-Verfahrens änderte die Verweisform |
| D — den Stand aus den `causes` des `RulePackageLifecycle` suchen | keine Kodierungsänderung | der Eintrag nennt nicht, welche Aktivierung ihn gesetzt hat; die Suche liefert mehrere Stände und führt zurück zu A |

## Konsequenzen

- Positiv: Die Ausnahme aus einer Aktivierung hängt allein an dem Stand, der sie gesetzt hat. Eine Komposition ohne
  Umsetzung startet nicht, statt still jede Ausnahme zu verlieren. Alle Prüfungen wählen gleich.
- Negativ: Jede Prüfung mit `onlyBy` liest ihren Bezug. Eine Komposition, die `blf-catalog`, `open-iam-provisioning`
  oder `open-iam-governance` enthält, muss deren Bedingung binden.
- Folgepflicht nach Annahme: SPEC-402 Nr. 9 Verweisform, b) (Aktivierung setzt `version`), k) (2) allein am Stand und
  ohne die Lesart über jeden Stand, k) (4) mit der Pflicht beim Start und l) mit der Liste der Aufrufer; SPEC-348 Nr. 4
  (`ActorRecord.onlyBy`) und Nr. 11, SPEC-388 Nr. 1 b) und SPEC-404 Nr. 3 nennen die Auswahl; die Sicht nennt jeden
  Aufrufer in der Vertragszeile und `OnlyByCondition` unter den Pflichtverträgen. Danach der Bau: Codec, Aktivierung,
  drei Umsetzungen, Auswahl und ihre Aufrufer.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check | Vertrag und Auswahl liegen in `blf-api`; die bestehenden Importregeln (SPEC-061) halten, dass kein Kern-Modul ein IAM-Modul importiert | `make architecture-check` |
| Fälle je Aufrufer | eine Matrix Aufrufer (Prozessbefehl, Zuweisungsschranke, Anfrage der Verarbeitung, Zugriffsschranke, Abgleichsmerkmal, `MutationGuard`, `RightsChangeGuard` je Weg, `DerivedEffectGuard`) × Art × Personenstand mit denselben Erwartungen; rot unter einer eigenen Auswahl in einem Aufrufer. Je Weg der Ausnahmen ein Fall: Zurückschreiben mit `checked` nach f), rot unter „f) auch außerhalb des Zurückschreibens“; Entscheiden und Bestätigen mit jedem Eintrag nach h), rot unter „h) wählt aus“; Zugriff mit `exemptAt` nach j), rot unter „j) für eine nicht genannte Erlaubnis“ und unter „Aufrufer wendet f), h) oder j) selbst an“. Fall zu Nr. 1: Paket mit Stand 1 (A, B) und Stand 2 (C, D), C und D danach zusammengeführt; die Ausnahme aus Stand 1 gilt, die aus Stand 2 nicht; rot unter „Bedingung über jeden Stand“. Codec: `ACTIVATION` mit `version` hin und zurück, ohne `version` gilt nicht | `make test`, `make contract-test` |
| Fall der Initialisierung | Komposition mit `open-iam-governance` ohne gebundene `OnlyByCondition` scheitert mit `PORT_NOT_CONFIGURED`; rot unter „fehlende Umsetzung ergibt `false`“ | `make test` |

## Re-Evaluierungs-Trigger

Ein Change Request ändert die Ausnahmen zu den auslösenden Personen in
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); eine neue Art von `onlyBy` kommt in
SPEC-402 Nr. 9 hinzu; oder die Kennung eines Stands nach SPEC-041 g) (1) ändert ihre Form, sodass eine Version den
aktivierten Stand nicht mehr allein bestimmt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-19 | Proposed, nach dem Spec-Review der Sätze zu ADR-0124 (Befunde B-1, B-2, B-3, B-6) | slice-558 |
| 2026-12-19 | Proposed, nach der Nachschau: Nr. 3 an die Auswahl mit Weg angeglichen, Fitness Function mit jedem Aufrufer und den Wegen nach f), h) und j) | slice-558 |
