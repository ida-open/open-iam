# ADR-0124: Geltung von `onlyBy` aus dem Bezug zur Prüfzeit

**Status:** Superseded durch [ADR-0128](0128-onlyby-der-aktivierung-am-aktivierten-stand.md)

**Datum:** 2026-12-18

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und „Boundary (Aktivierung eines
Regelpakets)“, [ADR-0046](0046-urheber-und-prozessbefehle.md).

**Schärft:**
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 9,
[`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke),
[`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 2,
[`ARC-086`](../../../spec/architecture.md#arc-086) und die Tabelle
[Verträge zwischen den Modulen](../../../spec/architecture.md#verträge-zwischen-den-modulen) der Sicht.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Ein Eintrag in `actors` trägt wahlweise `onlyBy` mit Bezug auf eine Anfrage (`OWN_ASSIGNMENT`), ein Paket
(`ACTIVATION`) oder eine Zieländerung (`TARGET_CHANGE`) (SPEC-402 Nr. 9). Er gilt nach Nr. 9 e), „solange auch nach dem
Stand der Prüfung die zählenden Zustimmenden nicht dieselbe Person wie er bzw. Ersteller und Freigebender oder
Vorlegender und Freigebender nicht dieselbe Person sind“. Nach
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) gilt die Ausnahme bei einer Aktivierung,
„sofern zwei verschiedene Personen mit Identität es unterschrieben haben“; wer aktiviert, spielt für die Bedingung keine
Rolle.

Bestand (gelesen am 2026-12-18): `ActorRecord` trägt keine Rolle, `OnlyBy.Activation` allein das Paket. Der Handler der
Relationsbefehle vergleicht deshalb jedes Paar von Einträgen mit demselben Bezug, auch den Aktivierenden mit dem
Ersteller; ist der Aktivierende dieselbe Person wie der Ersteller, zählen alle Einträge, entgegen
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g). Die Zuweisungsschranke nimmt `ACTIVATION` und
`TARGET_CHANGE` ohne Personenbedingung aus und prüft bei `OWN_ASSIGNMENT` die zählenden Zustimmenden nicht. Zwei Pfade
wählen also verschieden. Kein Hauptquelltext setzt heute `onlyBy`.

Die Frage ist, woher eine Auswahl die Personen kennt, an die Nr. 9 e) die Ausnahme knüpft, und wie beide Pfade dieselbe
Auswahl lesen.

## Entscheidung

Wir wählen **B — Bedingung aus dem Bezug zur Prüfzeit, eine Auswahl in `blf-api`**:

1. Ob ein `onlyBy` gilt, liest die Prüfung beim Bezug, nicht am Eintrag: beim Paket Ersteller und Freigebender des
   festgehaltenen Stands (SPEC-041 c)), bei der Zieländerung Vorlegender und Freigebender (SPEC-408), bei der Anfrage
   der Antragsteller und die zählenden Zustimmenden (SPEC-310). Verglichen wird nach dem Stand der Prüfung
   (SPEC-348 Nr. 5). Die Person des Eintrags, der `onlyBy` trägt, geht nicht in die Bedingung ein; der Aktivierende
   ist damit gleichgültig.
2. Ein Vertrag in `blf-api` beantwortet je Bezug, ob die Personen verschieden sind. Ihn setzen die Module um, die den
   Bezug führen: `blf-catalog` für Pakete, `open-iam-provisioning` für Zieländerungen, `open-iam-governance` für
   Anfragen. Fehlt die Umsetzung für eine Art oder ist der Bezug nicht lesbar, gilt der `onlyBy` nicht
   (fail-closed: der Eintrag zählt).
3. Die Auswahl der auslösenden Einträge nach SPEC-402 Nr. 9 e) und g) ist eine Funktion in `blf-api` über die
   Einträge und die Antworten des Vertrags. `ObjectProcessRelationCommands` und `AssignmentGate` rufen beide sie;
   keiner wählt selbst.
