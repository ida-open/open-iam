# Review-Report: slice-558 — 2026-12-18

**Review-Art:** Spec-Review nach MR-005, Liefer-Punkt 1 „Prozesskern“, vor jedem Code. Geprüft gegen Lastenheft, die
übrigen Stellen der Spezifikation und die Sicht (Widerspruch, Decken-Regel, Zusage ohne Prüfform), gegen den Code, den
die Herkunfts-Slices nennen, und gegen die Form der ADRs.

**Gegenstand:** slice-558, Bereich `e902eb9a9..b662f50ab` auf dem Zweig `slice-558`, geprüft am Stand `b662f50ab`:
die Festlegungen in `spec/specification.md` (`SPEC-172`, `SPEC-235` Nr. 3, `SPEC-236` Nr. 5 und 8, `SPEC-240` Nr. 1,
`SPEC-300` Nr. 5, `SPEC-336` Nr. 4, `SPEC-366` Nr. 1 a), `SPEC-386` Nr. 5 und Nr. 9 a) (2), `SPEC-388` Nr. 1 a) und
d), `SPEC-401` Nr. 1 e) und Nr. 3 e) (3), `SPEC-440` Nr. 5 d) und Nr. 6 b), `SPEC-441` Nr. 1 a), Nr. 4 c) und
Nr. 6 d), `SPEC-461` Nr. 6, `E2E-055`, Historie),
[ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) und
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md)
(beide `Proposed`), die nachgezogenen Pläne
slice-061, slice-290, slice-297, slice-434, slice-446, slice-528, slice-530 und slice-545, die Tabelle „Festlegungen
Prozesskern“ und §6 des Plans von slice-558.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-18

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- slice-558 §1 bis §3 und §6 (Fragentabelle, Festlegungen Prozesskern, Operator-Fragen)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bis l) mit Akzeptanzkriterien,
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b), c) und f),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Zusatzwissen, Löschen),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Beschreibung
- Unveränderte Nachbarstellen: `SPEC-300` Nr. 4 und 6, `SPEC-348` Nr. 11, `SPEC-356` Nr. 7, `SPEC-385` Nr. 6,
  `SPEC-386` Nr. 1 bis 4 f), `SPEC-391`, `SPEC-392`, `SPEC-401` Nr. 1 Tabelle und a), `SPEC-402` Nr. 2, 8 und 9,
  `SPEC-440` Nr. 2 und 3, `SPEC-441` Nr. 4 f) und `PERS-CT-25`, `SPEC-462` Nr. 4, `SPEC-463` Nr. 5, `SPEC-465` Nr. 4;
  `spec/architecture.md` (`ARC-004`, `ARC-087`, Tabelle der Verträge in `blf-api`)
- [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) (Bezug der neuen ADRs)
- Code am Stand `b662f50ab`: `EngineObjectWriter.afterObjectWrite`, `ObjectComponent.applyWrite`,
  `RecalculationScheduler.changesModelInput` und `removeDeletedObjectData`, `ObjectWriteBack`,
  `ObjectProcessRelationCommands.triggering`, `AssignmentGate`, `RecalculationStoreBlocks` in `Persistence.kt`,
  `RecalculationStoreBlockCases`
