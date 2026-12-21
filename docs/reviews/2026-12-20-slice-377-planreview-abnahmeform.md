# Planreview zur Abnahme des Aufwands in slice-377

**Verdikt vom 20.12.2026. Änderungen erforderlich.** Der Entwurf ist als Entscheidungsvorlage verwendbar. Als neuer
Maßstab für die Verifikation ist er in seiner vorliegenden Fassung widersprüchlich. V-2 bleibt unter der gültigen
DoD offen.

**Gegenstand.** Statisches Planreview im frischen Reviewer-Kontext, GPT-6, Reviewer-Skill Version 12. Basis
`aeee87eb8`, Hauptzweig-Vorgänger des Lieferstands `98d91439a`. Patch `377-abnahme-invariante-plan.patch`, SHA-256
`ef2742bb527767f3b5f74298e4fc83940a0ff7f159331842077ff388bfbfdf33`. Die Architekturbeurteilung hat die im Patch
angegebene SHA-256.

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

## Eingangs-Kontext

Slice-377 §§1–3 und §§5–6, [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), SPEC-385 Nr. 6, 8 c) und
9, SPEC-391, [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) und
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md). Aus dem Archiv
von wave-011-testabdeckung wurden der Volltext von slice-330 §§6–7 und die Nachverifikation r6 gelesen. Weitere
Belege sind die Erst-, Nach- und Lieferbelegverifikation von slice-377 und die archivierten Fixtures, Quell- und
Bytecodelistings des Lieferbelegs. Für das Verfahren gelten AGENTS.md §§3.6 und 6, Implementer-Anleitung Schritte
22 und 24, Verifier-Rolle zur dritten Nachrunde sowie `v7.0.0` · `regelwerk/modul-05-planning-harness.md`
§Lifecycle und `regelwerk/modul-11-verification.md` §Bewusstes Brechen.

## Findings

### F-1

**Kategorie.** MEDIUM

**Befund.** Die neue DoD verlangt die Zuordnung der Belege zu zwei Portmethoden und zwei Graphfällen. Der Austausch
streicht zugleich die bisher ausdrücklich geforderten Grenzfälle je Zelle und die Durchführung je geändertem Glied
im eigenen Arbeitsbaum, während der Entscheidungstext allein den Verzicht auf den vollständigen Rotnachweis als
Gegenstand benennt. So könnte eine Abnahme bereits mit den beiden Methodenangaben erfolgen, obwohl die
Vollständigkeit des Zustandsraums eine eigenständige bisherige Zusage war.

**Quelle.** [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), slice-377 §§1–3

**Pfad und Textanker.** Patch · „Die Belege zu beiden Port-Grenzpaaren“ und Bestandsplan · „Fälle an der Grenze des
Aufwands je Zelle“

**Verifizierbar durch Gate.** nein

**Klasse.** DoD-Umfang bei Umplanung unvollständig ausgewiesen

### F-2

**Kategorie.** MEDIUM

**Befund.** Im weiter geltenden §3 versprechen die Zusatzkontrollen, dass eine gemeinsame Buchung beider Regeln und
eine Buchung allein bei vorwärts gerichteter erster Kante am Grenzpaar auffallen. Ein grüner Methodenlauf und der
Invariantenbeweis können beide vorliegen, während der Zusatz ausdrücklich jede neue Fehlererkennungsabnahme für
diese Paare ausschließt. Die Anforderung an diese konkreten Testbehauptungen bleibt widersprüchlich.

**Quelle.** Modul 11 §Bewusstes Brechen, slice-377 §§2–3

**Pfad und Textanker.** Bestandsplan · „Eine gemeinsame Buchung beider Regeln fällt auf“ und Patch · „Für diese
Paare wird keine neue Aussage über Fehlererkennung abgenommen“

**Verifizierbar durch Gate.** nein

**Klasse.** Gegenprobe zugleich zugesagt und ausgeklammert

## Gegenstand der Operatorentscheidung