4. Gespeicherte `causes` behalten ihre Kodierung. Eine Lesart für Ursachen ohne Rolle braucht es nicht, weil keine Rolle
   eingeführt wird.

Der Spec-Satz (SPEC-402 Nr. 9, neuer Buchstabe zum Vertrag) entsteht erst nach der Annahme durch den Operator.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Rolle als Feld an `ActorRecord` bzw. `OnlyBy` | Auswahl sieht die Rolle ohne Lesen | ändert die Kodierung gespeicherter `causes` und verlangt eine Lesart für den Altbestand; die Personenbedingung „nach dem Stand der Prüfung“ braucht trotzdem ein Lesen beim Bezug |
| **B — Bedingung aus dem Bezug zur Prüfzeit, eine Auswahl in `blf-api`** | hält [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) wörtlich, auch wenn Personen später zusammengeführt werden; keine Kodierungsänderung; ein Ort für beide Pfade | neuer Vertrag in `blf-api` mit drei Umsetzungen; ein Lesen je Bezug bei jeder Prüfung |
| C — Bedingung beim Setzen von `onlyBy` einfrieren und nicht neu prüfen | kein Lesen bei der Prüfung | widerspricht SPEC-402 Nr. 9 e) „auch nach dem Stand der Prüfung“; ein späteres Zusammenführen zweier Personen bliebe ohne Wirkung |
| D — nichts tun | kein Bau | der Bestand weist zugunsten des Erstellers ab, wenn er auch aktiviert hat, entgegen „Boundary (Aktivierung eines Regelpakets)“, und die Zuweisungsschranke nimmt ohne Personenbedingung aus |

## Konsequenzen

- Positiv: Beide Pfade wählen gleich; eine Wirkung zugunsten des Erstellers tritt ein, wenn Ersteller und Freigebender
  verschieden sind, gleich wer aktiviert hat.
- Negativ: Jede Prüfung mit `onlyBy` liest ihren Bezug. Ein Modul, das einen Bezug führt, muss zur Prüfung gebunden
  sein; sonst zählt der Eintrag.
- Folgepflicht nach Annahme: Spec-Satz zum Vertrag in SPEC-402 Nr. 9 und seine Zeile in der Tabelle „Verträge zwischen
  den Modulen“ der Sicht (deklariert in `blf-api`, umgesetzt von `blf-catalog`, `open-iam-provisioning` und
  `open-iam-governance`, aufgerufen von der Auswahl); danach der Bau beider Pfade.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check | Vertrag und Auswahl liegen in `blf-api`; die bestehenden Importregeln (SPEC-061) halten, dass kein Kern-Modul ein IAM-Modul importiert, sodass beide Pfade die Auswahl allein aus `blf-api` erreichen | `make architecture-check` |
| Fälle je Pfad | eine Matrix Pfad × Art × Personenstand × weitere Einträge, gegen beide Pfade mit denselben Erwartungen gefahren; rot unter Mutation „Rolle übergangen“ und unter einer abweichenden Auswahl in einem der Pfade. Dass kein Pfad eine eigene Auswahl führt, hält diese gemeinsame Matrix, nicht a-check: eine Importregel sieht eine nachgebaute Funktion nicht | `make test` |

## Re-Evaluierungs-Trigger

Ein Change Request ändert die Ausnahmen zu den auslösenden Personen in
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), oder eine neue Art von `onlyBy` kommt in
SPEC-402 Nr. 9 hinzu.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed | slice-558 |
| 2026-12-18 | Proposed, nach Spec-Review: Kante der Sicht in `Schärft:` und Folgepflicht, Fitness Function ohne Anspruch an a-check, den eine Importregel nicht trägt | slice-558 |
| 2026-12-19 | Accepted | Annahme durch den Operator |
| 2026-12-19 | Abgelöst durch ADR-0128 (Verweisform um die Version des Stands ergänzt, Pflicht der Bedingung, vollständige Aufrufer) | [ADR-0128](0128-onlyby-der-aktivierung-am-aktivierten-stand.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
