# Review-Report: SPEC-994 — Stände mit unbekannten Urhebern finden, lesen und zeigen

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-562-speicher.patch` (SHA-256 `47dc0df4…`) und `s-562-inhalt.patch` (`73dd76d0…`) auf `8274fd7c5`,
nach `s-787-ausgerechneter-wert.patch`; Bau in slice-562 und im Folge-Slice R
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- `s-562-planwortlaute.md` und das Planreview zu slice-562.
- SPEC-994, SPEC-402 Nr. 7, SPEC-441 Nr. 2 und Nr. 4 g), SPEC-386 Nr. 6, SPEC-457 Nr. 5 a), SPEC-348 Nr. 7, SPEC-365
  Nr. 4, SPEC-279, SPEC-388 Nr. 1.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m);
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md).
- Code auf `main`: `CandidateReads`, `ProcessStepEvaluation`, `JdbcStandCauses`, `PostgresUnitOfWork`.

**Nicht gefahren:** Tests, Datenbank, `make gates`; kein Wettlauf ist nachgestellt. Gefahren ist d-check auf dem Stand
mit allen drei Patches: 0 Befunde.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | SPEC-457 Nr. 5 a) sagt: Eine Urhebermenge, die ein Kandidat gelesen hat, verwendet der andere unverändert. Mit `usedVersion` hat dieselbe Position aber je Version eine andere Menge. Liest N zuerst, bekäme O die Menge ohne `unknown`, und der eigene alte Wert gäbe wieder eine Rolle. Der Code merkt die Menge heute je Stand, ohne Version. | SPEC-994 Nr. 7; SPEC-457 Nr. 5 a) | `s-562-speicher`, SPEC-441 Nr. 4 g) (7); `CandidateReads` · „causes.of“; `ProcessStepEvaluation` · „sets.getOrPut“ | ja, B9 in beiden Reihenfolgen | Gemerkte Menge ohne Version |
| F-2 | MEDIUM | `approve` hält den Rechtezähler nur geteilt, wie jeder Prozessschritt. Die Datenhaltung liest je Anweisung den neuesten Stand. Liest ein Schritt über einen Pfad einen alten Wert, und danach werden dessen Änderung und die Bestätigung festgeschrieben, liest er die Menge ohne `unknown`. `null` oder Kantenmengen ohne Version decken das nicht auf. Ebenso kann zwischen dem Bestimmen der Stände und ihrer Sperre ein neuer Stand entstehen, den niemand gesehen hat. | SPEC-402 Nr. 7 d); SPEC-994 Nr. 4 und Nr. 6 | SPEC-994 Nr. 6; `PostgresUnitOfWork` · „TRANSACTION_READ_COMMITTED“ | ja, Unit am Double mit Haltepunkt | Menge schrumpft während einer Lesung |
| F-3 | LOW | Fehlt der Träger, gilt stets `confirmedFrom` von `$id`. Für ein Attribut, das erst nach der Einrichtung hinzukam, ist die Ersatzmenge aber `OPERATION` ohne `unknown`. Eine ältere Version brächte dort nach der Bestätigung `unknown`, vorher nicht. | SPEC-402 Nr. 7 h) (1) | SPEC-441 Nr. 4 g) (7) | ja, B8 | Bestätigung verschärft |
| F-4 | LOW | „Wer den Wert verwendet, nennt dessen Objektversion“ passt nicht auf einen ausgerechneten Wert nach SPEC-457 Nr. 5 a): Er hat keine. | SPEC-457 Nr. 5 a) | SPEC-441 Nr. 4 g) (7) | ja, Unit | Fall ungenannt |
| F-5 | MEDIUM | Die neuen Zusagen zu `StandContentSource` haben in der Spezifikation keinen Fall: fremde Kennung, Ausfall, fehlende Quelle bei der Initialisierung, mehrere Quellen. Die Zellen stehen allein im Planwortlaut, die zur fremden Kennung fehlt auch dort. | SPEC-994 Nr. 11; [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | `s-562-inhalt`, SPEC-994 Nr. 3 a) bis c) | ja, am Text | Zusage ohne Prüfform |
| F-6 | MEDIUM | `identities` soll alle Betroffenen nach Nr. 5 b) nennen. Bei einer Schutzlage sind das alle Identitäten mit einem Wert des Attributs, bei einer Angebotslage alle Enden der Art: im Zweifel jede Identität des Mandanten. Außerdem ist offen, welche der beiden Quellen sie liefert; liefert keine, entfällt der Ausschluss. | SPEC-994 Nr. 5 b), `CNF-02` | `s-562-inhalt`, SPEC-994 Nr. 3 a) | ja, `CNF-02` | Zuständigkeit offen |
| F-7 | LOW | Die feste Ordnung gilt je Quelle. Antworten mehrere, hängt `previewDigest` von der Reihenfolge der Bindung ab, und zwei Instanzen können verschieden rechnen. | SPEC-994 Nr. 3 | `s-562-inhalt`, SPEC-994 Nr. 3 a) | ja, Unit | Reihenfolge nicht festgelegt |
| F-8 | LOW | b) nennt den Fall „kein Träger, kein Inhalt“ nur für Zuweisungslagen. An jeder nie verknüpften Identität der Einrichtung gilt er auch für die Verknüpfungslage. | SPEC-994 Nr. 1 | `s-562-inhalt`, SPEC-994 Nr. 3 b) | ja, am Text | Fall ungenannt |

## Wortlaut

### Für `s-562-speicher`

**F-1**, SPEC-457 Nr. 5 a), nach „auch wenn inzwischen jemand anderes sie geändert hat“ einfügen:

> ; die Urhebermenge einer Position gilt dabei je verwendeter Objektversion (SPEC-441 Nr. 4 g) (7)), und wer dieselbe
> Position in zwei Versionen liest, vereinigt beide Mengen

**F-3**, SPEC-441 Nr. 4 g) (7), „fehlt der Träger, gilt mit der Ersatzmenge auch `confirmedFrom` des Trägers von `$id`“
ersetzen:

> fehlt der Träger und ist seine Ersatzmenge die von `$id` (SPEC-402 Nr. 7 h) (1)), gilt auch `confirmedFrom` des
> Trägers von `$id`

**F-4**, ebenda, nach „nennt dessen Objektversion“ einfügen:

> , bei einem Kandidaten die aus `positionVersions`, sonst `inputObjectVersion`, auch für einen ausgerechneten Wert
> (SPEC-457 Nr. 5 a))

**Planwortlaut slice-562**, B9: beide Reihenfolgen der Kandidaten und ein Pfad, der auf das auslösende Objekt
zurückführt; rote Mutation „Menge je Stand ohne Version gemerkt“. In der Dateitabelle bei `CandidateReads.kt`:
„Schlüssel der gemerkten Menge mit Version“.

### Für `s-562-inhalt`

**F-5**, neue Zeile nach `CNF-08`:

| Fall | Gegeben, Wenn, Dann | Rote Mutation |
|---|---|---|
| `CNF-09` | Inhalt aus Modulen (Nr. 3): Kantenmenge mit Relation, Ruheeintrag und vorgemerktem Zugriff aus zwei Quellen, in beiden Reihenfolgen der Bindung: alles gezeigt, gleicher `previewDigest`. Dieselben Kennungen in A und B, dazu eine allein in B und eine unbekannte: unter A allein der Inhalt von A, für die beiden letzten leere Angaben. Aufrufer ohne Leserecht an einem Eintrag: `ACCESS_DENIED` ohne Teilinhalt. Quelle fällt aus: Fehler, keine Vorschau. Quelle eines komponierten Moduls fehlt: `PORT_NOT_CONFIGURED` bei der Initialisierung; `Offers` mit `unknown` ohne `open-iam-access`: `PORT_NOT_CONFIGURED` bei `preview`, `propose` und `approve` | allein die erste Quelle gefragt; Reihenfolge der Bindung im Digest; Quelle ohne Mandant; Eintrag still ausgelassen; Ausfall oder fehlende Quelle gilt als leer |

**F-6**, Nr. 3 a), „`identities` die Betroffenen nach Nr. 5 b), beides vollständig, auch für einen Eintrag, den der
Aufrufer nicht lesen darf“ ersetzen:

> `identities` die Identitäten, die der gelieferte Inhalt nennt, soweit Nr. 5 b) sie ausschließt, beides vollständig,
> auch für einen Eintrag, den der Aufrufer nicht lesen darf. Ob eine Identität der eigenen Person Quelle oder Ziel einer
> Beziehung der Art ist oder das Mitglied trägt, prüft der Kern selbst, allein an den Identitäten der eigenen Person
> (SPEC-348 Nr. 7 a))

**F-7**, Nr. 3 a), „in fester Ordnung nach `kind` und `id`“ ergänzen:

> ; der Kern ordnet die Einträge aller Quellen eines Stands zusammen ebenso

**F-8**, Nr. 3 b), vorletzten Halbsatz ersetzen:

> Eine Zuweisungslage ohne Träger und ohne je bestandene Zuweisung und eine Verknüpfungslage ohne Träger und ohne
> Verknüpfung zeigt die Vorschau nicht; ihre Ersatzmenge folgt der bestätigten Menge von `$id`.

### Für SPEC-994 Nr. 6, vor dem Bau von R

**F-2**, nach „Dann nimmt es die Sperren in der Reihenfolge nach SPEC-386 Nr. 6:“ einfügen:

> zuerst den Rechtezähler ausschließlich, ohne ihn zu erhöhen, sodass kein Prozessschritt und kein Schreiber des
> Mandanten daneben läuft; danach bestimmt es die Stände des Gegenstands neu; dann

und in SPEC-386 Nr. 6 nach „der Abschluss einer Activity mit mehreren Befehlen“:

> und die Freigabe unbekannter Urheber (SPEC-994 Nr. 6)

In `CNF-04` wartet `approve` dann am Rechtezähler statt am Träger; rote Mutation „Rechtezähler geteilt“. Die Sperre am
Träger bleibt und wird von `PERS-CT-29` belegt. Die Lücke stand schon vor diesen Patches im Text. Bis R ruft niemand
`confirm`, daher blockiert sie keinen der beiden.

## Antworten auf die Fragen

- **`unknownSubjects` ohne `members`:** richtig. Ein Stand ohne Träger ist nur dann `unknown`, wenn es `$id` auch ist;
  das Objekt ist also stets über `$id` oder einen eigenen Träger zu finden.
- **`unknownStands` mit `members`:** nötig und richtig. Ein Träger mit `unknown` zählt auch, wenn sein Attribut nicht
  mehr zum Typ gehört.
- **`usedVersion` als Pflichtangabe:** richtig. Keine Rolle aus dem alten eigenen Wert, sobald F-1 im Text steht.
- **Seiten:** feste Ordnung und Fortsetzung nach dem letzten Gegenstand; ein inzwischen gelöschter stört nicht.
- **Ein Vertrag je Modul:** richtig. Eine Kantenmenge setzt sich aus zwei Modulen und dem Kern zusammen.
- **Modulkanten:** eingehalten. Der Vertrag liegt in `blf-api`, der Kern hängt von keinem IAM-Modul ab.
- **Vorschau ohne Leserecht:** zeigt nichts. Der Kern prüft alle Fragen, bevor er etwas zeigt, und lässt keinen Eintrag
  still aus.
- **Initialisierung:** richtig. Eine fehlende Quelle eines komponierten Moduls fiele sonst erst als Lücke auf.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) | kein Widerspruch; F-2 fügt eine Sperre hinzu und nimmt keine weg |
| Lastenheft | keine Änderung nötig |
| Decken-Regel | kein Verweis auf ADR oder Slice |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen:** Gemerkte Menge ohne Version · Menge schrumpft während einer Lesung · Bestätigung verschärft · Fall
ungenannt (F-4, F-8) · Zusage ohne Prüfform · Zuständigkeit offen · Reihenfolge nicht festgelegt

## Verdikt

- **`s-562-speicher`: nicht frei** wegen F-1. Mit dem Wortlaut zu F-1 frei; F-3 und F-4 blockieren nicht.
- **`s-562-inhalt`: nicht frei** wegen F-5 und F-6. Mit beiden Wortlauten frei; F-7 und F-8 blockieren nicht.
- F-2 gehört vor den Bau von R in die Spezifikation.

Werden die Wortlaute unverändert übernommen, ist keine Nachschau nötig.

## Nachtrag: Bestätigung zu den r2-Patches

Gelesen: `s-562-speicher-r2.patch` (072c3fb2) und `s-562-inhalt-r2.patch` (7be8dff4), allein zu zwei Fragen.

**1. Rechtezähler vor den Prüfungen (SPEC-994 Nr. 6): ja.** Der ergänzte Satz stimmt mit SPEC-386 Nr. 6 überein, das die
Sperre als erste Anweisung der Facharbeit verlangt. Mein Wortlaut zu F-2 ließ offen, dass sie schon vor den Prüfungen
liegt. Ein Widerspruch zu „danach bestimmt es die Stände neu“ besteht nicht: Bestimmt wird unter der Sperre, und „neu“
heißt gegenüber der Vorlage. Der Satz kann so bleiben.

**2. „vereinigt beide Mengen“ (SPEC-457 Nr. 5 a)): Lesart ja, Wortlaut eindeutig nein.** Vereinigt wird je einzelner
Auswertung. „Wer“ lässt sich auch als der ganze Schritt lesen; dann trüge N das `unknown` von O, und `CNF-03` wäre
nicht erfüllbar. „und wer dieselbe Position in zwei Versionen liest, vereinigt beide Mengen“ ersetzen durch

> und liest eine einzelne Auswertung dieselbe Position in zwei Versionen, vereinigt sie beide Mengen; die Mengen von O
> und N bleiben getrennt

Mit diesem Wortlaut ist keine weitere Nachschau nötig.