Ein Wechsel zur statischen Verhaltensprüfung in demselben Slice ist grundsätzlich als **prospektive Änderung des
Abnahmeauftrags** entscheidbar. A-2 in r6 verlangte die Anlage bzw. Zuordnung eines Trägers für die damals offenen
Auslegungs- und Testlücken V05/V06. Der Volltext von slice-330 bezeichnet die grünen Mutationen ausdrücklich als
offen. Eine bestimmte Portmethode oder ein auf Dauer verbindliches Gate für alle Einzelglieder schreibt A-2 nicht
vor. Nach der Festlegung in slice-558 ist „alle Vorschläge buchen“ das Soll. Die für die spätere Gegenprobe
maßgebliche fehlerhafte Lesart ist die Einschränkung auf mögliche Anfangsarten.

Die Wahl „weiterarbeiten“ nach der dritten Nachrunde bestimmt den Träger. Eine Aufgabe der vollständigen
Einzelgliedempfindlichkeit auf dem Lieferpfad benötigt eine ausdrückliche Entscheidung in Kenntnis des entfallenden
Nachweises. Die Entscheidung muss auch sagen, welche Grenzfälle und Gegenproben weiterhin als Lieferpflicht gelten.
Während die Pflicht unverändert gilt, verlangt die Verifier-Rolle vollständige Deckung. Die alte Verifikation
behält deshalb ihr Verdikt. Für eine geänderte, widerspruchsfreie Fassung folgen dokumentierte Planentscheidung und
unabhängige Verifikation. Ein Operatorbeschluss allein erfüllt keinen der Nachweise. Der Patch ändert nach seinem
Wortlaut keine Schwelle eines benannten Gates. Eine tatsächliche Gatesenkung bedarf gemäß AGENTS.md §3.6 einer ADR.
Fortgeltende kritische DoD-Testbehauptungen unterliegen auch nach einer Operatorentscheidung Modul 11.

## Fachlicher Umfang

Die zwei spezifischen roten Assertions an getrennten Testkopien sowie die grünen Portmethoden auf JDK 21 und 25
sind durch die vorhandenen Berichte gestützt. Eine XML-Zeile je Methode enthält weder Klassenidentität noch
einzelne Buchungsereignisse. Die Beziehung zwischen Fixture-Eingabe und erwartetem Ergebnis ist im Testquelltext
nachlesbar. Der gemischte Fall prüft zusätzlich die erste Expansion. Die Zählung je Durchlauf und die Zuordnung des
ersten überschreitenden Schritts sind statische Herleitungen.

Der Lieferbeleg stützt am identifizierten Artefakt die Buchung vor der Prüfung des Ruhezustands bzw. der
Vorschlagsart, die Bindung an die jeweilige Evaluation und deren Neuinitialisierung. Die geprüften
Kontrollflussstellen und die begrenzten Fixture-Rechnungen tragen unter den angegebenen Voraussetzungen die engere
Beweisentscheidung. A bezeichnet die tatsächlich sonst gebuchten Beträge. Die Gleichung trifft keine allgemeine
Aussage über die Vollständigkeit dieser anderen Kosten. Die Bestätigung des ganzen Beweises für eine künftige
Abnahme bleibt der unabhängigen Verifikation vorbehalten. Der SHA-256 identifiziert die Architekturbeurteilung. Für
die spätere Abnahme benötigt sie einen dauerhaft auflösbaren Ablageort zusammen mit der Beurteilung des Verifiers.

## Negativbefunde

### spec/ und docs/plan/adr/

**Ergebnis.** Geprüft, ohne Befund zur fachlichen Sollzählung.

### docs/reviews/ und Archiv der wave-011-testabdeckung

**Ergebnis.** Geprüft, ohne Befund zur Herkunft der beobachteten Einzelwerte oder zur ursprünglichen Trägerauflage.

### Archivierter Modulstand und Architekturbeurteilung in /tmp

**Ergebnis.** Statisch geprüft, ohne Befund an den beiden ausgewiesenen Buchungsstellen und den genannten
Fixture-Grenzpaaren.

Zwei MEDIUM-Findings. Keine Tests, Mutationen oder Gates ausgeführt. Dieses Planreview bestätigt weder die DoD noch
die Closure.

**Belege.** [Original der Architekturbeurteilung](2026-12-20-slice-377-buchungsinvariante-original.txt),
[Erstverifikation](2026-12-20-slice-377-verifikation.md),
[Verifikation des Lieferbelegs](2026-12-20-slice-377-lieferbeleg-verifikation.md) und
[Archiv der Welle 011](../plan/planning/done/wave-011-testabdeckung/archive.zip).
