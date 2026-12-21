# Schlussverifikation von slice-377 nach R2 am 21.12.2026

**Prüfstand.** Hauptzweig-Vorgänger `81b849f88`, Liefer-JAR aus `182f7f091`, Plancommit `fbb3eb8ab`.
Rolle Verifier, unabhängiger Kontext. Maßstab sind slice-377 §§1–3,
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), SPEC-385 Nr. 6, 8 c) und 9,
SPEC-387 Nr. 9 b) (4), SPEC-391 und die Operatorentscheidung vom 21.12.2026.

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

## Zuordnung der Belege

Die archivierten Quellen und Teststempel stimmen byteweise mit den Lieferobjekten überein. Das Paket
`open-iam-377-lieferbeleg.E0KF3r8n` bestand die Prüfsummenkontrolle. Aus der JAR mit SHA-256
`30b9b668dc4a1bf0ec62788481c577216e464fd06304ff6cf35a49670b4402a3` ergab die erneute Disassemblierung
dieselben fünf Klassenlistings und die beiden ausführlichen Listings. Das
[Architekturgutachten](2026-12-20-slice-377-buchungsinvariante-original.txt) stimmt mit dem in §3 gebundenen
SHA-256 `ee4cc0ae16e257b3167dabd714cbbd0d0b6479d475758955667c1145b5b464f2` überein.

Die XML-Berichte von `test` und `testJdk25` führen die beiden Portmethoden sowie die beiden Graphmethoden als
bestanden. Die Zellen ergeben sich aus den Schleifen und Assertions in `ModelPathDecisionTest`. Die XML erfassen
Methodenergebnisse. Die Zuordnung zum JDK beruht auf dem Taskpfad. Einzelbuchungen und die Klassenhashes des
damaligen Testprozesses sind dort nicht erfasst. Siehe
[Lieferbelegprüfung](2026-12-20-slice-377-lieferbeleg-verifikation.md).

- NEW mit leerer Sicht. In allen neun Kombinationen aus Wiederholungsmaß und Vorschlagsart prüft der Port bei
  9996 Berechtigungen den fachlichen Ausgang. Nur der direkte Editor nach optionalem Anfang ergibt DENY.
  Bei 9997 prüft jede Zelle den Grenzfehler. Für zwei Verbotswege mit einem Vorschlag und einen Weg mit zwei
  Vorschlägen ergibt 9995/9996 jeweils ALLOW/Grenzfehler. Der rückwärts gerichtete Pflichtanfang mit ausgehendem
  Vorschlag ergibt ALLOW/Grenzfehler bei 9996/9997.
- Gespeicherte Beziehung. Der isolierte Graph prüft aktiv/ruhend jeweils mit und ohne ruhende Beziehungen.
  Bei Start 9999 bzw. 10000 endet jede Zelle bei 10000 bzw. 10001. Der Treffer entfällt allein bei der
  übersprungenen ruhenden Beziehung. Der Port mit gemischtem Graphen prüft ALLOW bei 9994 und den Grenzfehler
  bei 9995 Berechtigungen. Die drei gelesenen Beziehungen und drei Ausdrucksknoten erklären die Differenz.
- Historische Graphfälle. Die getrennten Kopien `gelesen` und `vorschlag` in `open-iam-377-zaehler.9VJULRFL`
  stehen beide auf `b5b1b9b1b`. Je Kopie bindet eine geänderte Testzeile die zugehörige Graphkopie ein.
  Im Fall „eine gelesene Beziehung kostet auch beim Ueberspringen einen Schritt“ zeigen beide Fehler-XML
  9999 bei erwartetem 10000. Bei „Aufwand je Vorschlag beim Beginn einer Kette“ zeigen beide 1 bei erwartetem 3.
  Der Vergleich der Testkopien und die vier historischen Assertions bestätigen die Zuordnung der
  [Erstverifikation](2026-12-20-slice-377-verifikation.md).

## Buchungsinvariante im Lieferartefakt