- `AGENTS.md` (Hard Rules); Vorbericht `2026-12-18-slice-555-spec.md`

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die neue Antwort auf eine Zeile eines anderen Mandanten ist `PERSISTENCE_UNAVAILABLE`, während `SPEC-300` Nr. 6 und [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) für ein Objekt eines anderen Mandanten „die Antwort für eine nicht vorhandene Kennung“ und „kein Hinweis auf seine Existenz“ verlangen. Mit einem eigenen Adapter, der beim Lesen nach Kennung die Mandantenbindung verfehlt ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) f) lässt eigene Adapter zu), antwortet eine Kennung aus B in A mit `PERSISTENCE_UNAVAILABLE` und eine unbenutzte mit `OBJECT_NOT_FOUND`: Die Existenz in B wird unterscheidbar. Eine Lesart, die c) auf konforme Adapter beschränkt, ist nicht benannt. | [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c); `SPEC-300` Nr. 6 | `spec/specification.md` · „Liefert ein Speicher dennoch eine, folgt der Anwendungsfall ihr nicht“ (`SPEC-300` Nr. 5); ebenso `SPEC-441` Nr. 1 a) „und eine Zeile eines anderen Mandanten (SPEC-300 Nr. 5)“ | nein — kein Gate liest Spec gegen Lastenheft | Spezifikation widerspricht dem Wortlaut des Lastenhefts ohne benannte Lesart |
| F-2 | HIGH | Der neue Satz weist jede Änderung einer rechterelevanten Eingabe eines berechneten Attributs ab, „für die die Prüfung nach Nr. 4 f) nicht gelaufen ist“; Nr. 4 f) läuft nur für Befehle mit Handelnden. Wörtlich trifft das auch Wege, für die [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) keine Erlaubnis verlangt und Wirkung „auch bei nicht auswertbarer Policy“ zusagt: Beim Zurückschreiben (Nr. 9 a)) eines berechneten Attributs A, das ein berechnetes B liest (rechterelevant nach Nr. 1, transitiv), läuft Nr. 4 f) nicht, A endet mit `POLICY_UNAVAILABLE` und wird nach Nr. 9 a) (3) ohne Ende wiederholt; ebenso ein zeitgesteuerter Übergang („keine Handlung“, Nr. 2). Der Bestand prüft enger (`EngineObjectWriter.afterObjectWrite`; `ObjectWriteBack` umgeht die Prüfung); die Festlegung „Ist gilt“ trägt diese Grenze nicht. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `spec/specification.md` · „ebenso eine Änderung einer rechterelevanten Eingabe eines berechneten Attributs (Nr. 1), für die die Prüfung nach Nr. 4 f) nicht gelaufen ist“ (`SPEC-386` Nr. 5) | nein | Geltungsbereich einer Abweisung weiter als der Weg, der sie verlangt |
| F-3 | MEDIUM | Der letzte Satz ordnet jedem geänderten geführten Attribut, das in `change` nicht genannt ist, `PSEUDONYMIZATION_UNAVAILABLE` zu. Genannt werden nur pseudonymisierte Attribute; ein geändertes, nicht pseudonymisiertes geführtes Attribut endet wörtlich mit `PSEUDONYMIZATION_UNAVAILABLE` statt `ATTRIBUTE_SOURCE_MANAGED` (`SPEC-356` Nr. 7). Die Abweisung bleibt, der Code weicht ab. | `SPEC-356` Nr. 7 | `spec/specification.md` · „eines, das nicht genannt ist, mit `PSEUDONYMIZATION_UNAVAILABLE`“ (`SPEC-366` Nr. 1 a)) | nein | Quantor einer Fallunterscheidung weiter als ihre Grundmenge |
| F-4 | MEDIUM | Weitergegeben wird eine `StoreViolation` nur, „wenn SPEC-440 Nr. 3 diesen Code für die Operation nennt“; die Tabelle dort führt allein die Operationen des Objektports. Für Prozessbefehle (`CREATE_OBJECT`, `CREATE_RELATION`) und die Anwendungsfälle der IAM-Module über `ObjectWriter` gibt es keine Zeile: Ein `UNIQUENESS_VIOLATED` des Speichers wird dort wörtlich zum Ausfall nach Nr. 1 a), also `PERSISTENCE_UNAVAILABLE` mit Wiederholung statt Abweisung mit Audit. Zwei Lesarten ohne Benennung. | Maintainability (Spec-Review Frage 1, Widerspruch) | `spec/specification.md` · „wenn SPEC-440 Nr. 3 diesen Code für die Operation nennt“ (`SPEC-441` Nr. 4 c)) | nein | Verweis auf eine Liste, die nicht jeden Aufrufer führt |
| F-5 | MEDIUM | „Mehrere Handelnde sind keine Verletzung“, aber jedes Audit-Ereignis trägt genau einen `actor` (`SPEC-123`), und keine Stelle sagt, welcher Eintrag aus `WriteContext.actors[]` ihn stellt. Der Bestand nimmt `actors.single()`; ein Implementer muss wählen, und zwei Umsetzungen schreiben verschiedene Audit-Akteure. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) (Audit); `SPEC-123` | `spec/specification.md` · „Mehrere Änderungen und mehrere Handelnde sind keine Verletzung“ (`SPEC-440` Nr. 6 b)) | nein | Zugesagte Liste ohne Regel für das Einzelfeld, das sie speist |
| F-6 | MEDIUM | [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) zählt die Urheber jeder früheren Änderung eines gelesenen Objekts oder einer Kantenmenge als auslösend (Nr. 4). [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) nennt „die Personen, deren Handlungen die Verarbeitung ausgelöst haben“; dass eine Änderung lange vor dem Auslöser die Verarbeitung auslöst, ist eine Lesart, die die ADR nicht als solche benennt, sondern Option A als Widerspruch setzt. Nach der Annahme wird diese Lesart Spec-Satz. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Auch Urheber einer Änderung vor dem Auslöser zählen.“ | nein | Lesart des Lastenhefts als Wortlaut ausgegeben |
| F-7 | MEDIUM | Eine Version ohne Herkunft gilt nach Nr. 2 als `unknown`; nach `SPEC-402` Nr. 8 führt eine Instanz mit `unknown` nur entziehende Befehle aus und jeder andere Befehl nach `FAILED` (`CAUSES_MISSING`). Versionen ohne `provenance` sind zugelassen (`SPEC-441` Nr. 4 f) (1)), und für bestehende Kantenmengen gibt es keinen Träger. Die Konsequenzen nennen nicht, dass jeder Prozess, der über einen Pfad in solchen Bestand liest, nicht mehr zuweist oder anlegt, und kein Satz sagt, was eine Kantenmenge ohne Träger bedeutet. | Maintainability (ADR-Form: Konsequenzen) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Fehlt sie, gilt die Version als Version mit unbekannten Urhebern“ | nein | Folge für den Altbestand in der ADR unbenannt |
| F-8 | LOW | „Der Handler deklariert in `fields` allein `typeId` und `objectId`“ gilt für beide Befehlsarten; `CREATE_OBJECT` hat nach der Tabelle darüber kein `objectId`. | Maintainability | `spec/specification.md` · „Der Handler deklariert in `fields` allein `typeId` und `objectId`“ (`SPEC-401` Nr. 1 e)) | nein | Aufzählung passt nicht zu jeder Zeile der Tabelle |
| F-9 | LOW | Nr. 8 nimmt `TransactionFailed` vom Ausfall des Tresors aus; Nr. 5 („ist ein Aufruf … des Tresors fehlgeschlagen“) und Nr. 5 c) („Ihr Ausfall führt zu `PSEUDONYMIZATION_UNAVAILABLE`“) verweisen nicht auf die Ausnahme. Wer Nr. 5 allein liest, bildet `CONFLICT` am Tresor auf `PSEUDONYMIZATION_UNAVAILABLE` ab. | Maintainability | `spec/specification.md` · „Ihr Ausfall führt zu `PSEUDONYMIZATION_UNAVAILABLE`“ (`SPEC-236` Nr. 5 c)) | nein | Ausnahme steht nicht an der allgemeinen Regel |
| F-10 | LOW | `SPEC-172` zählt jetzt das Lesen je Zielobjekt als Schritt, und `SPEC-388` Nr. 1 d) addiert es zum Aufwand der Prüfung; `SPEC-386` Nr. 5 und die Zeile `SPEC-391` nennen weiter „geprüfte Beziehungen und Ausdrucksknoten“. Über „Zählung wie `ENGINE_MAX_STEPS`“ (`SPEC-385` Nr. 6) wirkt die Änderung auch auf die Entscheidung; der Wortlaut der Schwellen sagt es nicht. | Maintainability | `spec/specification.md` · „(SPEC-392) geprüfte Beziehungen und Ausdrucksknoten“ (`SPEC-386` Nr. 5) | nein | Einheit einer Schwelle nicht mit ihrer Zählung nachgezogen |
| F-11 | LOW | `SPEC-441` Nr. 6 d) sagt jetzt das Compare-and-Set von `removeBlock` zu; die Zeile `PERS-CT-25` des Katalogs nennt `putBlock`, aber keinen Fall zu `removeBlock`. Der Testkit-Fall `RecalculationStoreBlockCases` prüft es bereits; der Katalog führt ihn nicht. | Spec-Review Frage 4 (Pflichtfall) | `spec/specification.md` · „`removeBlock` entfernt den Vermerk allein bei gespeicherter `version` gleich“ | ja — Abgleich Katalog gegen Testkit | Zusage eines Ports ohne Zeile im Fallkatalog |
| F-12 | LOW | Im nachgezogenen Plan stehen Reste des entfernten Architect-Teils: Die Datei-Tabelle führt für `blf-api` „Deklaration von `properties` (a))“, obwohl a) festlegt, dass `properties` kein deklariertes Feld ist; „Schreibt ein Objektbefehl nach der Entscheidung zu c) kein pseudonymisiertes Attribut“ ist nach c) gegenstandslos; „nach dem Commit der Entscheidung“ verweist auf den gestrichenen Liefer-Punkt. | Spec-Review Frage 6 | slice-528 · „Deklaration von `properties` (a))“ | nein | Nachzug eines Plans lässt bedingte Sätze der alten Frage stehen |
| F-13 | LOW | [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) führt einen neuen Vertrag in `blf-api` mit Umsetzungen in `blf-catalog`, `open-iam-provisioning` und `open-iam-governance` ein; `Schärft:` nennt keine `ARC-*`, und die Folgepflicht nach Annahme nennt allein `SPEC-402` Nr. 9, nicht die Tabelle der Verträge in `spec/architecture.md`. Die Fitness Function „und keine eigene“ kann a-check über Importe nicht prüfen. | Spec-Review Frage 5 | `docs/plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md` · „Folgepflicht nach Annahme: Spec-Satz zum Vertrag in SPEC-402 Nr. 9“ | nein | Kante der Sicht fehlt in der Folgepflicht der ADR |
| F-14 | LOW | Die Activity von P2 in `E2E-055` ruft `CREATE_OBJECT` und `UPDATE_OBJECT` ohne ein Feld `properties.<attributeId>`. `SPEC-401` Nr. 1 e) sagt nicht, ob ein Objektbefehl ohne Attribut zulässig ist; die Tabelle führt `properties` ohne `?`. | Spec-Review Frage 4 | `spec/specification.md` · „`UPDATE_OBJECT` (`typeId` `document`, `objectId` als Literal die Kennung von M)“ (`E2E-055`) | nein | Pflichtangabe eines Befehls im Fall nicht belegt |
| F-15 | INFO | Vier Commits des Bereichs nennen die Nummer 0123 für die ADR, die jetzt [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) ist; die Nummer 0123 trägt auf dem Zweig `slice-556` eine andere Entscheidung. Eine Suche nach der Kennung im Log findet beide. | Traceability | Commits `49f280b47`, `9a7bd6024`, `f1775f965`, `1bfb269d0` · Betreff „… als Proposed vorgelegt“ | nein | Kennung im Commit nach Umnummerierung verwaist |
| F-16 | INFO | Die Empfehlung zu F03 sagt „Der Prozess endet“; ein `java.lang.Error` beendet den Thread des Workers, nicht die JVM, solange niemand sie beendet. Für die Antwort des Operators wäre zu sehen, wer den Prozess beendet. Zuständig: Architect bei der Festlegung nach der Antwort. | Maintainability | slice-558 §6 · „Der Prozess endet, und die Überwachung des Betreibers startet ihn neu.“ | nein | Empfehlung setzt ein Laufzeitverhalten voraus, das niemand zusagt |
| F-17 | INFO | Der Grund gegen „überspringen“ bei F05 (verwaister Tresoreintrag) gilt für beide Wege, weil eine ungültige Form keinen Eintrag adressiert; die gewählte Reaktion trägt [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) („Ist das Zusatzwissen nicht verfügbar, scheitert die Mutation“). Ohne Wirkung auf die Festlegung. | Maintainability | slice-558 §3 · „überspringen: verwaister Tresoreintrag hielte Klartext versiegelt“ | nein | Verworfene Lesart mit nicht trennendem Grund |
| F-18 | INFO | Der Titel von slice-434 lautet weiter „… in der Spezifikation festlegen“, der Slice ändert die Spezifikation nach dem Nachzug nicht mehr. Die Satztabelle von slice-558 ist leer; sie entsteht laut DoD nach dem letzten Spec-Commit aller Liefer-Punkte. | Maintainability | slice-434 · „Reaktionen der Objektpfade der Engine in der Spezifikation festlegen“ | nein | Titel eines Slice nach Wechsel des Gegenstands |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel (`spec/specification.md` samt Historie, `spec/architecture.md`, `spec/lastenheft.md`) | geprüft, ohne Befund: keine ADR-, Slice- oder Wellenkennung, kein Hash in den neuen Zeilen; Lastenheft und Sicht unverändert |
| Historie | geprüft, ohne Befund: jede geänderte Stelle steht in einer der zwei neuen Zeilen vom 2026-12-18, `E2E-055` eingeschlossen |
| `SPEC-235` Nr. 3, `SPEC-236` Nr. 5 (ungebundener Tresor), `SPEC-240` Nr. 1 | geprüft, ohne Befund: mit [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) vereinbar; Reihenfolge der Freigaben vollständig bestimmt, Gleichstand am Token geordnet |
| `SPEC-336` Nr. 4 (Lesart B) | geprüft, ohne Befund: Ergebnis zugesagt, Zahl ausdrücklich offen; der Nachzug in slice-446 Nr. 3 stimmt |
| `SPEC-388` Nr. 1 a) (unbekannter Code), `SPEC-386` Nr. 9 a) (2) | geprüft, ohne Befund: beide fail-closed, mit Nr. 9 a) (3) und `SPEC-382` vereinbar |
| `SPEC-440` Nr. 5 d) (`forUpdate`) | geprüft, ohne Befund: Platz in der Sperrreihenfolge nach `SPEC-386` Nr. 6 bestimmt |
| `SPEC-441` Nr. 1 a) außer der fremden Zeile, Nr. 6 d) | geprüft, ohne Befund außer F-1 und F-11: Ausfall statt Programmfehler, Log ohne Werte; `removeDeletedObjectData` folgt der Wiederholung bei `false` schon |
| `SPEC-461` Nr. 6, `SPEC-401` Nr. 3 e) (3) | geprüft, ohne Befund: Code je Fehlerart bestimmt; allein `CommandRejected` ist Abweisung, mit `E2E-059` vereinbar |
| `SPEC-401` Nr. 1 e) (1) bis (4), `E2E-055` (`title`) | geprüft, ohne Befund außer F-8 und F-14: mit `SPEC-401` Nr. 1 a), `SPEC-440` Nr. 2 c), d) und g), `SPEC-462` Nr. 4 und `SPEC-463` Nr. 5 vereinbar; die Prüfung in `blf-catalog` mit `blf-rules` besteht nach `SPEC-457` Nr. 3 schon, eine neue Kante braucht es nicht |
| [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) Form | geprüft, ohne Befund außer F-13: vier Alternativen mit Trade-off, Trigger, Fitness Function, `Schärft:` und `Bezug:` aufwärts; Bestandsangaben am Code bestätigt (`ObjectProcessRelationCommands.triggering` vergleicht je Bezug, `AssignmentGate` nimmt `ACTIVATION` und `TARGET_CHANGE` ohne Personenbedingung aus); Wahl hält [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) zur Aktivierung |
| [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Form | geprüft, ohne Befund außer F-6 und F-7: fünf Alternativen, Trigger, Fitness Function, `Schärft:` aufwärts; Bedrohung im Wortlaut mit `THR-046`, Ausgang bleibt bis zur Annahme *offen* |
| Pläne slice-061, slice-290, slice-297, slice-530, slice-545 | geprüft, ohne Befund: Architect-Teil entfernt, Startbedingungen nennen Annahme der ADR bzw. Antwort des Operators, Verweise lösen am Stand `b662f50ab` auf |
| Pläne slice-434, slice-446 (Nr. 3 und 5) | geprüft, ohne Befund außer F-18: Tabelle der Stellen deckt Nr. 1 bis 18, Nr. 14 bis 16 als zurückgestellt geführt; die übrigen Nummern von slice-446 gehören zu Liefer-Punkt 2 und 3 |
| `spec/architecture.md` | geprüft, ohne Befund für die festgelegten Sätze: keine neue Komponente, Schnittstelle oder Kante; Kanten der beiden ADRs stehen erst nach ihrer Annahme an (F-13) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 5 |
| LOW | 7 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Spezifikation widerspricht dem Wortlaut des Lastenhefts ohne benannte Lesart ·
Geltungsbereich einer Abweisung weiter als der Weg, der sie verlangt · Quantor einer Fallunterscheidung weiter als ihre
Grundmenge · Verweis auf eine Liste, die nicht jeden Aufrufer führt · Zugesagte Liste ohne Regel für das Einzelfeld,
das sie speist · Lesart des Lastenhefts als Wortlaut ausgegeben · Folge für den Altbestand in der ADR unbenannt ·
Aufzählung passt nicht zu jeder Zeile der Tabelle · Ausnahme steht nicht an der allgemeinen Regel · Einheit einer
Schwelle nicht mit ihrer Zählung nachgezogen · Zusage eines Ports ohne Zeile im Fallkatalog · Nachzug eines Plans lässt
bedingte Sätze der alten Frage stehen · Kante der Sicht fehlt in der Folgepflicht der ADR · Pflichtangabe eines Befehls
im Fall nicht belegt · Kennung im Commit nach Umnummerierung verwaist · Empfehlung setzt ein Laufzeitverhalten voraus,
das niemand zusagt · Verworfene Lesart mit nicht trennendem Grund · Titel eines Slice nach Wechsel des Gegenstands

## Verdikt

**Merge-blockierend:** ja — F-1 und F-2 blockieren nach der Regel für Spec-Reviews (Widerspruch zum Lastenheft). Beide
sind behebbar und gehen an den Architect zurück; ebenso F-3, F-4 und F-5, weil sie einen Bau-Slice zwingen zu raten.
F-6 und F-7 betreffen `Proposed`-ADRs und gehen mit ihnen an den Operator; vor der Annahme baut kein Slice gegen sie.
Die LOW gehen an den Architect zur Annahme oder Begründung; INFO ohne erwartete Aktion.

**Übergabe:** Findings gehen an den Architect von slice-558 (Rückkante Review → Spezifikation); die Nachschau prüft
allein die behobenen Findings. Die **Finding-Klassen** gehen in die Closure-Notiz von slice-558 und von dort in den
Zähler. Dieser Report ersetzt keine Verifikation.