Jeder erreichte Durchlauf beginnt mit einer neuen Evaluation E und dem Anfangswert null. `ModelRules.decide`
erzeugt E bei 28 und beim erforderlichen zweiten Durchlauf bei 66 erneut. E bindet im Konstruktor bei 82 sich
selbst an den Callback des Graphen. Bootstrap 0 benennt `graph$lambda$0`. Über `step$default` landet dessen
Einserbetrag im Feld derselben E. Die Regelschleife reicht diese E bei jeder geprüften Regel weiter.

Für R zählt jedes beim Schritt entnommene gespeicherte Beziehungsvorkommen. In `neighbors` führt jede Entnahme
bei 107 zur einzigen Buchung bei 124 vor der Ruheprüfung. Überspringen und normale Fortsetzung erreichen den
nächsten Schleifenkopf. Nach `yield` setzt die Sequenz mit demselben Iterator fort. Ein Seitenwechsel tritt
mit neuem Iterator in denselben Kopf ein. Das Auslesen der Cursor-ID löst keine weitere Schrittprüfung aus.

Für P zählt je erreichtem Verbotsweg jedes Vorschlagsvorkommen. `matchesProposed` bucht bei 88 jede Entnahme
bei 67 vor der Gruppenwahl bei 96. Der Rücksprung bei 178 führt zur nächsten Iteratorprüfung. Die Suche nach
möglichen Anfängen liegt hinter dem Schleifenausgang und kann ein verarbeitetes Vorkommen weder auslassen
noch erneut buchen. Die Buchung gilt deshalb auch bei leerer Anfangsmenge.

Damit gilt an den Schleifenköpfen und nach jeder Buchung `E.effort = A + R + P`. A summiert die sonstigen
auf E gebuchten Beträge. Bei einer Einserbuchung von 10000 auf 10001 schreibt `step` zuerst das Feld und
wirft anschließend. Der erreichte Präfix schließt dieses Element ein. `TenantModelPolicy.attempt` bildet den
Wurf auf FAILED/POLICY_LIMIT_EXCEEDED ab. Ein Abbruch im ersten Durchlauf beendet die Portauswertung.

Die Zuordnung gilt für typgültige Elemente, reguläre Iteratoren und Sequenzfortsetzung, den betrachteten
Zahlenbereich und die tatsächlich erreichten Schritte. Die Fixture-Rechnungen setzen den beschriebenen Modell-
und Lesestand sowie das übrige Portbudget voraus. Die drei Ausdrucksknoten und die Buchung der Listengröße
sind am Quelltext nachvollzogen. Das Urteil zur Invariante deckt R und P ab. Eine allgemeine Verifikation
anderer Aufwandsarten oder der Testempfindlichkeit jedes Lieferpfadglieds liegt außerhalb dieses Umfangs.

## Plan, Diff und Verdikt

Die [Nachverifikation](2026-12-20-slice-377-nachverifikation.md) bestätigt die Anfangsmatrix V-1, der
[Richtungsnachweis](2026-12-20-slice-377-richtungsnachweis.md) die Feldprüfungen V-3. R2 ändert den
Abnahmemaßstab für V-2 und ordnet die frühere Feststellung der damaligen DoD zu. Das Policy-Modul und seine
Tests sind gegenüber dem geprüften Lieferstand unverändert. Die Abgrenzungen des Plans zu Tiefe, Bedeutung
ruhender Beziehungen, Relationsfragen ohne Ziel, Nachbarfeldern und Fehlerreihenfolge gelten weiter.

**V-2 nach R2 erfüllt. Alle drei fachlichen Lieferpunkte sind zur Closure freigegeben.** Das vorliegende
Gate-Protokoll von `5d7dcc4a5` meldet gültige Stempel ohne fehlende Integrations- oder Generatoreinheit.
Der reguläre Gate-Nachweis am Closure-Stand, sein Stempelbefund und die §7-Abschlussarbeiten liegen beim
Planner. Für die E2E-Zuordnung gilt die geprüfte Pfadliste aus SPEC-542 Anm. 10 Nr. 7 und
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md). Der R2-Diff berührt keinen Auslöser.
